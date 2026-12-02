package com.hanuman.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.resilience.annotation.EnableResilientMethods;

@SpringBootApplication
@EnableResilientMethods
public class LoanApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoanApiGatewayApplication.class);
    }

}
