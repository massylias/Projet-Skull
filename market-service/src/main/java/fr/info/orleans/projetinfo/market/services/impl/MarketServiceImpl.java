package fr.info.orleans.projetinfo.market.services.impl;

import fr.info.orleans.projetinfo.market.dtos.AchatRequest;
import fr.info.orleans.projetinfo.market.dtos.ApparenceDTO;
import fr.info.orleans.projetinfo.market.dtos.TransactionDTO;
import fr.info.orleans.projetinfo.market.model.Apparence;
import fr.info.orleans.projetinfo.market.model.Possession;
import fr.info.orleans.projetinfo.market.model.StatutTransaction;
import fr.info.orleans.projetinfo.market.model.Transaction;
import fr.info.orleans.projetinfo.market.repository.ApparenceRepository;
import fr.info.orleans.projetinfo.market.repository.PossessionRepository;
import fr.info.orleans.projetinfo.market.repository.TransactionRepository;
import fr.info.orleans.projetinfo.market.services.MarketService;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class MarketServiceImpl implements MarketService {

    private final ApparenceRepository apparenceRepository;
    private final TransactionRepository transactionRepository;
    private final PossessionRepository possessionRepository;
    private final Random random = new Random();

    public MarketServiceImpl(ApparenceRepository apparenceRepository,
                             TransactionRepository transactionRepository,
                             PossessionRepository possessionRepository) {
        this.apparenceRepository = apparenceRepository;
        this.transactionRepository = transactionRepository;
        this.possessionRepository = possessionRepository;
    }

    @Override
    public List<ApparenceDTO> getApparencesDisponibles() {
        return apparenceRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public TransactionDTO initierAchat(Long idJoueur, Long idApparence) {
        apparenceRepository.findById(idApparence)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Apparence introuvable"));

        if (possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, idApparence)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Apparence déjà possédée");
        }



        // Une seule transaction EN_ATTENTE à la fois : l'ancienne est abandonnée
        transactionRepository
                .findByIdJoueurAndIdApparenceAndStatut(idJoueur, idApparence, StatutTransaction.EN_ATTENTE)
                .ifPresent(ancienne -> {
                    ancienne.setStatut(StatutTransaction.ECHOUEE);
                    transactionRepository.save(ancienne);
                });

        // Opération aléatoire, ex : "7 + 3 = ?"
        int a = random.nextInt(10) + 1;
        int b = random.nextInt(10) + 1;

        Transaction t = new Transaction(
                a + " + " + b + " = ?",
                String.valueOf(a + b),
                StatutTransaction.EN_ATTENTE,
                LocalDateTime.now(),
                idApparence,
                idJoueur);

        return toDTO(transactionRepository.save(t));
    }

    @Override
    public TransactionDTO acheterApparence(Long idJoueur, AchatRequest request) {
        Transaction t = transactionRepository
                .findByIdJoueurAndIdApparenceAndStatut(
                        idJoueur, request.getIdApparence(), StatutTransaction.EN_ATTENTE)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aucune transaction en attente pour cet achat"));

        if (t.getReponse().equals(String.valueOf(request.getReponse()).trim())) {
            t.setStatut(StatutTransaction.VALIDEE);
            possessionRepository.save(
                    new Possession(LocalDateTime.now(), t.getIdApparence(), idJoueur));
        } else {
            t.setStatut(StatutTransaction.ECHOUEE);
        }

        return toDTO(transactionRepository.save(t));
    }

    @Override
    public List<ApparenceDTO> getMesApparences(Long idJoueur) {
        List<Long> ids = possessionRepository.findByIdJoueur(idJoueur).stream()
                .map(Possession::getIdApparence)
                .toList();
        return apparenceRepository.findAllById(ids).stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    public ApparenceDTO creerApparence(ApparenceDTO dto) {
        Apparence apparence = new Apparence(
                dto.getNom(),
                dto.getPrix(),
                dto.getImage(),
                dto.getDescription()
        );
        return toDTO(apparenceRepository.save(apparence));
    }

    @Override
    @Transactional
    public void supprimerApparence(Long id) {
        if (!apparenceRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Apparence introuvable");
        }
        // Ordre important pour éviter les erreurs de clés étrangères
        possessionRepository.deleteByIdApparence(id);
        transactionRepository.deleteByIdApparence(id);
        apparenceRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void retirerApparence(Long idJoueur, Long idApparence) {
        if (!possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, idApparence)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Apparence non possédée");
        }
        possessionRepository.deleteByIdJoueurAndIdApparence(idJoueur, idApparence);
    }

    private ApparenceDTO toDTO(Apparence a) {
        return new ApparenceDTO(a.getId(), a.getNom(), a.getPrix(), a.getImage(), a.getDescription());
    }

    private TransactionDTO toDTO(Transaction t) {
        return new TransactionDTO(t.getId(), t.getStatut(), t.getOperation(),
                t.getDateTransaction());
    }
}