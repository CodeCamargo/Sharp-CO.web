package com.uc15.sharpWeb.model;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryServicos extends JpaRepository<ServicosEntity, Integer>{
    List<ServicosEntity> findByNomeContainingIgnoreCase(String nome);
    List<ServicosEntity> findByPrecoContainingIgnoreCase(double preco);
}
