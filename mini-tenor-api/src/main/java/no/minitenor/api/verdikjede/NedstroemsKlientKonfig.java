package no.minitenor.api.verdikjede;

import no.minitenor.api.observerbarhet.KorrelasjonsIdFilter;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class NedstroemsKlientKonfig {

    @Bean
    public RestClient nedstroemsRestClient(RestClient.Builder builder) {
        return builder
                .requestInterceptor((request, body, execution) -> {
                    String korrelasjonsId = MDC.get(KorrelasjonsIdFilter.MDC_NOEKKEL);
                    if (korrelasjonsId != null && !korrelasjonsId.isBlank()) {
                        request.getHeaders().set(KorrelasjonsIdFilter.HEADER_NAVN, korrelasjonsId);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
