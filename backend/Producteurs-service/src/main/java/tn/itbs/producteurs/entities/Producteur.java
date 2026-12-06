package tn.itbs.producteurs.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
public class Producteur {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String nom;
	
	@Column(unique = true, nullable = false)
	private String email;
	
	private String region;
	
	@Enumerated(EnumType.STRING)
	private RoleProducteur role;
	
	@Enumerated(EnumType.STRING)
	private StatutProducteur statut;
	
	@Enumerated(EnumType.STRING)
	private NiveauConsentement consentement;
	
	@Column(name = "date_inscription")
	private LocalDate dateInscription;
	
	@OneToMany(mappedBy = "producteur", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Exploitation> exploitations;
}