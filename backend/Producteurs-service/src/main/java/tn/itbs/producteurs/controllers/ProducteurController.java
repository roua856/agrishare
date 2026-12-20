package tn.itbs.producteurs.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.itbs.producteurs.entities.NiveauConsentement;
import tn.itbs.producteurs.entities.Producteur;
import tn.itbs.producteurs.entities.StatutProducteur;
import tn.itbs.producteurs.dtos.ProducteurDto;
import tn.itbs.producteurs.services.ProducteurService;
import java.util.List;

@RestController
@RequestMapping("/api/producteurs")
public class ProducteurController {
	@Autowired
	private ProducteurService producteurService;
	
	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody Producteur producteur) {
		return producteurService.ajouter(producteur);
	}
	
	@GetMapping
	public List<ProducteurDto> lister() {
		return producteurService.lister();
	}
	
	@GetMapping("/{id}")
	public ProducteurDto consulter(@PathVariable Long id) {
		return producteurService.consulter(id);
	}
	
	@GetMapping("/region/{region}")
	public List<ProducteurDto> consulterParRegion(@PathVariable String region) {
		return producteurService.consulterParRegion(region);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Producteur producteur) {
		return producteurService.update(id, producteur);
	}
	
	@PutMapping("/{id}/statut")
	public ResponseEntity<String> changerStatut(@PathVariable Long id, @RequestParam StatutProducteur statut) {
		return producteurService.changerStatut(id, statut);
	}
	
	@PutMapping("/{id}/consentement")
	public ResponseEntity<String> changerConsentement(@PathVariable Long id, @RequestParam NiveauConsentement niveau) {
		return producteurService.changerConsentement(id, niveau);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return producteurService.supprimer(id);
	}
}