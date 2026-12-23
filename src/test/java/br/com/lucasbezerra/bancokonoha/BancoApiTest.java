package br.com.lucasbezerra.bancokonoha;

import br.com.lucasbezerra.bancokonoha.dto.ClienteRequest;
import br.com.lucasbezerra.bancokonoha.dto.TransferenciaRequest;
import br.com.lucasbezerra.bancokonoha.exception.RegraDeNegocioException;
import br.com.lucasbezerra.bancokonoha.model.TipoConta;
import br.com.lucasbezerra.bancokonoha.service.ContaService;
import br.com.lucasbezerra.bancokonoha.service.OperacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BancoApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ContaService contas;
    @Autowired
    private OperacaoService operacoes;

    @Test
    void dadosDeExemploBatemComOExtrato() {
        contas.listar().stream().filter(c -> c.id() <= 1004).forEach(conta ->
                assertThat(contas.extrato(conta.id()).getFirst().saldoDepois()).isEqualByComparingTo(conta.saldo()));
    }

    @Test
    void depositoNaPoupancaMostraOImpostoNoExtrato() throws Exception {
        Long id = novaConta(TipoConta.POUPANCA);
        enviar("/api/contas/" + id + "/depositos", "{\"valor\":200}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.saldo").value(198.0));
        mvc.perform(get("/api/contas/" + id + "/extrato"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].tipo").value("IMPOSTO"))
                .andExpect(jsonPath("$[0].saldoDepois").value(198.0))
                .andExpect(jsonPath("$[1].saldoDepois").value(200.0));
    }

    @Test
    void transferenciaMexeNasDuasContas() throws Exception {
        Long origem = novaConta(TipoConta.CORRENTE);
        Long destino = novaConta(TipoConta.CORRENTE);
        operacoes.depositar(origem, new BigDecimal("300"));
        enviar("/api/contas/" + origem + "/transferencias", "{\"destinoId\":" + destino + ",\"valor\":120.50}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.saldo").value(179.5));
        assertThat(saldo(destino)).isEqualByComparingTo("120.50");
    }

    @Test
    void transferenciaSemSaldoNaoMudaNada() throws Exception {
        Long origem = novaConta(TipoConta.POUPANCA);
        Long destino = novaConta(TipoConta.CORRENTE);
        enviar("/api/contas/" + origem + "/transferencias", "{\"destinoId\":" + destino + ",\"valor\":1}")
                .andExpect(status().isUnprocessableEntity());
        enviar("/api/contas/" + origem + "/transferencias", "{\"destinoId\":" + origem + ",\"valor\":1}")
                .andExpect(status().isUnprocessableEntity());
        assertThat(saldo(destino)).isZero();
        assertThat(contas.extrato(destino)).isEmpty();
    }

    @Test
    void recusaValoresInvalidos() throws Exception {
        for (String valor : new String[]{"0", "-5", "1.999", "100000.01", "null", "\"abc\""}) {
            enviar("/api/contas/1001/depositos", "{\"valor\":" + valor + "}").andExpect(status().isBadRequest());
        }
        enviar("/api/contas/9999/saques", "{\"valor\":1}").andExpect(status().isNotFound());
    }

    @Test
    void clienteTemNoMaximoUmaContaDeCadaTipo() throws Exception {
        Long cliente = contas.cadastrarCliente(new ClienteRequest("Cliente", TipoConta.CORRENTE)).clienteId();
        enviar("/api/contas", "{\"clienteId\":" + cliente + ",\"tipo\":\"POUPANCA\"}").andExpect(status().isCreated());
        enviar("/api/contas", "{\"clienteId\":" + cliente + ",\"tipo\":\"POUPANCA\"}")
                .andExpect(status().isUnprocessableEntity());
        enviar("/api/clientes", "{\"nome\":\" \",\"tipo\":\"CORRENTE\"}").andExpect(status().isBadRequest());
    }

    /** 20 pedidos ao mesmo tempo, com saldo para 10: exatamente 10 podem passar. */
    @Test
    void saquesSimultaneosNaoGastamOMesmoSaldo() throws Exception {
        Long id = novaConta(TipoConta.POUPANCA);
        Long outra = novaConta(TipoConta.CORRENTE);
        operacoes.depositar(id, new BigDecimal("1000"));
        operacoes.sacar(id, new BigDecimal("890")); // sobra 100
        AtomicInteger aprovados = new AtomicInteger();
        CountDownLatch largada = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(20)) {
            for (int i = 0; i < 20; i++) {
                boolean transferencia = i % 2 == 0;
                executor.submit(() -> {
                    largada.await();
                    try {
                        if (transferencia) operacoes.transferir(id, new TransferenciaRequest(outra, BigDecimal.TEN));
                        else operacoes.sacar(id, BigDecimal.TEN);
                        aprovados.incrementAndGet();
                    } catch (RegraDeNegocioException semSaldo) {
                        // esperado para metade dos pedidos
                    }
                    return null;
                });
            }
            largada.countDown();
            executor.shutdown();
            assertThat(executor.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
        }
        assertThat(aprovados).hasValue(10);
        assertThat(saldo(id)).isZero();
    }

    private Long novaConta(TipoConta tipo) {
        return contas.cadastrarCliente(new ClienteRequest("Cliente", tipo)).id();
    }

    private BigDecimal saldo(Long id) {
        return contas.buscar(id).saldo();
    }

    private ResultActions enviar(String url, String corpo) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(corpo));
    }
}
