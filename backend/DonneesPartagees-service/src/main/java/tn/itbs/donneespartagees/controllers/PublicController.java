package tn.itbs.donneespartagees.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.itbs.donneespartagees.dtos.JeuPublicDto;
import tn.itbs.donneespartagees.dtos.MetadonneeDto;
import tn.itbs.donneespartagees.services.PublicService;
import java.util.List;

@RestController
public class PublicController {
	@Autowired
	private PublicService publicService;
	
	// API publique : jeux dont la visibilite effective est PUBLIC
	@GetMapping("/public/datasets")
	public List<JeuPublicDto> listerPublic(@RequestParam(required = false) String format,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return publicService.lister(PublicService.NIVEAUX_PUBLIC, format, page, size);
	}
	
	@GetMapping("/public/datasets/{id}")
	public JeuPublicDto consulterPublic(@PathVariable Long id) {
		return publicService.consulter(PublicService.NIVEAUX_PUBLIC, id);
	}
	
	@GetMapping("/public/datasets/{id}/metadata")
	public List<MetadonneeDto> metadonneesPublic(@PathVariable Long id) {
		return publicService.metadonnees(PublicService.NIVEAUX_PUBLIC, id);
	}
	
	// API partenaires : PUBLIC et PARTENAIRES (la cle API est verifiee par la Gateway)
	@GetMapping("/partner/datasets")
	public List<JeuPublicDto> listerPartenaire(@RequestParam(required = false) String format,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return publicService.lister(PublicService.NIVEAUX_PARTENAIRE, format, page, size);
	}
	
	@GetMapping("/partner/datasets/{id}")
	public JeuPublicDto consulterPartenaire(@PathVariable Long id) {
		return publicService.consulter(PublicService.NIVEAUX_PARTENAIRE, id);
	}
	
	@GetMapping("/partner/datasets/{id}/metadata")
	public List<MetadonneeDto> metadonneesPartenaire(@PathVariable Long id) {
		return publicService.metadonnees(PublicService.NIVEAUX_PARTENAIRE, id);
	}
}