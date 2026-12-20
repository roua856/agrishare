package tn.itbs.donneespartagees.dtos;

import tn.itbs.donneespartagees.entities.Metadonnee;

public record MetadonneeDto(
		Long id,
		String cle,
		String valeur,
		Long jeuDonneesId
) {
	public static MetadonneeDto toDto(Metadonnee metadonnee) {
		return new MetadonneeDto(
			metadonnee.getId(),
			metadonnee.getCle(),
			metadonnee.getValeur(),
			metadonnee.getJeuDonnees() != null ? metadonnee.getJeuDonnees().getId() : null
		);
	}

	public Metadonnee toEntity() {
		Metadonnee metadonnee = new Metadonnee();
		metadonnee.setId(this.id);
		metadonnee.setCle(this.cle);
		metadonnee.setValeur(this.valeur);
		return metadonnee;
	}
}