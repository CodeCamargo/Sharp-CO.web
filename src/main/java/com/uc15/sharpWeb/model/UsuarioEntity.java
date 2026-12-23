package com.uc15.sharpWeb.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

//Modelo de Objeto e entidade do Banco de Dados
@Data
@Entity
@Table(name="usuario")
public class UsuarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message="Login deve ser preenchido")
    @Size(min=4,max=10, message="Login deve ter entre 4 a 10 caracteres")
    private String login;
    @Enumerated(EnumType.STRING)
    private TipoUsuario tipo;
    public enum TipoUsuario {
    CLIENTE,
    PROFISSIONAL,
    ADMINISTRACAO
    }
    @NotNull(message="idTipo não pode ser vazio")
    private Integer idTipo;
    @NotBlank(message="Senha deve ser preenchida")
    @Size(min=4, message="Senha deve conter mais de 8 caracteres")
    private String senha; 
}
