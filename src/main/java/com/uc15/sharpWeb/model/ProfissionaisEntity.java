package com.uc15.sharpWeb.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalTime;
import lombok.Data;

//Modelo de Objeto e entidade do Banco de Dados
@Data
@Entity
@Table(name="profissionais")
public class ProfissionaisEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotBlank(message="nome do profissional não deve ser vazio")
    private String nome;
    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    private String email;
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(
        regexp = "^\\(?\\d{2}\\)?\\s?9?\\d{4}-?\\d{4}$",
        message = "Telefone inválido"
    )
    private String telefone;
    private String cargo;
    @NotNull(message = "Inicio de expediente é obrigatório")
    private LocalTime inicio;
    @AssertTrue(message = "O início deve ser uma hora fechada (minutos 00)")
    public boolean isInicioValido() {
        return inicio == null || inicio.getMinute() == 0;
    }
    @NotNull(message = "Fim de expediente é obrigatório")
    private LocalTime fim;
    @AssertTrue(message = "O fim deve ser uma hora fechada (minutos 00)")
    public boolean isFimValido() {
        return fim == null || fim.getMinute() == 0;
    }
    @NotNull(message = "Pausa é obrigatório")
    private LocalTime pausa;
    @AssertTrue(message = "A pausa deve ser uma hora fechada (minutos 00)")
    public boolean isPausaValido() {
        return pausa == null || pausa.getMinute() == 0;
    }
}