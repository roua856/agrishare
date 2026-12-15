package tn.itbs.donneespartagees.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.itbs.donneespartagees.dtos.JeuDonneesDto;
import tn.itbs.donneespartagees.dtos.ProducteurDto;
import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import tn.itbs.donneespartagees.feign.ProducteurClient;
import tn.itbs.donneespartagees.repositories.JeuDonneesRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JeuDonneesService {
	@Autowired
	private JeuDonneesRepository jeuDonneesRepository;
	@Autowired
	private ProducteurClient producteurClient;
	
	public ResponseEntity<String> ajouter(JeuDonnees jeu) {
		if (jeu.getTitre() == null || jeu.getProducteurId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Titre et producteurId sont requis");
		}
		// Appel OpenFeign (protege par Resilience4j) vers Producteurs
		ProducteurDto producteur = producteurClient.consulter(jeu.getProducteurId());
		if (!"INCONNU".equals(producteur.statut()) && !"ACTIF".equals(producteur.statut())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Producteur non actif");
		}
		if (jeu.getVisibilite() == null) {
			jeu.setVisibilite(Visibilite.PRIVE);
		}
		jeu.setVisibiliteEffective(limiter(jeu.getVisibilite(), producteur.consentement()));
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
	private Visibilite limiter(Visibilite demandee, Visibilite consentement) {
		if (consentement == null) {
			return Visibilite.PRIVE;
		}
		return demandee.compareTo(consentement) <= 0 ? demandee : consentement;
	}
	
	public ResponseEntity<String> appliquerConsentement(Long producteurId, Visibilite niveau) {
		List<JeuDonnees> jeux = jeuDonneesRepository.findByProducteurId(producteurId);
		for (JeuDonnees jeu : jeux) {
			jeu.setVisibiliteEffective(limiter(jeu.getVisibilite(), niveau));
			jeuDonneesRepository.save(jeu);
		}
		return ResponseEntity.ok(jeux.size() + " jeu(x) de données mis à jour avec succès");
	}
	
	// Rattrapage : relit le consentement reel du producteur et recalcule ses jeux
	public ResponseEntity<String> synchroniser(Long producteurId) {
		ProducteurDto producteur = producteurClient.consulter(producteurId);
		if ("INCONNU".equals(producteur.statut())) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Producteurs indisponible, réessayez plus tard");
		}
		return appliquerConsentement(producteurId, producteur.consentement());
	}
}