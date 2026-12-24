package tn.itbs.donneespartagees.dtos;

import tn.itbs.donneespartagees.entities.Visibilite;

public record ProducteurDto(
		Long id,
		String nom,
		String email,
		String region,
		String role,
		String statut,
		Visibilite consentement,
		String dateInscription
) {
}