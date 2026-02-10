package com.sparkwrapper;

import com.vaadin.flow.component.page.AppShellConfigurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SparkWrapperApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(SparkWrapperApplication.class, args);
    }
}
