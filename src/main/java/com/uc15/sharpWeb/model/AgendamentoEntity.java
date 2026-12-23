package com.uc15.sharpWeb.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

//Modelo de Objeto e entidade do Banco de Dados
@Data
@Entity
@Table(name="agendamento")
public class AgendamentoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotNull(message = "Cliente obrigatório")
    @Valid
    @ManyToOne
    private ClientesEntity cliente;
    @NotNull(message = "Profissional obrigatório")
    @Valid
    @ManyToOne
    private ProfissionaisEntity profissional;
    @Valid
    @ManyToOne
    private ServicosEntity servico;
    @NotNull(message="Data deve ser preenchido")
    private LocalDate data;
    @NotNull(message="Horario deve ser preenchido")
    private LocalTime horario;
    @Enumerated(EnumType.STRING)
    private Status status;
    public enum Status{
        AGENDADO("Agendado"),
        CONCLUIDO("Concluído"),
        CANCELADO("Cancelado");
        
        private String descricao;
        
        Status(String descricao){
        this.descricao = descricao;
    }
        public String getDescricao(){
            return descricao;
        }
    }
}
