package com.varun.monolith;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com", exclude = UserDetailsServiceAutoConfiguration.class)
@EntityScan(basePackages = "com")
@EnableJpaRepositories(basePackages = "com")
public class SaloonMonolithApplication {
    public static void main(String[] args) {
        SpringApplication.run(SaloonMonolithApplication.class, args);
    }
}
