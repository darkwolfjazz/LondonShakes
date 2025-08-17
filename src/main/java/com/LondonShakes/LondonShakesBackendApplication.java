package com.LondonShakes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LondonShakesBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(LondonShakesBackendApplication.class, args);
		System.out.println("Backend started");
	}

}
