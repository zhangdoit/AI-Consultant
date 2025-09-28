package com.itheima.consultant.gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 异步服务网关，支持请求编排、超时熔断、背压控制。
 */
@RestController
@RequestMapping("/gateway")
public class AsyncGatewayController {
    @Autowired
    private AgentApiService agentApiService;
    @Autowired
    private IntentService intentService;
    @Autowired
    private SessionManager sessionManager;
    @Autowired
    private TokenLimiter tokenLimiter;

    /**
     * 智能体对话接口，具备意图识别、会话管理、Token控制、异步流式输出、熔断与背压保护
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody GatewayRequest request) {
        // 意图识别
        String intent = intentService.identifyIntent(request.getMessage());
        // 会话管理
        String sessionId = sessionManager.getSessionId(request.getUserId());
        // Token控制
        if (!tokenLimiter.allow(sessionId, request.getMessage())) {
            return Flux.just("Token limit exceeded");
        }
        // 异步API调用，流式输出，熔断+超时+背压保护
        return agentApiService.invokeAgentAsync(request, intent, sessionId);
    }
}
