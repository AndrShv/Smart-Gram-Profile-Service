package com.example.project;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.project.client")
public class ProfileApplication {
    public static void main(String[] args) {
       SpringApplication.run(ProfileApplication.class, args);
        //docker exec -it profileservice-mysql mysql -u root -p
        //k6 run --out web-dashboard profile-stress-test.js
        //k6 run --out web-dashboard subscription-stress-test.js

    }
}
