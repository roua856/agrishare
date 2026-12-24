package tn.itbs.donneespartagees.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.itbs.donneespartagees.dtos.JeuPublicDto;
import tn.itbs.donneespartagees.dtos.MetadonneeDto;
import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import tn.itbs.donneespartagees.repositories.JeuDonneesRepository;
import tn.itbs.donneespartagees.repositories.MetadonneeRepository;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PublicService {

	public static final List<Visibilite> NIVEAUX_PUBLIC = List.of(Visibilite.PUBLIC);
	public static final List<Visibilite> NIVEAUX_PARTENAIRE = List.of(Visibilite.PUBLIC, Visibilite.PARTENAIRES);

	@Autowired
	private JeuDonneesRepository jeuDonneesRepository;
	@Autowired
	private MetadonneeRepository metadonneeRepository;

	public List<JeuPublicDto> lister(List<Visibilite> niveaux, String format, int page, int size) {
		int taille = Math.min(Math.max(size, 1), 100);
		int debut = Math.max(page, 0) * taille;
		return jeuDonneesRepository.findByVisibiliteEffectiveIn(niveaux)
			.stream()
			.filter(j -> format == null || format.equalsIgnoreCase(j.getFormat()))
			.skip(debut)
			.limit(taille)
			.map(JeuPublicDto::toDto)
			.collect(Collectors.toList());
	}

	public JeuPublicDto consulter(List<Visibilite> niveaux, Long id) {
		JeuDonnees jeu = jeuDonneesRepository.findById(id)
			.filter(j -> niveaux.contains(j.getVisibiliteEffective()))
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Jeu de données non trouvé"));
		return JeuPublicDto.toDto(jeu);
	}

	public List<MetadonneeDto> metadonnees(List<Visibilite> niveaux, Long id) {
		consulter(niveaux, id); // 404 si le jeu n'est pas visible pour ce niveau
		return metadonneeRepository.findByJeuDonneesId(id)
			.stream()
			.map(MetadonneeDto::toDto)
			.collect(Collectors.toList());
	}
}