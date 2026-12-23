package com.uc15.sharpWeb.model;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryClientes extends JpaRepository<ClientesEntity, Integer>{
    ClientesEntity findByNome(String nome);
    List<ClientesEntity> findByNomeContainingIgnoreCase(String nome);
    List<ClientesEntity> findByEmail(String email);
    List<ClientesEntity> findByEmailStartingWith(String email);
    boolean existsByEmail(String email);
    boolean existsByTelefone(String telefone);
}
