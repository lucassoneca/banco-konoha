package br.com.lucasbezerra.bancokonoha.controller;

import br.com.lucasbezerra.bancokonoha.dto.ClienteRequest;
import br.com.lucasbezerra.bancokonoha.dto.ContaRequest;
import br.com.lucasbezerra.bancokonoha.dto.ContaResponse;
import br.com.lucasbezerra.bancokonoha.dto.MovimentacaoResponse;
import br.com.lucasbezerra.bancokonoha.service.ContaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Contas")
@RestController
@RequestMapping("/api")
public class ContaController {

    private final ContaService service;

    public ContaController(ContaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar as contas")
    @GetMapping("/contas")
    public ResponseEntity<List<ContaResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @Operation(summary = "Consultar uma conta")
    @GetMapping("/contas/{id}")
    public ResponseEntity<ContaResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscar(id));
    }

    @Operation(summary = "Ver as últimas 100 movimentações")
    @GetMapping("/contas/{id}/extrato")
    public ResponseEntity<List<MovimentacaoResponse>> extrato(@PathVariable Long id) {
        return ResponseEntity.ok(service.extrato(id));
    }

    @Operation(summary = "Abrir outra conta para um cliente")
    @PostMapping("/contas")
    public ResponseEntity<ContaResponse> abrirConta(@RequestBody @Valid ContaRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.abrirConta(dto));
    }

    @Operation(summary = "Cadastrar um cliente com a primeira conta")
    @PostMapping("/clientes")
    public ResponseEntity<ContaResponse> cadastrarCliente(@RequestBody @Valid ClienteRequest dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrarCliente(dto));
    }
}
