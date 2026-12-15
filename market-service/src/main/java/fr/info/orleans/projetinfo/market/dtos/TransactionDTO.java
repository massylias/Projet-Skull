package fr.info.orleans.projetinfo.market.dtos;

import fr.info.orleans.projetinfo.market.model.StatutTransaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class TransactionDTO {

    private Long id;

    @NotNull(message = "Le statut de la transaction est obligatoire")
    private StatutTransaction statut;

    @NotBlank(message = "L'operation ne peut être vide")
    private String operation;

    @NotNull(message = "La date de la transaction est obligatoire")
    private LocalDate dateTransaction;

    public TransactionDTO() {
    }

    public TransactionDTO(Long id, StatutTransaction statut, String operation, LocalDate dateTransaction) {
        this.id = id;
        this.statut = statut;
        this.operation = operation;
        this.dateTransaction = dateTransaction;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StatutTransaction getStatut() {
        return statut;
    }

    public void setStatut(StatutTransaction statut) {
        this.statut = statut;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public LocalDate getDateTransaction() {
        return dateTransaction;
    }

    public void setDateTransaction(LocalDate dateTransaction) {
        this.dateTransaction = dateTransaction;
    }
}
