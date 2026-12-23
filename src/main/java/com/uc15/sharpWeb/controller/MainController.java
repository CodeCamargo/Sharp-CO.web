
package com.uc15.sharpWeb.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {
    
    @GetMapping("/home")
    public String index(){
        return "forward:/index.html";
    }
    @GetMapping("/cadastro")
    public String cadastro(){
        return "forward:/cadastro.html";
    }
    @GetMapping("/telaLogin")
    public String login(){
        return "forward:/login.html";
    }
    @GetMapping("/gestao")
    public String administrador(){
        return "forward:/gestao.html";
    }
    @GetMapping("/agenda")
    public String cliente(){
        return "forward:/agenda.html";
    }
    @GetMapping("/agendamentos")
    public String agendamento(){
        return "forward:/profissionais.html";
    }
}
