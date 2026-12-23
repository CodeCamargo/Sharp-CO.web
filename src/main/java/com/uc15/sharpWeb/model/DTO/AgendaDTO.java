
package com.uc15.sharpWeb.model.DTO;

import java.util.List;
import lombok.Data;

@Data
public class AgendaDTO {
    String login;
    List<String> profissionais;
    List<String> servicos;
}
