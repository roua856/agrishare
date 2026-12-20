package tn.itbs.donneespartagees.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
public class JeuDonnees {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String titre;
	
	private String description;
	
	private String format;
	
	@Column(name = "producteur_id", nullable = false)
	private Long producteurId;
	
	@Enumerated(EnumType.STRING)
	private Visibilite visibilite;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "visibilite_effective")
	private Visibilite visibiliteEffective;
	
	@Column(name = "date_publication")
	private LocalDate datePublication;
	
	@OneToMany(mappedBy = "jeuDonnees", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Metadonnee> metadonnees;
}