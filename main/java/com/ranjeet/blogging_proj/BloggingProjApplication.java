package com.ranjeet.blogging_proj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BloggingProjApplication {

	public static void main(String[] args) {
		SpringApplication.run(BloggingProjApplication.class, args);
	}

}
