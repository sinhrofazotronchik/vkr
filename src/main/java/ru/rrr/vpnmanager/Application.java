package ru.rrr.vpnmanager;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

;

@SpringBootApplication
@EnableScheduling

public class Application {
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }



    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
