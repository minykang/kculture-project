package com.kculture.kculture;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // 1. 임포트 추가

@EnableScheduling // 2. 이 어노테이션을 반드시 추가!
@SpringBootApplication
public class KcultureApplication {

	public static void main(String[] args) {
		SpringApplication.run(KcultureApplication.class, args);
	}

}