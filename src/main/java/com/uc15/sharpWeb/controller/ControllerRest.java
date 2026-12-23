
package com.uc15.sharpWeb.controller;

import com.uc15.sharpWeb.Services.ServicesAgendamento;
import com.uc15.sharpWeb.Services.ServicesClientes;
import com.uc15.sharpWeb.Services.ServicesProfissionais;
import com.uc15.sharpWeb.Services.ServicesServicos;
import com.uc15.sharpWeb.Services.ServicesUsuario;
import com.uc15.sharpWeb.model.AgendamentoEntity;
import com.uc15.sharpWeb.model.ClientesEntity;
import com.uc15.sharpWeb.model.DTO.AgendaDTO;
import com.uc15.sharpWeb.model.DTO.AgendamentoDTO;
import com.uc15.sharpWeb.model.UsuarioEntity;
import com.uc15.sharpWeb.model.DTO.CadastroDTO;
import com.uc15.sharpWeb.model.DTO.GestaoDTO;
import com.uc15.sharpWeb.model.DTO.HorariosDTO;
import com.uc15.sharpWeb.model.DTO.ProfissionaisDadosDTO;
import com.uc15.sharpWeb.model.DTO.preCadastroDTO;
import com.uc15.sharpWeb.model.ProfissionaisEntity;
import com.uc15.sharpWeb.model.ServicosEntity;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class ControllerRest {
    @Autowired
    ServicesClientes clienteServ;
    @Autowired
    ServicesUsuario usuarioServ;
    @Autowired
    ServicesProfissionais profServ;
    @Autowired
    ServicesServicos servicosServ;
    @Autowired 
    ServicesAgendamento agendaServ;
    
    @PostMapping("/preCadastro")
    public ResponseEntity<?> preCadastro(@RequestBody preCadastroDTO dados,HttpSession sessionPreCadastro){
        sessionPreCadastro.setAttribute("preCadastro", dados);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/preCadastro")
    public ResponseEntity<?> retornaPreCadastro(HttpSession sessionPreCadastro){
        preCadastroDTO dados = (preCadastroDTO) sessionPreCadastro.getAttribute("preCadastro");
        ClientesEntity cliente = dados != null? dados.getCliente(): null;
        return new ResponseEntity<>(cliente,HttpStatus.OK);
    }
    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastroCliente(@RequestBody @Valid CadastroDTO cadastro, HttpSession session){
        ClientesEntity cliente = cadastro.getCliente();
        UsuarioEntity usuario = cadastro.getUsuario();
        clienteServ.verificaEmailTelefone(cliente);
        usuarioServ.verificaLogin(usuario);
        cliente = clienteServ.cadastra(cliente);
        usuario.setTipo(UsuarioEntity.TipoUsuario.CLIENTE);
        usuario.setIdTipo(cliente.getId());
        usuarioServ.cadastra(usuario);
        session.setAttribute("cliente", usuario);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @GetMapping("/dadosAgenda") //abre tela AgendaCliente
    public ResponseEntity<?> dadosAgenda(HttpSession session){
        UsuarioEntity user = (UsuarioEntity) session.getAttribute("cliente");
        ClientesEntity cliente = clienteServ.encontraId(user.getIdTipo());
        AgendaDTO dados = new AgendaDTO();Integer idCliente = cliente.getId(); List<String> profissionais = new ArrayList<String>(); List<String> servicos = new ArrayList<String>();        
        profServ.voltaLista().forEach(profissional->{profissionais.add(profissional.getNome());});
        servicosServ.voltaLista().forEach(servico->{servicos.add(servico.getNome());});
        dados.setProfissionais(profissionais); dados.setServicos(servicos); dados.setLogin(user.getLogin());
        return new ResponseEntity<>(dados, HttpStatus.OK);
    }
    @GetMapping("/preencheProfissionais")
    public ResponseEntity<?> profissionais(){
        List<String> profissionais = new ArrayList<String>();
        profServ.voltaLista().forEach(profissional->{profissionais.add(profissional.getNome());});
        return new ResponseEntity<>(profissionais, HttpStatus.OK);
    }
    @PostMapping("/horariosExpediente") 
    public ResponseEntity<?> expediente(@RequestBody ProfissionaisEntity nomeProf){
        HorariosDTO horarios = profServ.voltaExpediente(nomeProf);
        return new ResponseEntity<>(horarios, HttpStatus.OK);
    }
    @PostMapping("/horariosDisponiveis") //Após escolher diaProfissional
    public ResponseEntity<?> disponiveis(@RequestBody HorariosDTO dados){
        dados.setProfissional(profServ.localizaNome(dados.getProfissional().getNome()).getLast());
        List<LocalTime> disponivel = agendaServ.voltaHorarioDisponivel(dados);
        return new ResponseEntity<>(disponivel, HttpStatus.OK);
    }
    @PostMapping("/diaDisponivel") //Após escolher Profissional
    public ResponseEntity<?> dias(@RequestBody HorariosDTO dados){
        dados.setProfissional(profServ.localizaNome(dados.getProfissional().getNome()).getLast());
        boolean disponivel = agendaServ.diaDisponivel(dados); //precisa nomeProf e data
        return new ResponseEntity<>(disponivel, HttpStatus.OK);
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UsuarioEntity usuario, HttpSession sessaoLogin){
        String url = new String();
        switch(usuarioServ.login(usuario)){
            case UsuarioEntity.TipoUsuario.ADMINISTRACAO:
                url = "gestao";
                break;
            
            case UsuarioEntity.TipoUsuario.CLIENTE:
                url = "agenda";
                sessaoLogin.setAttribute("cliente", usuarioServ.localizaLogin(usuario.getLogin()));
                break;
                
            case UsuarioEntity.TipoUsuario.PROFISSIONAL:
                url = "agendamentos";
                sessaoLogin.setAttribute("profissional", usuarioServ.localizaLogin(usuario.getLogin()).getLogin());
                break;
        }
        return new ResponseEntity<>(url, HttpStatus.OK);
    }
    @PostMapping("/cadastraAgendamento")
    public ResponseEntity<?> novoAgendamento(@RequestBody AgendamentoDTO dados){
        ProfissionaisEntity profissional = profServ.localizaNome(dados.getNomeProf()).getLast();
        ClientesEntity cliente = clienteServ.encontraId(usuarioServ.localizaLogin(dados.getLogin()).getIdTipo());
        ServicosEntity servico = dados.getNomeServico().equals("empty")? null:  servicosServ.procuraNome(dados.getNomeServico()).getLast();
        LocalDate data = dados.getData();
        LocalTime horario = dados.getHorario();
        AgendamentoEntity agendamento = new AgendamentoEntity();
        agendamento.setCliente(cliente);agendamento.setProfissional(profissional);agendamento.setServico(servico);
        agendamento.setData(data);agendamento.setHorario(horario);
        agendaServ.cadastra(agendamento);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @GetMapping("/agendamentoProfissional")
    public ResponseEntity<?> retornaAgenda(HttpSession sessaoLogin){
        ProfissionaisDadosDTO dados = new ProfissionaisDadosDTO();
        String login =(String)sessaoLogin.getAttribute("profissional");
        ProfissionaisEntity profissional = profServ.localizaId(usuarioServ.localizaLogin(login).getIdTipo());
        dados.setLista(agendaServ.agendamentosProfissional(profissional.getId()));
        dados.setLogin(login);
        return new ResponseEntity<>(dados, HttpStatus.OK);
    }
    @PostMapping("/agendamentoConcluido")
    public ResponseEntity<?> marcarConclusão(@RequestBody Integer id){
        agendaServ.concluido(id);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/agendamentoCancelado")
    public ResponseEntity<?> marcarCancelado(@RequestBody Integer id){
        agendaServ.cancelado(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/dadosGestao")
    public ResponseEntity<?> paginaGestao(){
        GestaoDTO dadosGestao = new GestaoDTO();
        dadosGestao.setAgendamentos(agendaServ.dadosAgenda());
        dadosGestao.setProfissionais(profServ.voltaLista());
        dadosGestao.setClientes(clienteServ.retornaLista());
        dadosGestao.setServicos(servicosServ.voltaLista());
        return new ResponseEntity<>(dadosGestao, HttpStatus.OK);
    }
    
    @PostMapping("/excluir")
    public ResponseEntity<?> excluirObjeto(@RequestBody GestaoDTO dados){
        Integer id = dados.getId();
        switch(dados.getTipo()){
            case "agendamento":
                agendaServ.deleta(id);
                break;
            case "profissional":
                agendaServ.deletaPorProfissional(id);
                profServ.deleta(id);
                usuarioServ.deletaIdTipo(UsuarioEntity.TipoUsuario.PROFISSIONAL, id);
                break;
            case "cliente":
                agendaServ.deletaPorCliente(id);
                clienteServ.deleta(id);
                usuarioServ.deletaIdTipo(UsuarioEntity.TipoUsuario.CLIENTE, id);
                break;
            case "servico":
                agendaServ.deletaPorServico(id);
                servicosServ.deleta(id);
                break;
        }
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/salvaAgendamento")
    public ResponseEntity<?> cadastraAgendamento(@RequestBody AgendamentoEntity agendamento){        
        agendaServ.cadastra(agendamento);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    
    @PutMapping("/salvaAgendamento")
    public ResponseEntity<?> atualizaAgendamento(@RequestBody AgendamentoEntity agendamento){
        agendaServ.atualiza(agendamento, agendamento.getId());
        return new ResponseEntity<>(HttpStatus.OK);
    }
    
    @PostMapping("/salvaProfissional")
    public ResponseEntity<?> cadastraProfissional(@RequestBody CadastroDTO dados){
        profServ.validaCampos(dados.getProfissional());
        usuarioServ.verificaLogin(dados.getUsuario());
        profServ.cadastra(dados.getProfissional());
        ProfissionaisEntity profissional = profServ.localizaNome(dados.getProfissional().getNome()).getLast();
        UsuarioEntity user = dados.getUsuario();
        user.setIdTipo(profissional.getId());
        user.setTipo(UsuarioEntity.TipoUsuario.PROFISSIONAL);
        usuarioServ.cadastra(user);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @PutMapping("/salvaProfissional")
    public ResponseEntity<?> atualizaProfissional(@RequestBody ProfissionaisEntity profissional){
        profServ.atualiza(profissional);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    
    @PostMapping("/salvaCliente")
    public ResponseEntity<?> salvaCliente(@RequestBody CadastroDTO dados){
        clienteServ.cadastra(dados.getCliente());
        ClientesEntity cliente = clienteServ.encontraNome(dados.getCliente().getNome());
        UsuarioEntity user = dados.getUsuario();
        user.setTipo(UsuarioEntity.TipoUsuario.CLIENTE);
        user.setIdTipo(cliente.getId());
        usuarioServ.cadastra(user);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @PutMapping("/salvaCliente")
    public ResponseEntity<?> atualizaCliente(@RequestBody ClientesEntity cliente){
        clienteServ.atualiza(cliente);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    
    @PostMapping("/salvaServico")
    public ResponseEntity<?> salvaServico(@RequestBody ServicosEntity servico){
        servicosServ.cadastra(servico);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @PutMapping("/salvaServico")
    public ResponseEntity<?> atualizaServico(@RequestBody ServicosEntity servico){
        servicosServ.atualiza(servico);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
