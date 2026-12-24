package tn.itbs.producteurs.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.itbs.producteurs.entities.NiveauConsentement;
import tn.itbs.producteurs.entities.Producteur;
import tn.itbs.producteurs.entities.RoleProducteur;
import tn.itbs.producteurs.entities.StatutProducteur;
import tn.itbs.producteurs.dtos.ProducteurDto;
import tn.itbs.producteurs.events.TypeEvenement;
import tn.itbs.producteurs.repositories.ProducteurRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProducteurService {
	@Autowired
	private ProducteurRepository producteurRepository;
	@Autowired
	private ProducteurEventPublisher eventPublisher;
	
	public ResponseEntity<String> ajouter(Producteur producteur) {
		producteurRepository.findByEmail(producteur.getEmail()).ifPresent(p -> {
			throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Producteur existant");
		});
		producteur.setId(null);
		producteur.setStatut(StatutProducteur.EN_ATTENTE);
		producteur.setConsentement(NiveauConsentement.PRIVE);
		producteur.setDateInscription(LocalDate.now());
		if (producteur.getRole() == null) {
			producteur.setRole(RoleProducteur.PRODUCTEUR);
		}
		producteurRepository.save(producteur);
		return ResponseEntity.ok("Producteur ajouté avec succès");
	}
	
	public ProducteurDto consulter(Long id) {
		Producteur producteur = producteurRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producteur non trouvé"));
		return ProducteurDto.toDto(producteur);
	}
	
	public List<ProducteurDto> lister() {
		return producteurRepository.findAll()
			.stream()
			.map(ProducteurDto::toDto)
			.collect(Collectors.toList());
	}
	
	public List<ProducteurDto> consulterParRegion(String region) {
		return producteurRepository.findByRegionIgnoreCase(region)
			.stream()
			.map(ProducteurDto::toDto)
			.collect(Collectors.toList());
	}
	
	public ResponseEntity<String> update(Long id, Producteur prod) {
		producteurRepository.findById(id).ifPresentOrElse(
			p -> {
				RoleProducteur ancienRole = p.getRole();
				p.setNom(prod.getNom());
				p.setEmail(prod.getEmail());
				p.setRegion(prod.getRegion());
				p.setRole(prod.getRole());
				producteurRepository.save(p);
				if (ancienRole != p.getRole()) {
					eventPublisher.publier(TypeEvenement.ROLE_MODIFIE, p);
				}
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producteur n'existe pas");
			}
		);
		return ResponseEntity.ok("Producteur mis à jour avec succès");
	}
	
	public ResponseEntity<String> supprimer(Long id) {
		producteurRepository.findById(id).ifPresentOrElse(
			p -> producteurRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producteur n'existe pas");
			}
		);
		return ResponseEntity.ok("Producteur supprimé avec succès");
	}
	
	public ResponseEntity<String> changerStatut(Long id, StatutProducteur statut) {
		producteurRepository.findById(id).ifPresentOrElse(
			p -> {
				p.setStatut(statut);
				producteurRepository.save(p);
				eventPublisher.publier(TypeEvenement.STATUT_MODIFIE, p);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producteur n'existe pas");
			}
		);
		return ResponseEntity.ok("Statut mis à jour avec succès");
	}
	
	// Le niveau de consentement controle la visibilite des jeux de donnees.
	public ResponseEntity<String> changerConsentement(Long id, NiveauConsentement niveau) {
		producteurRepository.findById(id).ifPresentOrElse(
			p -> {
				p.setConsentement(niveau);
				producteurRepository.save(p);
				eventPublisher.publier(TypeEvenement.CONSENTEMENT_MODIFIE, p);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producteur n'existe pas");
			}
		);
		return ResponseEntity.ok("Consentement mis à jour avec succès");
	}
}