package com.kdongd.witudy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class WitudyApplication {

	public static void main(String[] args) {
		SpringApplication.run(WitudyApplication.class, args);
	}

}
