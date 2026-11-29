package com.upc.trashtracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.scheduling.annotation.EnableScheduling
public class TrashTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrashTrackerApplication.class, args);
    }

}
