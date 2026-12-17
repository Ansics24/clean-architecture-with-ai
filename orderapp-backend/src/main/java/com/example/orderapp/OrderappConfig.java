package com.example.orderapp;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderappConfig {

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

}
