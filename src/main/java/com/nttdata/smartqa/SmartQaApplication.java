package com.nttdata.smartqa;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "SmartQA-AI — Financial Services API",
        version = "1.0.0",
        description = "Enterprise-grade REST API for financial transaction management. " +
                      "Built with AI-powered test automation for NTT DATA.",
        contact = @Contact(name = "NTT DATA Demo", email = "smartqa@nttdata.com")
    )
)
public class SmartQaApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartQaApplication.class, args);
    }
}
