package com.uc15.sharpWeb.model;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryAgendamento extends JpaRepository<AgendamentoEntity, Integer>{
    List<AgendamentoEntity> findByCliente_NomeContainingIgnoreCase(String nome);
    List<AgendamentoEntity> findByServico_NomeContainingIgnoreCase(String nome);
    List<AgendamentoEntity> findByProfissional_NomeContainingIgnoreCase(String nome);
    List<AgendamentoEntity> findByStatus(AgendamentoEntity.Status status);
    List<AgendamentoEntity> findByProfissional_IdAndData(Integer id, LocalDate data);
    List<AgendamentoEntity> findByProfissional_Id(Integer id);
    List<AgendamentoEntity> findByCliente_IdAndData(Integer id, LocalDate data);
    List<AgendamentoEntity> findByCliente_Id(Integer id);
    List<AgendamentoEntity> findByServico_Id(Integer id);
}
