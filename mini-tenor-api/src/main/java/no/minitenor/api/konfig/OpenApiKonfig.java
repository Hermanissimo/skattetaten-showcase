package no.minitenor.api.konfig;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiKonfig {

    @Bean
    public OpenAPI miniTenorOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mini-Tenor API")
                        .version("1.0.0")
                        .description("Uavhengig portefoeljeprosjekt for syntetiske testdata, "
                                + "Tenor-soek, anonymisering og verdikjedetesting."));
    }
}
