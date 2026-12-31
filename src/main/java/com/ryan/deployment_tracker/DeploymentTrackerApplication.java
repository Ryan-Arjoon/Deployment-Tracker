package com.ryan.deployment_tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class DeploymentTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(DeploymentTrackerApplication.class, args);
	}

}
