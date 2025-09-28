package com.itheima.consultant.gateway;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.concurrent.Semaphore;

@Service
public class AgentApiService {
    // 推荐用 Bean 管理（此处直接 new，实际可配置为 @Bean 注入）
    private final CircuitBreaker circuitBreaker = CircuitBreaker.of("agentApi",
            CircuitBreakerConfig.custom()
                    .failureRateThreshold(50)
                    .waitDurationInOpenState(Duration.ofSeconds(10))
                    .slidingWindowSize(20)
                    .build());

    private final TimeLimiter timeLimiter = TimeLimiter.of(TimeLimiterConfig.custom()
            .timeoutDuration(Duration.ofSeconds(5))
            .build());

    // 背压控制：限制最大并发流数
    private static final int MAX_CONCURRENT = 100;
    private final Semaphore semaphore = new Semaphore(MAX_CONCURRENT);

    public Flux<String> invokeAgentAsync(GatewayRequest request, String intent, String sessionId) {
        return Flux.defer(() -> {
            if (!semaphore.tryAcquire()) {
                return Flux.just("系统繁忙，请稍后再试");
            }
            // 熔断+超时保护
            Flux<String> flux = mockAgentApi(request, intent, sessionId)
                    .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                    .timeout(Duration.ofSeconds(5))
                    .onErrorResume(e -> Flux.just("服务异常: " + e.getMessage()))
                    .doFinally(s -> semaphore.release());
            return flux;
        });
    }

    // 模拟智能体API流式响应（支持长文本分段流式输出）
    private Flux<String> mockAgentApi(GatewayRequest request, String intent, String sessionId) {
        String msg = request.getMessage();
        int chunkSize = 20; // 每段20字
        int total = (msg.length() + chunkSize - 1) / chunkSize;
        return Flux.range(0, total)
                .map(i -> {
                    int start = i * chunkSize;
                    int end = Math.min(start + chunkSize, msg.length());
                    return "[智能体] " + msg.substring(start, end);
                })
                .delayElements(Duration.ofMillis(400));
    }
}
