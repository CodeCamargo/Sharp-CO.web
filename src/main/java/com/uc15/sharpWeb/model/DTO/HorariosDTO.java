
package com.uc15.sharpWeb.model.DTO;

import com.uc15.sharpWeb.model.ProfissionaisEntity;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class HorariosDTO {
    LocalTime inicio;
    LocalTime pausa;
    LocalTime fim; //expediente
    
    ProfissionaisEntity profissional;
    LocalDate data;
    List<LocalTime> horários  = new ArrayList<>();
   
    LocalDate dataInicio;
    LocalDate dataFim;
    
    public static HorariosDTO voltaExpediente(ProfissionaisEntity prof){
        HorariosDTO horarios = null;
        horarios.setInicio(prof.getInicio()); horarios.setPausa(prof.getPausa()); horarios.setFim(prof.getFim());
        return horarios;
    }
   
    
}
