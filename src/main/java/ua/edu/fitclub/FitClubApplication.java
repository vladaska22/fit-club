package ua.edu.fitclub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FitClubApplication {
    public static void main(String[] args) {
        SpringApplication.run(FitClubApplication.class, args);
    }
}
