package com.prueba.tecnica.springboot.app.springbootcrud;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.parameters.RequestBody;

@Configuration
@PropertySource("classpath:messages.properties")
public class AppConfig {

    @Bean
    public OpenAPI apiInfo() {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("Spring Boot CRUD API")
                        .version("v1")
                        .description("API para gestión de usuarios, productos y pedidos. Autenticación JWT. Los roles requeridos: ROLE_ADMIN y ROLE_USER deben existir en la base de datos.")
                        .contact(new Contact().name("Brison").email("breisonmendez778@gmail.com"))
                        .license(new License().name("MIT"))
                );

        ObjectSchema loginSchema = new ObjectSchema();
        loginSchema.addProperty("username", new StringSchema());
        loginSchema.addProperty("password", new StringSchema());

        Content loginContent = new Content().addMediaType("application/json", new MediaType().schema(loginSchema));

        Operation loginOperation = new Operation()
                .summary("Login")
                .description("Autenticación con credenciales. Devuelve un token JWT en el header Authorization: Bearer {token}")
                .requestBody(new RequestBody().description("Credenciales de acceso").content(loginContent))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Login exitoso"))
                        .addApiResponse("401", new ApiResponse().description("Credenciales inválidas"))
                );

        Paths paths = new Paths()
                .addPathItem("/login", new PathItem().post(loginOperation));

        openAPI.setPaths(paths);
        return openAPI;
    }
}
