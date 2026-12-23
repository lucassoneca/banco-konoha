package br.com.lucasbezerra.bancokonoha.controller;

import br.com.lucasbezerra.bancokonoha.dto.ContaResponse;
import br.com.lucasbezerra.bancokonoha.dto.TransferenciaRequest;
import br.com.lucasbezerra.bancokonoha.dto.ValorRequest;
import br.com.lucasbezerra.bancokonoha.service.OperacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Operações")
@RestController
@RequestMapping("/api/contas/{id}")
public class OperacaoController {

    private final OperacaoService service;

    public OperacaoController(OperacaoService service) {
        this.service = service;
    }

    @Operation(summary = "Depositar")
    @PostMapping("/depositos")
    public ResponseEntity<ContaResponse> depositar(@PathVariable Long id, @RequestBody @Valid ValorRequest dto) {
        return ResponseEntity.ok(service.depositar(id, dto.valor()));
    }

    @Operation(summary = "Sacar")
    @PostMapping("/saques")
    public ResponseEntity<ContaResponse> sacar(@PathVariable Long id, @RequestBody @Valid ValorRequest dto) {
        return ResponseEntity.ok(service.sacar(id, dto.valor()));
    }

    @Operation(summary = "Transferir para outra conta")
    @PostMapping("/transferencias")
    public ResponseEntity<ContaResponse> transferir(@PathVariable Long id,
                                                    @RequestBody @Valid TransferenciaRequest dto) {
        return ResponseEntity.ok(service.transferir(id, dto));
    }
}
