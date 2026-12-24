package tn.itbs.donneespartagees.feign;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import tn.itbs.donneespartagees.dtos.ProducteurDto;
import tn.itbs.donneespartagees.entities.Visibilite;

@Component
public class ProducteurClient {

	private static final Logger log = LoggerFactory.getLogger(ProducteurClient.class);

	@Autowired
	private ProducteurFeign producteurFeign;

	// Timeout : 3 secondes maximum par appel
	private final TimeLimiter timeLimiter = TimeLimiter.of("producteurs",
			TimeLimiterConfig.custom()
				.timeoutDuration(Duration.ofSeconds(3))
				.cancelRunningFuture(true)
				.build());

	// Ordre : Retry (exterieur) puis CircuitBreaker puis TimeLimiter puis appel Feign
	@Retry(name = "producteurs", fallbackMethod = "consulterParDefaut")
	@CircuitBreaker(name = "producteurs")
	public ProducteurDto consulter(Long id) {
		try {
			return timeLimiter.executeFutureSupplier(
				() -> CompletableFuture.supplyAsync(() -> producteurFeign.consulter(id)));
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new IllegalStateException("Producteurs service indisponible", e);
		}
	}

	// Fallback 1 : producteur inexistant (404), pas de reessai
	public ProducteurDto consulterParDefaut(Long id, FeignException.NotFound e) {
		throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producteur non trouvé");
	}

	// Fallback 2 : service indisponible, on applique la politique la plus restrictive
	public ProducteurDto consulterParDefaut(Long id, Throwable e) {
		log.warn("Producteurs indisponible ({}), politique restrictive appliquée", e.toString());
		return new ProducteurDto(id, null, null, null, null, "INCONNU", Visibilite.PRIVE, null);
	}
}