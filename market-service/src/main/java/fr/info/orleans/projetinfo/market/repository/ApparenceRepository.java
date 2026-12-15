package fr.info.orleans.projetinfo.market.repository;

import fr.info.orleans.projetinfo.market.model.Apparence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApparenceRepository extends JpaRepository<Apparence, Long> {

    Optional<Apparence> findByNom(String nom);

    boolean existsByNom(String nom);
}