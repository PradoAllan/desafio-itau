package com.aprado.transacaoApi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.info.BuildProperties;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class DocsConfig {
    
    private static final Logger log = LoggerFactory.getLogger(DocsConfig.class);

    @Bean 
    public OpenAPI openAPI(BuildProperties buildProperties) {
        log.info("Application version: {}.", buildProperties.getVersion());
        return new OpenAPI().info(
            new Info()
                .title("API de Transações")
                .version(buildProperties.getVersion())
                .description("Armazena transações e, com essas transações, gera estatísticas a partir de uma janela deslizante de tempo.")   
        );
    }
}
