package com.uc15.sharpWeb.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

//Modelo de Objeto e entidade do Banco de Dados
@Data
@Entity
@Table(name="servicos")
public class ServicosEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message="nome do serviço não deve ser vazio")
    private String nome;
    private String descricao;
    private Double preco;
}
