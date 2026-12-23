package com.uc15.sharpWeb.Services;

import com.uc15.sharpWeb.model.ProfissionaisEntity;
import com.uc15.sharpWeb.model.RepositoryServicos;
import com.uc15.sharpWeb.model.ServicosEntity;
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
public class ServicesServicos {
    @Autowired
    RepositoryServicos repoServicos;
    @Autowired
    Validator validator;
    
    public ServicosEntity localizaId(Integer id){
        return repoServicos.findById(id).orElseThrow(()-> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Serviço não encontrado."
            ));
    }
    public List<ServicosEntity> voltaLista(){
        List<ServicosEntity> lista = repoServicos.findAll();
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de serviços não econtrada."
            );
        }else{
            return lista;
        }
    }
    public List<ServicosEntity> procuraNome(String nome){
        List<ServicosEntity> lista = repoServicos.findByNomeContainingIgnoreCase(nome);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Serviço não econtrado."
            );
        }else{
            return lista;
        }
    }
    public List<ServicosEntity> procuraPreco(double preco){
        List<ServicosEntity> lista = repoServicos.findByPrecoContainingIgnoreCase(preco);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Serviço não econtrado."
            );
        }else{
            return lista;
        }
    }
    public void cadastra(@Valid ServicosEntity servicos){
        servicos.setId(null);
        repoServicos.save(servicos);
    }
    public void atualiza(ServicosEntity servicosAtualizado){
        ServicosEntity servicos = localizaId(servicosAtualizado.getId());
        servicos.setNome(servicosAtualizado.getNome() != null? servicosAtualizado.getNome() : servicos.getNome());
        servicos.setDescricao(servicosAtualizado.getDescricao() != null? servicosAtualizado.getDescricao() : servicos.getDescricao());
        servicos.setPreco(servicosAtualizado.getPreco() != null? servicosAtualizado.getPreco() : servicos.getPreco());
        Set<ConstraintViolation<ServicosEntity>> erros =
            validator.validate(servicos);
        if (!erros.isEmpty()) {
            throw new ConstraintViolationException(erros);
        }
        repoServicos.save(servicos);
    }
    public void deleta(Integer id){
        ServicosEntity servicos = localizaId(id);
        repoServicos.delete(servicos);
    }
}
