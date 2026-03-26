package com.example.foodflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class FoodFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodFlowApplication.class, args);
    }

}
