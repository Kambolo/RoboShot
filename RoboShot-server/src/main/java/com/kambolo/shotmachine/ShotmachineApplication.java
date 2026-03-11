package com.kambolo.shotmachine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ShotmachineApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShotmachineApplication.class, args);
    }

}
