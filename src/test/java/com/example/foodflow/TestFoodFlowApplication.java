package com.example.foodflow;

import org.springframework.boot.SpringApplication;

public class TestFoodFlowApplication {

    public static void main(String[] args) {
        SpringApplication.from(FoodFlowApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
