package br.com.lucasbezerra.bancokonoha.service;

import br.com.lucasbezerra.bancokonoha.dto.ClienteRequest;
import br.com.lucasbezerra.bancokonoha.dto.ContaRequest;
import br.com.lucasbezerra.bancokonoha.dto.ContaResponse;
import br.com.lucasbezerra.bancokonoha.dto.MovimentacaoResponse;
import br.com.lucasbezerra.bancokonoha.exception.RecursoNaoEncontradoException;
import br.com.lucasbezerra.bancokonoha.exception.RegraDeNegocioException;
import br.com.lucasbezerra.bancokonoha.model.Cliente;
import br.com.lucasbezerra.bancokonoha.model.ContaBancaria;
import br.com.lucasbezerra.bancokonoha.model.ContaCorrente;
import br.com.lucasbezerra.bancokonoha.model.ContaPoupanca;
import br.com.lucasbezerra.bancokonoha.model.TipoConta;
import br.com.lucasbezerra.bancokonoha.repository.ClienteRepository;
import br.com.lucasbezerra.bancokonoha.repository.ContaRepository;
import br.com.lucasbezerra.bancokonoha.repository.MovimentacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Abertura e consulta de contas. Quem mexe no dinheiro é o OperacaoService. */
@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final ClienteRepository clienteRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public ContaService(ContaRepository contaRepository, ClienteRepository clienteRepository,
                        MovimentacaoRepository movimentacaoRepository) {
        this.contaRepository = contaRepository;
        this.clienteRepository = clienteRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    public List<ContaResponse> listar() {
        return contaRepository.listarComCliente().stream().map(ContaResponse::new).toList();
    }

    public ContaResponse buscar(Long id) {
        return contaRepository.buscarComCliente(id).map(ContaResponse::new).orElseThrow(() -> naoEncontrada(id));
    }

    public List<MovimentacaoResponse> extrato(Long id) {
        if (!contaRepository.existsById(id)) throw naoEncontrada(id);
        return movimentacaoRepository.findTop100ByContaIdOrderByIdDesc(id).stream()
                .map(MovimentacaoResponse::new).toList();
    }

    @Transactional
    public ContaResponse cadastrarCliente(ClienteRequest dto) {
        Cliente cliente = clienteRepository.save(new Cliente(dto.nome().trim()));
        return new ContaResponse(contaRepository.save(novaConta(dto.tipo(), cliente)));
    }

    @Transactional
    public ContaResponse abrirConta(ContaRequest dto) {
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
        boolean jaTem = contaRepository.findByClienteId(cliente.getId()).stream()
                .anyMatch(conta -> conta.getTipo() == dto.tipo());
        if (jaTem) {
            throw new RegraDeNegocioException(cliente.getNome() + " já tem uma conta deste tipo.");
        }
        return new ContaResponse(contaRepository.save(novaConta(dto.tipo(), cliente)));
    }

    private ContaBancaria novaConta(TipoConta tipo, Cliente cliente) {
        return switch (tipo) {
            case CORRENTE -> new ContaCorrente(cliente);
            case POUPANCA -> new ContaPoupanca(cliente);
        };
    }

    static RecursoNaoEncontradoException naoEncontrada(Long id) {
        return new RecursoNaoEncontradoException("A conta " + id + " não existe.");
    }
}
