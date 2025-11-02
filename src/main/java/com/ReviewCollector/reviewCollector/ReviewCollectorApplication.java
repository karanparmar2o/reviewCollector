package com.ReviewCollector.reviewCollector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ReviewCollectorApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReviewCollectorApplication.class, args);
	}

}
