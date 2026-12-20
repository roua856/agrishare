package tn.itbs.producteurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.itbs.producteurs.entities.Producteur;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProducteurRepository extends JpaRepository<Producteur, Long> {
	Optional<Producteur> findByEmail(String email);
	List<Producteur> findByRegionIgnoreCase(String region);
}