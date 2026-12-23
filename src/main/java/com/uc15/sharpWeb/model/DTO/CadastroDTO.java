
package com.uc15.sharpWeb.model.DTO;

import com.uc15.sharpWeb.model.ClientesEntity;
import com.uc15.sharpWeb.model.ProfissionaisEntity;
import com.uc15.sharpWeb.model.UsuarioEntity;
import jakarta.validation.Valid;
import lombok.Data;

@Data
public class CadastroDTO {
    UsuarioEntity usuario;
    @Valid
    ClientesEntity cliente;
    
    ProfissionaisEntity profissional;
}
