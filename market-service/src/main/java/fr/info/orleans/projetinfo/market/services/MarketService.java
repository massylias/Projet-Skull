package fr.info.orleans.projetinfo.market.services;

import fr.info.orleans.projetinfo.market.dtos.AchatRequest;
import fr.info.orleans.projetinfo.market.dtos.ApparenceDTO;
import fr.info.orleans.projetinfo.market.dtos.TransactionDTO;

import java.util.List;

public interface MarketService {
    List<ApparenceDTO> getApparencesDisponibles();
    TransactionDTO initierAchat(Long idJoueur, Long idApparence);
    TransactionDTO acheterApparence(Long idJoueur, AchatRequest request);
    List<ApparenceDTO> getMesApparences(Long idJoueur);

    ApparenceDTO creerApparence(ApparenceDTO dto);

    void supprimerApparence(Long id);

    void retirerApparence(Long idJoueur, Long idApparence);
}