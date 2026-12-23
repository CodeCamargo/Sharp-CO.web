package com.uc15.sharpWeb.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

//Modelo de Objeto e entidade do Banco de Dados
@Data
@Entity
@Table(name="clientes")
public class ClientesEntity{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message="Nome deve ser preenchido")
    private String nome;
    @NotBlank(message="Email deve ser preenchido")
    @Email(message="Email deve ser valido")
    private String email;
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(
        regexp = "^\\(?\\d{2}\\)?\\s?9?\\d{4}-?\\d{4}$",
        message = "Telefone inválido"
    )
    private String telefone;
}