
package com.uc15.sharpWeb.Services;

import com.uc15.sharpWeb.model.DTO.HorariosDTO;
import com.uc15.sharpWeb.model.ProfissionaisEntity;
import com.uc15.sharpWeb.model.RepositoryProfissionais;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicesProfissionais {
    @Autowired
    RepositoryProfissionais repoProfissional;
    @Autowired
    Validator validator;
    
    public List<ProfissionaisEntity> localizaNome(String nome){
        List<ProfissionaisEntity> lista = repoProfissional.findByNomeContainingIgnoreCase(nome);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profissional não encontrado."
            );
        }else{
            return lista;
        }
    }
    public ProfissionaisEntity localizaId(Integer id){
        return repoProfissional.findById(id).orElseThrow(()-> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profissional não encontrado."
            ));
    }
    public List<ProfissionaisEntity> voltaLista(){
        List<ProfissionaisEntity> lista = repoProfissional.findAll();
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de profissionais não econtrada."
            );
        }else{
            return lista;
        }
    }
    public void validaCampos(ProfissionaisEntity profissional){
        if(repoProfissional.existsByNome(profissional.getNome())){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Profissional com esse nome já está cadastrado."
            );
        }
        if(repoProfissional.existsByEmail(profissional.getEmail())){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Profissional com esse email já está cadastrado."
            );
        }
        if(repoProfissional.existsByTelefone(profissional.getTelefone())){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Profissional com esse telefone já está cadastrado."
            );
        }
    }
    public void cadastra(@Valid ProfissionaisEntity profissional){
        validaCampos(profissional);
        profissional.setId(null);
        repoProfissional.save(profissional);
    }
    public void atualiza(ProfissionaisEntity profAtualizado){
        ProfissionaisEntity prof = localizaId(profAtualizado.getId());
        prof.setCargo(profAtualizado.getCargo()!=null? profAtualizado.getCargo():prof.getCargo());
        prof.setEmail(profAtualizado.getEmail()!=null? profAtualizado.getEmail():prof.getEmail());
        prof.setNome(profAtualizado.getNome()!=null? profAtualizado.getNome():prof.getNome());
        prof.setTelefone(profAtualizado.getTelefone()!=null? profAtualizado.getTelefone():prof.getTelefone());
        prof.setInicio(profAtualizado.getInicio()!=null? profAtualizado.getInicio():prof.getInicio());
        prof.setPausa(profAtualizado.getPausa()!= null? profAtualizado.getPausa():prof.getPausa());
        prof.setFim(profAtualizado.getFim()!=null? profAtualizado.getFim():prof.getFim());
        Set<ConstraintViolation<ProfissionaisEntity>> erros =
            validator.validate(prof);
        if (!erros.isEmpty()) {
            throw new ConstraintViolationException(erros);
        }
        repoProfissional.save(prof);
    }
    public void deleta(Integer id){
        ProfissionaisEntity prof = localizaId(id);
        repoProfissional.delete(prof);
    }
    public HorariosDTO voltaExpediente(ProfissionaisEntity prof){
        prof = localizaNome(prof.getNome()).getLast();
        return HorariosDTO.voltaExpediente(prof);
    }
}
