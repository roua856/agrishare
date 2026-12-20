package tn.itbs.donneespartagees.dtos;

import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import java.time.LocalDate;

public record JeuDonneesDto(
		Long id,
		String titre,
		String description,
		String format,
		Long producteurId,
		Visibilite visibilite,
		Visibilite visibiliteEffective,
		LocalDate datePublication
) {
	public static JeuDonneesDto toDto(JeuDonnees jeu) {
		return new JeuDonneesDto(
			jeu.getId(),
			jeu.getTitre(),
			jeu.getDescription(),
			jeu.getFormat(),
			jeu.getProducteurId(),
			jeu.getVisibilite(),
			jeu.getVisibiliteEffective(),
			jeu.getDatePublication()
		);
	}

	public JeuDonnees toEntity() {
		JeuDonnees jeu = new JeuDonnees();
		jeu.setId(this.id);
		jeu.setTitre(this.titre);
		jeu.setDescription(this.description);
		jeu.setFormat(this.format);
		jeu.setProducteurId(this.producteurId);
		jeu.setVisibilite(this.visibilite);
		jeu.setVisibiliteEffective(this.visibiliteEffective);
		jeu.setDatePublication(this.datePublication);
		return jeu;
	}
}