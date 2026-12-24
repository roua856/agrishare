package tn.itbs.producteurs.events;

import lombok.Data;
import tn.itbs.producteurs.entities.NiveauConsentement;

@Data
public class ProducteurEvent {
	private String eventId;
	private int version;
	private TypeEvenement type;
	private Long producteurId;
	private String statut;
	private String role;
	private NiveauConsentement consentement;
	private String occurredAt;
}