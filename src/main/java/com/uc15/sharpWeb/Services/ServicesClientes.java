
package com.uc15.sharpWeb.Services;

import com.uc15.sharpWeb.model.ClientesEntity;
import com.uc15.sharpWeb.model.RepositoryClientes;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicesClientes {
    @Autowired
    RepositoryClientes repoCliente;
    @Autowired
    Validator validator;
    
    public ClientesEntity encontraId(Integer id){
        return repoCliente.findById(id).orElseThrow(()-> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cliente não encontrado."
            ));
    }
    public ClientesEntity encontraEmail(String email){//exclusivo cadastro cliente
        List<ClientesEntity> lista = repoCliente.findByEmail(email);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cliente não econtrado."
            );
        }else{
            return lista.getLast();
        }
    }
    public ClientesEntity encontraNome(String nome){
        ClientesEntity cliente = repoCliente.findByNome(nome);
        if(cliente == null){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Cliente não econtrado."
            );
        }else{
            return cliente;
        }
    }
    public List<ClientesEntity> retornaLista(){//R
        List<ClientesEntity> lista = repoCliente.findAll();
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de clientes não econtrada."
            );
        }else{
            return lista;
        }
    }
    public void verificaEmailTelefone(ClientesEntity cliente){
        if (repoCliente.existsByEmail(cliente.getEmail())) {
            System.out.println(cliente.getEmail());
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este e-mail já está cadastrado."
            );
        }
        
        if (repoCliente.existsByTelefone(cliente.getTelefone())) {
            System.out.println(cliente.getTelefone());
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este telefone já está cadastrado."
            );
        }
    }
    public ClientesEntity cadastra(ClientesEntity cliente){//C
        verificaEmailTelefone(cliente);
        cliente.setId(null);
        repoCliente.save(cliente);
        return encontraEmail(cliente.getEmail());
    }
    public void atualiza(ClientesEntity clienteAtualizado){//U
        ClientesEntity cliente = encontraId(clienteAtualizado.getId());
        cliente.setNome(clienteAtualizado.getNome() != null? clienteAtualizado.getNome() : cliente.getNome());
        cliente.setEmail(clienteAtualizado.getEmail() != null? clienteAtualizado.getEmail() : cliente.getEmail());
        cliente.setTelefone(clienteAtualizado.getTelefone() != null? clienteAtualizado.getTelefone() : cliente.getTelefone());
        Set<ConstraintViolation<ClientesEntity>> erros =
            validator.validate(cliente);
        if (!erros.isEmpty()) {
            throw new ConstraintViolationException(erros);
        }
        repoCliente.save(cliente);
    }
    public void deleta(Integer id){//D
        ClientesEntity cliente = encontraId(id);
        repoCliente.delete(cliente);
    }
}
