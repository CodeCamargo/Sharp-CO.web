
package com.uc15.sharpWeb.model.DTO;

import com.uc15.sharpWeb.model.ClientesEntity;
import lombok.Data;

@Data
public class preCadastroDTO {
    private ClientesEntity cliente;
    private String nomeProf;
    private String nomeServ;
}
