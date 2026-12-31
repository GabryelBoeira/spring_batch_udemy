package com.udemy.primeiroprojetospringbatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

// O Spring Boot 2.2 não lê .env sozinho. Os caminhos cobrem a execução a partir da pasta
// do projeto, de batch_old e da raiz do repositório. Variáveis de ambiente têm prioridade.
@PropertySource(ignoreResourceNotFound = true, value = {
		"file:batch_old/PrimeiroJobSpringBatch/.env",
		"file:PrimeiroJobSpringBatch/.env",
		"file:.env"
})
@SpringBootApplication
public class PrimeiroJobSpringBatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(PrimeiroJobSpringBatchApplication.class, args);
	}

}
