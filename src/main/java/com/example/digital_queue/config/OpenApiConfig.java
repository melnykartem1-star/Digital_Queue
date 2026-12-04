package com.example.digital_queue.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Digital Queue REST API",
                version = "1.0.0",
                description = "RESTful вебсервіс для управління електронними чергами, профілями користувачів та талонами",
                contact = @Contact(
                        name = "Мельник Артем, група ІО-46"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8081", description = "Локальний сервер")
        }
)
public class OpenApiConfig {
}
