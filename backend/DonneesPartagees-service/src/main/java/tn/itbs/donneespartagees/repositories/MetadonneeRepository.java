package tn.itbs.donneespartagees.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.itbs.donneespartagees.entities.Metadonnee;
import java.util.List;

@Repository
public interface MetadonneeRepository extends JpaRepository<Metadonnee, Long> {
	List<Metadonnee> findByJeuDonneesId(Long jeuDonneesId);
}