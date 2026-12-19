package com.way2news;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point of the Way2News Clone.
 * Extends SpringBootServletInitializer so the same code also runs as a WAR on an external Tomcat.
 */
@SpringBootApplication
@EnableScheduling
public class Way2NewsApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(Way2NewsApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(Way2NewsApplication.class, args);
    }
}
