
package com.uc15.sharpWeb.model.DTO;

import com.uc15.sharpWeb.model.AgendamentoEntity;
import com.uc15.sharpWeb.model.ClientesEntity;
import com.uc15.sharpWeb.model.ProfissionaisEntity;
import com.uc15.sharpWeb.model.ServicosEntity;
import java.util.List;
import lombok.Data;

@Data
public class GestaoDTO {
    List<AgendamentoEntity> agendamentos;//envia
    List<ProfissionaisEntity> profissionais;
    List<ClientesEntity> clientes;
    List<ServicosEntity> servicos;
    
    String tipo;
    Integer id;
}
