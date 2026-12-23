package com.uc15.sharpWeb.Services;

import com.uc15.sharpWeb.model.DTO.tools.Cripto;
import com.uc15.sharpWeb.model.RepositoryUsuario;
import com.uc15.sharpWeb.model.UsuarioEntity;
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
public class ServicesUsuario {
    @Autowired
    RepositoryUsuario repoUsuario;
    @Autowired
    Validator validator;
    
    public List<UsuarioEntity> voltaLista(){
        return repoUsuario.findAll();
    }
    public UsuarioEntity localizaId(Integer id){
        return repoUsuario.findById(id).orElseThrow(()-> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Usuario não encontrado."
            ));
    }
    public List<UsuarioEntity> localizaTipo(UsuarioEntity.TipoUsuario tipo){
        return repoUsuario.findByTipo(tipo);
    }
    public UsuarioEntity localizaLogin(String login){
        List<UsuarioEntity> lista = repoUsuario.findByLogin(login);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Login não encontrado."
            );
        }else{
            return lista.getLast();
        }
    }
    public void verificaLogin(UsuarioEntity usuario){
        if(repoUsuario.existsByLogin(usuario.getLogin())){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este login já está em uso."
            );
        }
    }
    public void cadastra(@Valid UsuarioEntity usuario){
        verificaLogin(usuario);
        usuario.setId(null);
        String senha = Cripto.cript(usuario.getSenha());
        usuario.setSenha(senha);
        repoUsuario.save(usuario);
    }
    public UsuarioEntity.TipoUsuario login(UsuarioEntity usuario){
        if(!repoUsuario.existsByLogin(usuario.getLogin())){
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Login não encontrado."
            );
        }
        
        List<UsuarioEntity> listaUser = repoUsuario.findByLogin(usuario.getLogin());
        UsuarioEntity userLocal = listaUser.getLast();
        
        if(!Cripto.checaSenha(usuario.getSenha(), userLocal.getSenha())){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Senha incorreta."
            );
        }
        
        return userLocal.getTipo();
    }
    public void atualiza(UsuarioEntity usuarioAtualizado, Integer id){
        UsuarioEntity usuario = localizaId(id);
        usuario.setIdTipo(usuarioAtualizado.getIdTipo()!= null? usuarioAtualizado.getIdTipo():usuario.getIdTipo());
        usuario.setLogin(usuarioAtualizado.getLogin()!= null? usuarioAtualizado.getLogin():usuario.getLogin());
        usuario.setSenha(usuarioAtualizado.getSenha()!= null? usuarioAtualizado.getSenha():usuario.getSenha());
        usuario.setTipo(usuarioAtualizado.getTipo()!=null? usuarioAtualizado.getTipo():usuario.getTipo());
        Set<ConstraintViolation<UsuarioEntity>> erros =
            validator.validate(usuario);
        if (!erros.isEmpty()) {
            throw new ConstraintViolationException(erros);
        }
        repoUsuario.save(usuario);
    }
    public void deleta(Integer id){
        UsuarioEntity usuario = localizaId(id);
        repoUsuario.delete(usuario);
    }
    public void deletaIdTipo(UsuarioEntity.TipoUsuario tipo, Integer idTipo){
        UsuarioEntity usuario = repoUsuario.findByTipoAndIdTipo(tipo, idTipo);
        repoUsuario.delete(usuario);
    }
}
