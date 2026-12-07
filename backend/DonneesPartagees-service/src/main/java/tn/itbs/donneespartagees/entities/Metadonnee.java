package tn.itbs.donneespartagees.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Metadonnee {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String cle;
	
	private String valeur;
	
	@ManyToOne
	@JoinColumn(name = "jeu_donnees_id", nullable = false)
	private JeuDonnees jeuDonnees;
}