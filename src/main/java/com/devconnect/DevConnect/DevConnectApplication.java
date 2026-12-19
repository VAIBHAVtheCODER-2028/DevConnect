package com.devconnect.DevConnect;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class DevConnectApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(DevConnectApplication.class).run(args);
    }
}
