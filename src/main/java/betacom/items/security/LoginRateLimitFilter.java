package betacom.items.security;

import betacom.items.service.RateLimiterService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@WebFilter(urlPatterns = "/login")
public class LoginRateLimitFilter implements Filter {
    private final RateLimiterService rateLimiterService;

    @Value("${spring.login.rate.durationSeconds}")
    private int durationSeconds;


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        Bucket bucket = rateLimiterService.resolveBucket(httpRequest);

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {

            httpResponse.setStatus(429);
            httpResponse.setHeader("Retry-After", String.valueOf(durationSeconds));
            httpResponse.getWriter().write("Too many requests");
        }
    }
}
