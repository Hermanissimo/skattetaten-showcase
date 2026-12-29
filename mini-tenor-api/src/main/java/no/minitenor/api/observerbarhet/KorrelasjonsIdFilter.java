package no.minitenor.api.observerbarhet;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class KorrelasjonsIdFilter extends OncePerRequestFilter {

    public static final String HEADER_NAVN = "X-Correlation-ID";
    public static final String MDC_NOEKKEL = "korrelasjonsId";
    private static final Pattern GYLDIG_MØNSTER = Pattern.compile("^[A-Za-z0-9-]{1,64}$");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String innkommende = request.getHeader(HEADER_NAVN);
        String korrelasjonsId = (innkommende != null && GYLDIG_MØNSTER.matcher(innkommende).matches())
                ? innkommende
                : UUID.randomUUID().toString();

        MDC.put(MDC_NOEKKEL, korrelasjonsId);
        response.setHeader(HEADER_NAVN, korrelasjonsId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_NOEKKEL);
        }
    }
}
