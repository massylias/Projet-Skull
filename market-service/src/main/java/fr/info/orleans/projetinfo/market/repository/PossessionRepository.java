package fr.info.orleans.projetinfo.market.repository;


import fr.info.orleans.projetinfo.market.model.Possession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PossessionRepository extends JpaRepository<Possession,Long> {

    List<Possession> findByIdJoueur(Long idJoueur);

    boolean existsByIdJoueurAndIdApparence(Long idJoueur, Long idApparence);

    void deleteByIdApparence(Long idApparence);

    void deleteByIdJoueurAndIdApparence(Long idJoueur, Long idApparence);

}
