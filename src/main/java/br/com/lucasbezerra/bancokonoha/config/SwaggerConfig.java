package br.com.lucasbezerra.bancokonoha.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentação interativa em /api/docs. */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI documentacao() {
        return new OpenAPI().info(new Info().title("Banco Konoha").version("1.0").description("Contas, depósitos, saques, transferências e extrato de um banco fictício."));
    }
}
