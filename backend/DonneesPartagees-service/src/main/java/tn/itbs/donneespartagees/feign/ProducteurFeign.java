package tn.itbs.donneespartagees.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.itbs.donneespartagees.dtos.ProducteurDto;

@FeignClient(name = "producteurs-service")
public interface ProducteurFeign {

	@GetMapping("/api/producteurs/{id}")
	ProducteurDto consulter(@PathVariable("id") Long id);
}