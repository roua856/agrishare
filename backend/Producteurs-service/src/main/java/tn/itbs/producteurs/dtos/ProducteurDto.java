package tn.itbs.producteurs.dtos;

import tn.itbs.producteurs.entities.NiveauConsentement;
import tn.itbs.producteurs.entities.Producteur;
import tn.itbs.producteurs.entities.RoleProducteur;
import tn.itbs.producteurs.entities.StatutProducteur;
import java.time.LocalDate;

public record ProducteurDto(
		Long id,
		String nom,
		String email,
		String region,
		RoleProducteur role,
		StatutProducteur statut,
		NiveauConsentement consentement,
		LocalDate dateInscription
) {
	public static ProducteurDto toDto(Producteur producteur) {
		return new ProducteurDto(
			producteur.getId(),
			producteur.getNom(),
			producteur.getEmail(),
			producteur.getRegion(),
			producteur.getRole(),
			producteur.getStatut(),
			producteur.getConsentement(),
			producteur.getDateInscription()
		);
	}

	public Producteur toEntity() {
		Producteur producteur = new Producteur();
		producteur.setId(this.id);
		producteur.setNom(this.nom);
		producteur.setEmail(this.email);
		producteur.setRegion(this.region);
		producteur.setRole(this.role);
		producteur.setStatut(this.statut);
		producteur.setConsentement(this.consentement);
		producteur.setDateInscription(this.dateInscription);
		return producteur;
	}
}