package tn.itbs.donneespartagees.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.itbs.donneespartagees.dtos.MetadonneeDto;
import tn.itbs.donneespartagees.entities.Metadonnee;
import tn.itbs.donneespartagees.services.MetadonneeService;
import java.util.List;

@RestController
@RequestMapping("/api/metadonnees")
public class MetadonneeController {
	@Autowired
	private MetadonneeService metadonneeService;
	
	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody Metadonnee metadonnee) {
		return metadonneeService.ajouter(metadonnee);
	}
	
	@GetMapping("/{id}")
	public MetadonneeDto consulter(@PathVariable Long id) {
		return metadonneeService.consulter(id);
	}
	
	@GetMapping("/jeu/{jeuDonneesId}")
	public List<MetadonneeDto> consulterParJeu(@PathVariable Long jeuDonneesId) {
		return metadonneeService.consulterParJeu(jeuDonneesId);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Metadonnee metadonnee) {
		return metadonneeService.update(id, metadonnee);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return metadonneeService.supprimer(id);
	}
}