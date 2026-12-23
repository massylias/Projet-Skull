package fr.info.orleans.projetinfo.market.repository;

import fr.info.orleans.projetinfo.market.model.StatutTransaction;
import fr.info.orleans.projetinfo.market.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByIdJoueur(Long idJoueur);

    Optional<Transaction> findByIdJoueurAndIdApparenceAndStatut(Long idJoueur, Long idApparence, StatutTransaction statut);

    void deleteByIdApparence(Long idApparence);
}