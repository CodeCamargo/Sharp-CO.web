
package com.uc15.sharpWeb.model.DTO;

import com.uc15.sharpWeb.model.AgendamentoEntity;
import java.util.List;
import lombok.Data;

@Data
public class ProfissionaisDadosDTO {
    List<AgendamentoEntity> lista;
    String login;
}
