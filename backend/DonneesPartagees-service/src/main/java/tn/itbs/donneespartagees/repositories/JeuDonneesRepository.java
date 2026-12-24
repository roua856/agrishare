package tn.itbs.donneespartagees.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.itbs.donneespartagees.entities.JeuDonnees;
import tn.itbs.donneespartagees.entities.Visibilite;
import java.util.List;

@Repository
public interface JeuDonneesRepository extends JpaRepository<JeuDonnees, Long> {
	List<JeuDonnees> findByProducteurId(Long producteurId);
	List<JeuDonnees> findByVisibiliteEffective(Visibilite visibiliteEffective);
	List<JeuDonnees> findByVisibiliteEffectiveIn(List<Visibilite> niveaux);
}