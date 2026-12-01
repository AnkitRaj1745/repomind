//package com.example.repomind;
//
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//
//import java.util.TimeZone;
//
//@SpringBootApplication
//public class RepomindApplication {
//
//	public static void main(String[] args) {
//		SpringApplication.run(RepomindApplication.class, args);
//	}
//		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
//        SpringApplication.run(RepomindApplication.class, args);
//}

package com.example.repomind;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.TimeZone;

@SpringBootApplication(scanBasePackages = {
		"com.example.repomind",
		"Controller",
		"Service"
})
@EntityScan("Entity")
@EnableJpaRepositories("Repository")
public class RepomindApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(RepomindApplication.class, args);
	}
}
