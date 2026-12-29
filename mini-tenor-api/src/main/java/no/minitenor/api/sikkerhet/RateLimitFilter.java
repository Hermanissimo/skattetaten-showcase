package no.minitenor.api.sikkerhet;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(2)
public class RateLimitFilter extends OncePerRequestFilter {

    private record VinduTeller(long vinduSekund, AtomicInteger antall) {}

    private final int maksPerMinutt;
    private final ConcurrentHashMap<String, VinduTeller> tellere = new ConcurrentHashMap<>();

    public RateLimitFilter(@Value("${minitenor.ratelimit.maks-per-minutt:60}") int maksPerMinutt) {
        this.maksPerMinutt = maksPerMinutt;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator") || path.startsWith("/internt/demo-domener");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String klientIp = request.getRemoteAddr();
        long naaMinutt = System.currentTimeMillis() / 60_000L;

        VinduTeller teller = tellere.compute(klientIp, (k, eksisterende) -> {
            if (eksisterende == null || eksisterende.vinduSekund() != naaMinutt) {
                return new VinduTeller(naaMinutt, new AtomicInteger(1));
            }
            eksisterende.antall().incrementAndGet();
            return eksisterende;
        });

        if (teller.antall().get() > maksPerMinutt) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", "60");
            response.setContentType("application/problem+json");
            response.getWriter().write("{\"title\":\"For mange forespoersler\",\"status\":429}");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
