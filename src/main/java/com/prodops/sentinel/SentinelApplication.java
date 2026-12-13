package com.prodops.sentinel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.boot.context.properties.EnableConfigurationProperties(RosterProperties.class)
@org.springframework.scheduling.annotation.EnableScheduling
public class SentinelApplication {
    public static void main(String[] args) { SpringApplication.run(SentinelApplication.class, args); }
}
