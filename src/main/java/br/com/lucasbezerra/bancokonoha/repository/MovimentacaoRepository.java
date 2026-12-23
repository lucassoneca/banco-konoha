package br.com.lucasbezerra.bancokonoha.repository;

import br.com.lucasbezerra.bancokonoha.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    List<Movimentacao> findTop100ByContaIdOrderByIdDesc(Long contaId);
}
