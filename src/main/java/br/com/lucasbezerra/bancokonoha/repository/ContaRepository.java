package br.com.lucasbezerra.bancokonoha.repository;

import br.com.lucasbezerra.bancokonoha.model.ContaBancaria;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ContaRepository extends JpaRepository<ContaBancaria, Long> {

    List<ContaBancaria> findByClienteId(Long clienteId);

    @Query("SELECT c FROM ContaBancaria c JOIN FETCH c.cliente ORDER BY c.cliente.nome, c.id")
    List<ContaBancaria> listarComCliente();

    @Query("SELECT c FROM ContaBancaria c JOIN FETCH c.cliente WHERE c.id = :id")
    Optional<ContaBancaria> buscarComCliente(Long id);

    /** Trava a conta até o fim da operação, para dois saques ao mesmo tempo não usarem o mesmo saldo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM ContaBancaria c WHERE c.id = :id")
    Optional<ContaBancaria> buscarTravando(Long id);
}
