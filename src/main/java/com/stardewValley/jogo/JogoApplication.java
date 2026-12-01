package com.stardewValley.jogo;

import com.stardewValley.jogo.controller.JogoController;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class JogoApplication {

	public static void main(String[] args) {
		SpringApplication.run(JogoApplication.class, args);
	}
	@Bean
	CommandLineRunner iniciarConsole(JogoController jogo) {
		return args -> {
			jogo.iniciar();
		};
	}

}
