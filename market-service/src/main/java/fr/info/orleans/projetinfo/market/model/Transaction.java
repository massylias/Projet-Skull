package fr.info.orleans.projetinfo.market.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;


@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    String operation;

    String reponse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    StatutTransaction statut;

    @Column(nullable = false)
    LocalDateTime dateTransaction;

    @Column(nullable = false)
    Long idApparence;

    @Column(nullable = false)
    Long idJoueur;

    public Transaction() {
    }

    public Transaction(String operation, String reponse, StatutTransaction statut,
                       LocalDateTime dateTransaction, Long idApparence, Long idJoueur) {
        this.operation = operation;
        this.reponse = reponse;
        this.statut = statut;
        this.dateTransaction = dateTransaction;
        this.idApparence = idApparence;
        this.idJoueur = idJoueur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public StatutTransaction getStatut() {
        return statut;
    }

    public void setStatut(StatutTransaction statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateTransaction() {
        return dateTransaction;
    }

    public void setDateTransaction(LocalDateTime dateTransaction) {
        this.dateTransaction = dateTransaction;
    }

    public Long getIdApparence() {
        return idApparence;
    }

    public void setIdApparence(Long idApparence) {
        this.idApparence = idApparence;
    }

    public Long getIdJoueur() {
        return idJoueur;
    }

    public void setIdJoueur(Long idJoueur) {
        this.idJoueur = idJoueur;
    }
}
