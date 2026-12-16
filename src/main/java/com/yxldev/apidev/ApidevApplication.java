package com.yxldev.apidev;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.yxldev.apidev.config.properties.ApplicationProperties;

@SpringBootApplication(scanBasePackages = {"com.yxldev.apidev"})
@EnableConfigurationProperties
@ConfigurationPropertiesScan(basePackageClasses = ApplicationProperties.class)
public class ApidevApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApidevApplication.class, args);
	}

}
