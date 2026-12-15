package fr.info.orleans.projetinfo.market.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "possessions")
public class Possession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    LocalDateTime dateAchat;

    @Column(nullable = false)
    Long idApparence;

    @Column(nullable = false)
    Long idJoueur;


    public Possession() {
    }

    public Possession(LocalDateTime dateAchat, Long idApparence, Long idJoueur) {
        this.dateAchat = dateAchat;
        this.idApparence = idApparence;
        this.idJoueur = idJoueur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDateAchat() {
        return dateAchat;
    }

    public void setDateAchat(LocalDateTime dateAchat) {
        this.dateAchat = dateAchat;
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
