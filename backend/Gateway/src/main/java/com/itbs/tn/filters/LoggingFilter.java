package com.itbs.tn.filters;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

	private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		long debut = System.currentTimeMillis();
		String requestId = UUID.randomUUID().toString();

		ServerHttpRequest request = exchange.getRequest().mutate()
				.header("X-Request-Id", requestId)
				.build();

		return chain.filter(exchange.mutate().request(request).build())
				.then(Mono.fromRunnable(() -> log.info("[{}] {} {} -> {} ({} ms)",
						requestId,
						request.getMethod(),
						request.getURI().getPath(),
						exchange.getResponse().getStatusCode(),
						System.currentTimeMillis() - debut)));
	}

	@Override
	public int getOrder() {
		return -1;
	}
}