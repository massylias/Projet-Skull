package fr.info.orleans.projetinfo.market.repository;


import fr.info.orleans.projetinfo.market.model.Possession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

@Repository
public interface PossessionRepository extends JpaRepository<Possession,Long> {

    List<Possession> findByIdJoueur(Long idJoueur);

    boolean existsByIdJoueurAndIdApparence(Long idJoueur, Long idApparence);

}
