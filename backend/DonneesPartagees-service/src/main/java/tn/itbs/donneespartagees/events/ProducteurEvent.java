package tn.itbs.donneespartagees.events;

import lombok.Data;
import tn.itbs.donneespartagees.entities.Visibilite;

@Data
public class ProducteurEvent {
	private String eventId;
	private int version;
	private TypeEvenement type;
	private Long producteurId;
	private String statut;
	private String role;
	private Visibilite consentement;
	private String occurredAt;
}