
package com.uc15.sharpWeb.model.DTO;

import java.time.LocalDate;
import java.time.LocalTime;
import lombok.Data;

@Data
public class AgendamentoDTO {
    String nomeProf;
    LocalDate data;
    LocalTime horario;
    String login;
    String nomeServico;
}
