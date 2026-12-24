package com.itbs.tn.filters;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class RateLimitFilter implements GlobalFilter, Ordered {

	@Value("${agrishare.ratelimit.max-requests:60}")
	private int maxRequetes;

	@Value("${agrishare.ratelimit.window-seconds:60}")
	private long fenetreSecondes;

	private static class Fenetre {
		long debut;
		int compteur;
	}

	private final Map<String, Fenetre> fenetres = new ConcurrentHashMap<>();

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		String chemin = exchange.getRequest().getPath().value();
		if (!chemin.startsWith("/public/") && !chemin.startsWith("/partner/")) {
			return chain.filter(exchange);
		}

		// Cle du client : cle API si presente, sinon adresse IP
		String cleApi = exchange.getRequest().getHeaders().getFirst("X-API-KEY");
		String client;
		if (cleApi != null && !cleApi.isBlank()) {
			client = "key:" + cleApi;
		} else {
			client = "ip:" + (exchange.getRequest().getRemoteAddress() != null
					? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
					: "inconnu");
		}

		long fenetreMs = fenetreSecondes * 1000;
		long maintenant = System.currentTimeMillis();
		Fenetre f = fenetres.compute(client, (k, v) -> {
			if (v == null || maintenant - v.debut >= fenetreMs) {
				Fenetre nouvelle = new Fenetre();
				nouvelle.debut = maintenant;
				nouvelle.compteur = 1;
				return nouvelle;
			}
			v.compteur++;
			return v;
		});

		int restant = Math.max(maxRequetes - f.compteur, 0);
		exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(maxRequetes));
		exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", String.valueOf(restant));

		if (f.compteur > maxRequetes) {
			long attente = (f.debut + fenetreMs - maintenant) / 1000 + 1;
			exchange.getResponse().getHeaders().add("Retry-After", String.valueOf(attente));
			exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
			exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
			String json = "{\"status\":429,\"message\":\"Trop de requetes, reessayez dans " + attente + " secondes\"}";
			DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
			return exchange.getResponse().writeWith(Mono.just(buffer));
		}
		return chain.filter(exchange);
	}

	@Override
	public int getOrder() {
		return 1;
	}
}