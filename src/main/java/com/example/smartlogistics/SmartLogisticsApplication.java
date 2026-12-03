package com.example.smartlogistics;

import com.example.smartlogistics.config.AssignmentProperties;
import com.example.smartlogistics.config.PricingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@ConfigurationPropertiesScan
public class SmartLogisticsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartLogisticsApplication.class, args);
	}

}
