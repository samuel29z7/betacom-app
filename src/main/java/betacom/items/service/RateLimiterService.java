package betacom.items.service;

import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RateLimiterService {
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    @Value("${spring.login.rate.limit}")
    private int limit;
    @Value("${spring.login.rate.durationSeconds}")
    private int durationSeconds;

    public Bucket resolveBucket(HttpServletRequest request) {
        String ip = getClientIP(request);
        return buckets.computeIfAbsent(ip, k -> createNewBucket());
    }

    private Bucket createNewBucket() {
        return Bucket.builder()
            .addLimit(limit -> limit
                .capacity(this.limit)
                .refillGreedy(this.limit, Duration.ofSeconds(durationSeconds))
            )
            .build();
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
