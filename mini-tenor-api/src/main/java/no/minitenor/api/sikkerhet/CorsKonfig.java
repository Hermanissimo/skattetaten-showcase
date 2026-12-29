package no.minitenor.api.sikkerhet;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsKonfig implements WebMvcConfigurer {

    private final List<String> tillatteOpprinnelser;

    public CorsKonfig(
            @Value("${minitenor.cors.tillatte-opprinnelser:http://localhost:5173,http://localhost:3000}")
            List<String> tillatteOpprinnelser) {
        this.tillatteOpprinnelser = tillatteOpprinnelser;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(tillatteOpprinnelser.toArray(String[]::new))
                .allowedMethods("GET", "POST", "OPTIONS")
                .allowedHeaders("Content-Type", "X-Correlation-ID")
                .exposedHeaders("X-Correlation-ID")
                .maxAge(3600);
    }
}
