package tn.itbs.donneespartagees.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.itbs.donneespartagees.dtos.MetadonneeDto;
import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Metadonnee;
import tn.itbs.donneespartagees.repositories.JeuDonneesRepository;
import tn.itbs.donneespartagees.repositories.MetadonneeRepository;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MetadonneeService {
	@Autowired
	private MetadonneeRepository metadonneeRepository;
	@Autowired
	private JeuDonneesRepository jeuDonneesRepository;
	
	public ResponseEntity<String> ajouter(Metadonnee metadonnee) {
		if (metadonnee.getJeuDonnees() == null || metadonnee.getJeuDonnees().getId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jeu de données ID est requis");
		}
		JeuDonnees jeu = jeuDonneesRepository.findById(metadonnee.getJeuDonnees().getId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeu de données non trouvé"));
		metadonnee.setId(null);
		metadonnee.setJeuDonnees(jeu);
		metadonneeRepository.save(metadonnee);
		return ResponseEntity.ok("Métadonnée ajoutée avec succès");
	}
	
	public MetadonneeDto consulter(Long id) {
		Metadonnee metadonnee = metadonneeRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Métadonnée non trouvée"));
		return MetadonneeDto.toDto(metadonnee);
	}
	
	public List<MetadonneeDto> consulterParJeu(Long jeuDonneesId) {
		jeuDonneesRepository.findById(jeuDonneesId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeu de données non trouvé")
		);
		return metadonneeRepository.findByJeuDonneesId(jeuDonneesId)
			.stream()
			.map(MetadonneeDto::toDto)
			.collect(Collectors.toList());
	}
	
	public ResponseEntity<String> update(Long id, Metadonnee meta) {
		metadonneeRepository.findById(id).ifPresentOrElse(
			m -> {
				m.setCle(meta.getCle());
				m.setValeur(meta.getValeur());
				metadonneeRepository.save(m);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Métadonnée n'existe pas");
			}
		);
		return ResponseEntity.ok("Métadonnée mise à jour avec succès");
	}
	
	public ResponseEntity<String> supprimer(Long id) {
		metadonneeRepository.findById(id).ifPresentOrElse(
			m -> metadonneeRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Métadonnée n'existe pas");
			}
		);
		return ResponseEntity.ok("Métadonnée supprimée avec succès");
	}
}