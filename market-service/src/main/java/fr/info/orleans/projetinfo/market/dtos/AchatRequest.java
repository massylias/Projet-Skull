package fr.info.orleans.projetinfo.market.dtos;

import fr.info.orleans.projetinfo.market.model.StatutTransaction;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AchatRequest {
    @NotNull(message = "L'identifiant pour l'apparence ne peut pas être vide")
    @Min(value = 1, message = "L'identifiant de l'apparence doit être valide")
    private Long idApparence;

    @NotNull(message = "La réponse au calcul est obligatoire  ")
    private String reponse;

    public AchatRequest() {}

    public AchatRequest(Long idApparence, String reponse) {
        this.idApparence = idApparence;
        this.reponse = reponse;
    }

    public Long getIdApparence() {
        return idApparence;
    }

    public void setIdApparence(Long idApparence) {
        this.idApparence = idApparence;
    }

    public String getReponse() {
        return reponse;
    }

    public void setReponse(String reponse) {
        this.reponse = reponse;
    }
}
