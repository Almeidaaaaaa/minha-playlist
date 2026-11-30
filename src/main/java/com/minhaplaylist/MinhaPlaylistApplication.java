package com.minhaplaylist;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal: é daqui que a aplicação começa (método main).
 * @SpringBootApplication liga toda a "mágica" do Spring Boot.
 */
@SpringBootApplication
public class MinhaPlaylistApplication {

    public static void main(String[] args) {
        SpringApplication.run(MinhaPlaylistApplication.class, args);
    }
}
