package com.example.biasTalk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class BiasTalkApplication {

	public static void main(String[] args) {
		SpringApplication.run(BiasTalkApplication.class, args);
	}
}

