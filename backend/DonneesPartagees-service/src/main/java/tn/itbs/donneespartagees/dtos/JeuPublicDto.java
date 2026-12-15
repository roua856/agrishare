package tn.itbs.donneespartagees.dtos;

import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import java.time.LocalDate;

public record JeuPublicDto(
		Long id,
		String titre,
		String description,
		String format,
		Visibilite visibiliteEffective,
		LocalDate datePublication
) {
	public static JeuPublicDto toDto(JeuDonnees jeu) {
		return new JeuPublicDto(
			jeu.getId(),
			jeu.getTitre(),
			jeu.getDescription(),
			jeu.getFormat(),
			jeu.getVisibiliteEffective(),
			jeu.getDatePublication()
		);
	}
}