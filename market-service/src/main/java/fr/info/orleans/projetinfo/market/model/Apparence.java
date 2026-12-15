package fr.info.orleans.projetinfo.market.model;



import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "apparences")
public class Apparence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false)
    String nom;

    @Column(nullable = false)
    Double prix;

    String image;

    @Column(length = 500)
    String description;

    public Apparence() {}

    public Apparence(String nom, Double prix, String image, String description)
    {
        this.nom = nom;
        this.prix = prix;
        this.image = image;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Double getPrix() {
        return prix;
    }

    public void setPrix(Double prix) {
        this.prix = prix;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
