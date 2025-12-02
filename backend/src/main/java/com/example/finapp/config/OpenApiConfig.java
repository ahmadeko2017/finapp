package com.example.finapp.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
// import io.swagger.v3.oas.models.security.SecurityScheme; // Tidak digunakan lagi setelah anotasi
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Anotasi ini mendaftarkan skema keamanan secara global
@Configuration
@SecurityScheme(
        name = "BearerAuth", // Harus sama dengan nama di SecurityRequirement
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Masukkan token JWT di sini (tanpa prefix Bearer)"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "BearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("FinApp Backend API")
                        .version("0.5.0")
                        .description("API untuk Aplikasi Manajemen Keuangan Pribadi. Menggunakan Spring Boot 3 dan JWT."))

                // Konfigurasi Keamanan JWT (Bearer Token): Mengacu pada anotasi di atas
                // Baris ini membuat tombol Authorize muncul secara global
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName));

        // Komponen SecurityScheme dihapus dari sini karena sudah didefinisikan via @SecurityScheme
        // .components(...)
    }
}