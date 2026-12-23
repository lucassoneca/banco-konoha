package br.com.lucasbezerra.bancokonoha.service;

import br.com.lucasbezerra.bancokonoha.dto.ContaResponse;
import br.com.lucasbezerra.bancokonoha.dto.TransferenciaRequest;
import br.com.lucasbezerra.bancokonoha.exception.RegraDeNegocioException;
import br.com.lucasbezerra.bancokonoha.model.ContaBancaria;
import br.com.lucasbezerra.bancokonoha.model.Movimentacao;
import br.com.lucasbezerra.bancokonoha.model.TipoMovimentacao;
import br.com.lucasbezerra.bancokonoha.repository.ContaRepository;
import br.com.lucasbezerra.bancokonoha.repository.MovimentacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Depósito, saque e transferência. Saldo e extrato são gravados juntos: ou tudo, ou nada. */
@Service
public class OperacaoService {

    private final ContaRepository contaRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public OperacaoService(ContaRepository contaRepository, MovimentacaoRepository movimentacaoRepository) {
        this.contaRepository = contaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    @Transactional
    public ContaResponse depositar(Long id, BigDecimal valor) {
        ContaBancaria conta = travar(id);
        creditar(conta, valor, TipoMovimentacao.DEPOSITO, "Depósito");
        return new ContaResponse(conta);
    }

    @Transactional
    public ContaResponse sacar(Long id, BigDecimal valor) {
        ContaBancaria conta = travar(id);
        debitar(conta, valor, TipoMovimentacao.SAQUE, "Saque");
        return new ContaResponse(conta);
    }

    @Transactional
    public ContaResponse transferir(Long origemId, TransferenciaRequest dto) {
        if (origemId.equals(dto.destinoId())) {
            throw new RegraDeNegocioException("Escolha uma conta de destino diferente.");
        }
        // Trava sempre a menor primeiro: duas transferências cruzadas não ficam uma esperando a outra
        ContaBancaria menor = travar(Math.min(origemId, dto.destinoId()));
        ContaBancaria maior = travar(Math.max(origemId, dto.destinoId()));
        ContaBancaria origem = menor.getId().equals(origemId) ? menor : maior;
        ContaBancaria destino = origem == menor ? maior : menor;

        debitar(origem, dto.valor(), TipoMovimentacao.TRANSFERENCIA_ENVIADA, "Para " + identificar(destino));
        creditar(destino, dto.valor(), TipoMovimentacao.TRANSFERENCIA_RECEBIDA, "De " + identificar(origem));
        return new ContaResponse(origem);
    }

    private void debitar(ContaBancaria conta, BigDecimal valor, TipoMovimentacao tipo, String descricao) {
        conta.sacar(valor);
        registrar(conta, tipo, descricao, valor.negate(), conta.consultarSaldo());
    }

    /** O imposto, quando existe, aparece em uma linha própria do extrato. */
    private void creditar(ContaBancaria conta, BigDecimal valor, TipoMovimentacao tipo, String descricao) {
        BigDecimal imposto = conta.calcularImposto(valor);
        conta.depositar(valor);
        registrar(conta, tipo, descricao, valor, conta.consultarSaldo().add(imposto));
        if (imposto.signum() > 0) {
            registrar(conta, TipoMovimentacao.IMPOSTO, "Imposto de 1% sobre o depósito",
                    imposto.negate(), conta.consultarSaldo());
        }
    }

    private void registrar(ContaBancaria conta, TipoMovimentacao tipo, String descricao,
                           BigDecimal valor, BigDecimal saldoDepois) {
        movimentacaoRepository.save(new Movimentacao(conta, tipo, descricao, valor, saldoDepois));
    }

    private ContaBancaria travar(Long id) {
        return contaRepository.buscarTravando(id).orElseThrow(() -> ContaService.naoEncontrada(id));
    }

    private String identificar(ContaBancaria conta) {
        return conta.getCliente().getNome() + ", conta " + conta.getId();
    }
}
