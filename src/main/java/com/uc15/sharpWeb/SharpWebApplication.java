package com.uc15.sharpWeb;

import com.uc15.sharpWeb.Services.ServicesAgendamento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SharpWebApplication {
    @Autowired
    static ServicesAgendamento agendaServ;
	public static void main(String[] args) {
		SpringApplication.run(SharpWebApplication.class, args);
                agendaServ.deletaAgendamentosPassados();
	}

}
