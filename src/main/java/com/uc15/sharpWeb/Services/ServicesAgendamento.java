
package com.uc15.sharpWeb.Services;

import com.uc15.sharpWeb.model.AgendamentoEntity;
import com.uc15.sharpWeb.model.ClientesEntity;
import com.uc15.sharpWeb.model.DTO.HorariosDTO;
import com.uc15.sharpWeb.model.ProfissionaisEntity;
import com.uc15.sharpWeb.model.RepositoryAgendamento;
import com.uc15.sharpWeb.model.ServicosEntity;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServicesAgendamento {
    @Autowired
    RepositoryAgendamento repoAgenda;
    @Autowired
    Validator validator;
    @Autowired
    ServicesProfissionais profServ;
    @Autowired 
    ServicesClientes clienteServ;
    @Autowired
    ServicesServicos servicoServ;
    
    public List<AgendamentoEntity> voltaLista(){
        List<AgendamentoEntity> lista = repoAgenda.findAll();
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de agendamentos não econtrada."
            );
        }else{
            return lista;
        }
    }
    public void deletaAgendamentosPassados(){
        List<AgendamentoEntity> list = repoAgenda.findAll();
        LocalDate hoje = LocalDate.now();
        if(list != null && !list.isEmpty()){
            list.forEach(agendamento-> { 
                if(agendamento.getData().isBefore(hoje)){
                    deleta(agendamento.getId());
                }
            });
        }
    }
    public AgendamentoEntity localizaId(Integer id){
        return repoAgenda.findById(id).orElseThrow(()-> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Agendamento não encontrado."
            ));
    }
    public List<AgendamentoEntity> localizaCliente(String cliente){
        List<AgendamentoEntity> lista = repoAgenda.findByCliente_NomeContainingIgnoreCase(cliente);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de agendamentos não econtrada."
            );
        }else{
            return lista;
        }
    }
    public List<AgendamentoEntity> localizaProfissional(String profissional){
        List<AgendamentoEntity> lista = repoAgenda.findByProfissional_NomeContainingIgnoreCase(profissional);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de agendamentos não econtrada."
            );
        }else{
            return lista;
        }
    }
    public HorariosDTO voltaAgendadosProfissionalData(Integer id, LocalDate data){
        List<AgendamentoEntity> list = repoAgenda.findByProfissional_IdAndData(id, data);
        list.removeIf(agendamento-> agendamento.getStatus() == AgendamentoEntity.Status.CANCELADO
              || agendamento.getStatus() == AgendamentoEntity.Status.CONCLUIDO);
        HorariosDTO oculpados = new HorariosDTO();
        oculpados.setData(data);
        list.forEach(agendamento-> {
            oculpados.getHorários().addLast(agendamento.getHorario());
        });
        return oculpados;
    }
    public List<AgendamentoEntity> agendamentosProfissional(Integer id){
        List<AgendamentoEntity> list = repoAgenda.findByProfissional_Id(id);
        LocalDate hoje = LocalDate.now();
        list.forEach(agendamento-> {agendamento.setProfissional(null);
            String nome = agendamento.getCliente().getNome();ClientesEntity cliente = new ClientesEntity();cliente.setNome(nome); 
            agendamento.setCliente(cliente); 
            if(agendamento.getData().isBefore(hoje)){
                deleta(agendamento.getId());
            }
        });
        return list;
    }
    public List<LocalTime> voltaHorarioDisponivel(HorariosDTO dados){
        List<LocalTime> horarios = new ArrayList<LocalTime>();
        LocalDate hoje = LocalDate.now();
        LocalTime inicio = dados.getProfissional().getInicio();
        if(hoje.equals(dados.getData())){
            LocalTime agora = LocalTime.now();
            if(inicio.isBefore(agora)){
                inicio = agora.plusHours(1).withMinute(0).withSecond(0).withNano(0);
            }
        }
        for(LocalTime i = inicio; !i.isAfter(dados.getProfissional().getFim().plusHours(-1));i = i.plusHours(1)){
            if(!i.equals(dados.getProfissional().getPausa())){
                horarios.add(i);    
            }
        }  
        HorariosDTO oculpados = voltaAgendadosProfissionalData(dados.getProfissional().getId(), dados.getData());
        oculpados.getHorários().forEach(oculpado-> horarios.removeIf(disponivel-> disponivel.equals(oculpado)));
        return horarios;
    }
    
    
    public Boolean diaDisponivel(HorariosDTO dados){
        LocalDate hoje = LocalDate.now();
        LocalTime agora = LocalTime.now();
        LocalTime inicio = dados.getProfissional().getInicio();
        if(hoje.equals(dados.getData())){
            if (!agora.isBefore(dados.getProfissional().getFim())) {
                return false;
            }
            inicio = agora.isAfter(dados.getProfissional().getInicio())? agora.plusHours(1).withMinute(0).withSecond(0): dados.getProfissional().getInicio();
        }
        List<LocalTime> horarios = new ArrayList<LocalTime>();
        for(LocalTime i = inicio; !i.isAfter(dados.getProfissional().getFim().plusHours(-1));i = i.plusHours(1)){
            if(i.equals(dados.getProfissional().getPausa())){
                horarios.add(i);    
            }
        }  
        HorariosDTO oculpados = voltaAgendadosProfissionalData(dados.getProfissional().getId(), dados.getData());
        oculpados.getHorários().forEach(oculpado-> horarios.removeIf(disponivel-> disponivel.equals(oculpado)));
        return !horarios.isEmpty();
    }
    
    
    public List<AgendamentoEntity> localizaServico(String servico){
        List<AgendamentoEntity> lista = repoAgenda.findByServico_NomeContainingIgnoreCase(servico);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de agendamentos não econtrada."
            );
        }else{
            return lista;
        }
    }
    public List<AgendamentoEntity> localizaStatus(AgendamentoEntity.Status status){
        List<AgendamentoEntity> lista = repoAgenda.findByStatus(status);
        if(lista.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lista de agendamentos não econtrada."
            );
        }else{
            return lista;
        }
    }
    
    public void concluido(Integer id){
        AgendamentoEntity agendamento = localizaId(id);
        if(agendamento.getStatus() != AgendamentoEntity.Status.AGENDADO){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Agendamento já cancelado ou concluido"
            );
        }
        agendamento.setStatus(AgendamentoEntity.Status.CONCLUIDO);
        repoAgenda.save(agendamento);
    }
    
    public void cancelado(Integer id){
        AgendamentoEntity agendamento = localizaId(id);
        if(agendamento.getStatus() != AgendamentoEntity.Status.AGENDADO){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Agendamento já cancelado ou concluido"
            );
        }
        agendamento.setStatus(AgendamentoEntity.Status.CANCELADO);
        repoAgenda.save(agendamento);
    }
    
    public void regraDiaHora(AgendamentoEntity agendamento){
        LocalDate hoje = LocalDate.now();
        if(agendamento.getData().isBefore(hoje)){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Não é possivel escolher datas passadas"
            );
        }else if(agendamento.getData().equals(hoje)){
            LocalTime agora = LocalTime.now();
            if(agendamento.getHorario().isBefore(agora)){
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possivel escolher horários passados"
                );
            }
        }
    }
            
    public void regraExpediente(AgendamentoEntity agendamento){
        regraDiaHora(agendamento);
        
        List<AgendamentoEntity> listaCliente = repoAgenda.findByCliente_IdAndData(agendamento.getCliente().getId(), agendamento.getData())
                .stream().filter(agendaStream-> agendaStream.getStatus() == AgendamentoEntity.Status.AGENDADO).toList();
        if(!listaCliente.isEmpty()){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cliente ja possui agendamento no dia escolhido"
            );
        }
        List<AgendamentoEntity> lista = repoAgenda.findByProfissional_IdAndData(agendamento.getProfissional().getId(), agendamento.getData());
        lista = lista.stream().filter(agendaStream->(agendaStream.getHorario().equals(agendamento.getHorario())&&agendaStream.getStatus()==AgendamentoEntity.Status.AGENDADO)).toList();
        if(!lista.isEmpty()){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Profissional ja possui agendamento no horário escolhido"
            );
        }
        ProfissionaisEntity prof = profServ.localizaId(agendamento.getProfissional().getId()); LocalTime horario = agendamento.getHorario();
        if(horario.isBefore(prof.getInicio())||horario.equals(prof.getPausa())||horario.isAfter(prof.getFim().plusHours(-1))){
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Profissional fora de expediente"
            );
        }
    }
    
    public void cadastra(@Valid AgendamentoEntity agendamento){
        regraExpediente(agendamento);
        agendamento.setId(null);
        agendamento.setStatus(AgendamentoEntity.Status.AGENDADO);
        repoAgenda.save(agendamento);
    }
    public void atualiza(AgendamentoEntity agendaAtual, Integer id){
        AgendamentoEntity agenda = localizaId(id);
        agenda.setProfissional(agendaAtual.getProfissional().getId()!=null? profServ.localizaId(agendaAtual.getProfissional().getId()): agenda.getProfissional());
        agenda.setCliente(agendaAtual.getCliente().getId()!=null? clienteServ.encontraId(agendaAtual.getCliente().getId()): agenda.getCliente());
        agenda.setServico(agendaAtual.getServico().getId()!=null? servicoServ.localizaId(agendaAtual.getServico().getId()): agenda.getServico());
        agenda.setData(agendaAtual.getData()!=null? agendaAtual.getData(): agenda.getData());
        agenda.setHorario(agendaAtual.getHorario()!=null? agendaAtual.getHorario(): agenda.getHorario());
        agenda.setStatus(agendaAtual.getStatus()!=null? agendaAtual.getStatus(): agenda.getStatus());
        regraDiaHora(agenda);
        Set<ConstraintViolation<AgendamentoEntity>> erros =
            validator.validate(agenda);
        if (!erros.isEmpty()) {
            throw new ConstraintViolationException(erros);
        }
        repoAgenda.save(agenda);
    }
    public void deleta(Integer id){//página gestão
        AgendamentoEntity agenda = localizaId(id);
        repoAgenda.delete(agenda);
    }
    public void deletaPorProfissional(Integer id){
        repoAgenda.findByProfissional_Id(id).forEach(agendamento->
            deleta(agendamento.getId())
        );
    }
    public void deletaPorCliente(Integer id){
        repoAgenda.findByCliente_Id(id).forEach(agendamento->
            deleta(agendamento.getId())
        );
    }
    public void deletaPorServico(Integer id){
        repoAgenda.findByServico_Id(id).forEach(agendamento->
            deleta(agendamento.getId())
        );
    }
    
    public List<AgendamentoEntity> dadosAgenda(){
        deletaAgendamentosPassados();
        List<AgendamentoEntity> lista = repoAgenda.findAll();
        lista.forEach(agendamento->{
            ProfissionaisEntity profissional = new ProfissionaisEntity();profissional.setId(agendamento.getProfissional().getId());
            profissional.setNome(agendamento.getProfissional().getNome());agendamento.setProfissional(profissional);
            ClientesEntity cliente = new ClientesEntity();cliente.setId(agendamento.getCliente().getId());
            cliente.setNome(agendamento.getCliente().getNome());agendamento.setCliente(cliente);
            if(agendamento.getServico() != null){
                ServicosEntity servico = new ServicosEntity();servico.setId(agendamento.getServico().getId());
                servico.setNome(agendamento.getServico().getNome());agendamento.setServico(servico);
            }
        });
        return lista;
    }
}
