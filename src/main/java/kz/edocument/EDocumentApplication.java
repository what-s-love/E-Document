package kz.edocument;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EDocumentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EDocumentApplication.class, args);
    }

}
