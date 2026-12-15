package fr.info.orleans.projetinfo.market.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ApparenceDTO {

    private Long id;

    @NotBlank(message = "L'apparence doit avoir un nom")
    private String nom;

    @NotNull
    @Min(value = 0, message = "Le prix ne peut pas être négatif")
    private Double prix;

    @NotBlank(message = "L'url ou le chemin de l'image est obligatoire")
    private String image;

    private String description;

    public ApparenceDTO() {}

    public ApparenceDTO(Long id, String nom, Double prix, String image, String description) {
        this.id = id;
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
