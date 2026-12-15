package tn.itbs.donneespartagees.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.itbs.donneespartagees.dtos.JeuDonneesDto;
import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import tn.itbs.donneespartagees.services.JeuDonneesService;
import java.util.List;

@RestController
@RequestMapping("/api/jeux")
public class JeuDonneesController {
	@Autowired
	private JeuDonneesService jeuDonneesService;
	
	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody JeuDonnees jeu) {
		return jeuDonneesService.ajouter(jeu);
	}
	
	@GetMapping
	public List<JeuDonneesDto> lister() {
		return jeuDonneesService.lister();
	}
	
	@GetMapping("/{id}")
	public JeuDonneesDto consulter(@PathVariable Long id) {
		return jeuDonneesService.consulter(id);
	}
	
	@GetMapping("/producteur/{producteurId}")
	public List<JeuDonneesDto> listerParProducteur(@PathVariable Long producteurId) {
		return jeuDonneesService.listerParProducteur(producteurId);
	}
	
	@GetMapping("/visibilite/{visibilite}")
	public List<JeuDonneesDto> listerParVisibilite(@PathVariable Visibilite visibilite) {
		return jeuDonneesService.listerParVisibilite(visibilite);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable Long id, @RequestBody JeuDonnees jeu) {
		return jeuDonneesService.update(id, jeu);
	}
	
	@PutMapping("/producteur/{producteurId}/consentement")
	public ResponseEntity<String> appliquerConsentement(@PathVariable Long producteurId, @RequestParam Visibilite niveau) {
		return jeuDonneesService.appliquerConsentement(producteurId, niveau);
	}
	@PutMapping("/producteur/{producteurId}/synchroniser")
	public ResponseEntity<String> synchroniser(@PathVariable Long producteurId) {
		return jeuDonneesService.synchroniser(producteurId);
	}
	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return jeuDonneesService.supprimer(id);
	}
}