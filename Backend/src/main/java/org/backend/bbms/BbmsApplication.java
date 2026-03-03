package org.backend.bbms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BbmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(BbmsApplication.class, args);
        System.out.println("Server running on http://localhost:8081");
    }

}
