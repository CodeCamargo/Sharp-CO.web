package com.uc15.sharpWeb.model;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryProfissionais extends JpaRepository<ProfissionaisEntity, Integer>{
    List<ProfissionaisEntity> findByNomeContainingIgnoreCase(String nome);
    List<ProfissionaisEntity> findByCargo(String cargo);
    List<ProfissionaisEntity> findByInicio(Integer inicio);
    List<ProfissionaisEntity> findByFim(Integer fim);
    boolean existsByNome(String nome);
    boolean existsByEmail(String email);
    boolean existsByTelefone(String telefone);
}
