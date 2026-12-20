package tn.itbs.donneespartagees.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.itbs.donneespartagees.dtos.JeuDonneesDto;
import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import tn.itbs.donneespartagees.repositories.JeuDonneesRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JeuDonneesService {
	@Autowired
	private JeuDonneesRepository jeuDonneesRepository;
	
	public ResponseEntity<String> ajouter(JeuDonnees jeu) {
		if (jeu.getTitre() == null || jeu.getProducteurId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre et producteurId sont requis");
		}
		if (jeu.getVisibilite() == null) {
			jeu.setVisibilite(Visibilite.PRIVE);
		}
		// La visibilite effective sera limitee par le consentement du producteur (etape Feign)
		jeu.setVisibiliteEffective(jeu.getVisibilite());
		jeu.setDatePublication(LocalDate.now());
		jeu.setId(null);
		jeuDonneesRepository.save(jeu);
		return ResponseEntity.ok("Jeu de données ajouté avec succès");
	}
	
	public JeuDonneesDto consulter(Long id) {
		JeuDonnees jeu = jeuDonneesRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeu de données non trouvé"));
		return JeuDonneesDto.toDto(jeu);
	}
	
	public List<JeuDonneesDto> lister() {
		return jeuDonneesRepository.findAll()
			.stream()
			.map(JeuDonneesDto::toDto)
			.collect(Collectors.toList());
	}
	
	public List<JeuDonneesDto> listerParProducteur(Long producteurId) {
		return jeuDonneesRepository.findByProducteurId(producteurId)
			.stream()
			.map(JeuDonneesDto::toDto)
			.collect(Collectors.toList());
	}
	
	public List<JeuDonneesDto> listerParVisibilite(Visibilite visibilite) {
		return jeuDonneesRepository.findByVisibiliteEffective(visibilite)
			.stream()
			.map(JeuDonneesDto::toDto)
			.collect(Collectors.toList());
	}
	
	public ResponseEntity<String> update(Long id, JeuDonnees nouveau) {
		jeuDonneesRepository.findById(id).ifPresentOrElse(
			j -> {
				j.setTitre(nouveau.getTitre());
				j.setDescription(nouveau.getDescription());
				j.setFormat(nouveau.getFormat());
				if (nouveau.getVisibilite() != null) {
					j.setVisibilite(nouveau.getVisibilite());
					j.setVisibiliteEffective(nouveau.getVisibilite());
				}
				jeuDonneesRepository.save(j);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeu de données n'existe pas");
			}
		);
		return ResponseEntity.ok("Jeu de données mis à jour avec succès");
	}
	
	public ResponseEntity<String> supprimer(Long id) {
		jeuDonneesRepository.findById(id).ifPresentOrElse(
			j -> jeuDonneesRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeu de données n'existe pas");
			}
		);
		return ResponseEntity.ok("Jeu de données supprimé avec succès");
	}
	
	// Regle principale : visibilite effective = le plus restrictif entre
	// le niveau demande par le producteur et son niveau de consentement.
	public ResponseEntity<String> appliquerConsentement(Long producteurId, Visibilite niveau) {
		List<JeuDonnees> jeux = jeuDonneesRepository.findByProducteurId(producteurId);
		for (JeuDonnees jeu : jeux) {
			Visibilite effective = jeu.getVisibilite().compareTo(niveau) <= 0 ? jeu.getVisibilite() : niveau;
			jeu.setVisibiliteEffective(effective);
			jeuDonneesRepository.save(jeu);
		}
		return ResponseEntity.ok(jeux.size() + " jeu(x) de données mis à jour avec succès");
	}
}