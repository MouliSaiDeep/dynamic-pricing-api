package com.gpp.dynamicpricingapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DynamicPricingApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(DynamicPricingApiApplication.class, args);
	}

}
