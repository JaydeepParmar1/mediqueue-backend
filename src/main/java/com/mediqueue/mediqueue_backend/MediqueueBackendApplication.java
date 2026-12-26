package com.mediqueue.mediqueue_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MediqueueBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(MediqueueBackendApplication.class, args);
	}

}
