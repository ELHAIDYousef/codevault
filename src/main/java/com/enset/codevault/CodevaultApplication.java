package com.enset.codevault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author ELHAID Yousef
 **/
@SpringBootApplication
@EnableAsync
@EnableSpringDataWebSupport(
		pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO
)
public class CodevaultApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodevaultApplication.class, args);
	}
}