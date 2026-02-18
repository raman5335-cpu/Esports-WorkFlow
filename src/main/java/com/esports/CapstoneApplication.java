    package com.esports;

    import org.springframework.boot.SpringApplication;
    import org.springframework.boot.autoconfigure.SpringBootApplication;
    import org.springframework.context.annotation.ComponentScan;

    @SpringBootApplication
    @ComponentScan(basePackages = {"com.esports"})
    public class CapstoneApplication {
        public static void main(String[] args) {
            SpringApplication.run(CapstoneApplication.class, args);
        }
    }
