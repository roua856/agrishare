package com.itbs.tn.filters;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class PublicApiFilter implements GlobalFilter, Ordered {

	@Value("${agrishare.api-keys:}")
	private String cles;

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String chemin = exchange.getRequest().getPath().value();
		boolean publique = chemin.startsWith("/public/");
		boolean partenaire = chemin.startsWith("/partner/");
		if (!publique && !partenaire) {
			return chain.filter(exchange);
		}

		HttpMethod methode = exchange.getRequest().getMethod();
		if (HttpMethod.OPTIONS.equals(methode)) {
			return chain.filter(exchange);
		}
		// API en lecture seule : seulement GET et HEAD
		if (!HttpMethod.GET.equals(methode) && !HttpMethod.HEAD.equals(methode)) {
			exchange.getResponse().getHeaders().add("Allow", "GET, HEAD, OPTIONS");
			return reponse(exchange, HttpStatus.METHOD_NOT_ALLOWED, "API en lecture seule");
		}
		// Les routes partenaires demandent une cle API
		if (partenaire && !cleValide(exchange)) {
			return reponse(exchange, HttpStatus.UNAUTHORIZED, "Cle API manquante ou invalide");
		}
		return chain.filter(exchange);
	}

	private boolean cleValide(ServerWebExchange exchange) {
		String cle = exchange.getRequest().getHeaders().getFirst("X-API-KEY");
		if (cle == null || cle.isBlank()) {
			return false;
		}
		return Arrays.stream(cles.split(","))
				.map(String::trim)
				.anyMatch(c -> !c.isEmpty() && c.equals(cle));
	}

	private Mono<Void> reponse(ServerWebExchange exchange, HttpStatus statut, String message) {
		exchange.getResponse().setStatusCode(statut);
		exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
		String json = "{\"status\":" + statut.value() + ",\"message\":\"" + message + "\"}";
		DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
		return exchange.getResponse().writeWith(Mono.just(buffer));
	}

	@Override
	public int getOrder() {
		return 0;
	}
}