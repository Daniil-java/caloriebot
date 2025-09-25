package com.kuklin.caloriebot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CaloriebotApplication {

	public static void main(String[] args) {
		SpringApplication.run(CaloriebotApplication.class, args);
	}

}
