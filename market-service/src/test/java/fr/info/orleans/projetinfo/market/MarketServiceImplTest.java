package fr.info.orleans.projetinfo.market;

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
import fr.info.orleans.projetinfo.market.services.impl.MarketServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MarketServiceImplTest {

    @Mock
    private ApparenceRepository apparenceRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private PossessionRepository possessionRepository;

    private MarketServiceImpl marketService;

    private Apparence apparence;

    @BeforeEach
    public void setUp() {
        marketService = new MarketServiceImpl(
                apparenceRepository,
                transactionRepository,
                possessionRepository
        );
        apparence = new Apparence("Crâne Doré", 150.0, "crane-dore.png", "Apparence dorée");
        apparence.setId(1L);
    }

    // "doit Retourner Catalogue"
    @Test
    public void getApparencesDisponibles_() {
        when(apparenceRepository.findAll()).thenReturn(List.of(apparence));

        List<ApparenceDTO> result = marketService.getApparencesDisponibles();

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Crâne Doré", result.get(0).getNom());
        assertEquals(150.0, result.get(0).getPrix());
        verify(apparenceRepository).findAll();
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Retourner Liste Vide"
    @Test
    public void getApparencesDisponibles_catalogueVide_() {
        when(apparenceRepository.findAll()).thenReturn(List.of());

        List<ApparenceDTO> result = marketService.getApparencesDisponibles();

        assertTrue(result.isEmpty());
        verify(apparenceRepository).findAll();
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Creer Transaction EnAttente"
    @Test
    public void initierAchat_() {
        Long idJoueur = 1L;
        Transaction sauvegardee = new Transaction(
                "3 + 4 = ?", "7", StatutTransaction.EN_ATTENTE,
                LocalDateTime.now(), 1L, idJoueur);
        sauvegardee.setId(100L);

        when(apparenceRepository.findById(1L)).thenReturn(Optional.of(apparence));
        when(possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, 1L)).thenReturn(false);
        when(transactionRepository.findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE)).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenReturn(sauvegardee);

        TransactionDTO dto = marketService.initierAchat(idJoueur, 1L);

        assertEquals(100L, dto.getId());
        assertEquals(StatutTransaction.EN_ATTENTE, dto.getStatut());
        assertNotNull(dto.getOperation());
        verify(apparenceRepository).findById(1L);
        verify(possessionRepository).existsByIdJoueurAndIdApparence(idJoueur, 1L);
        verify(transactionRepository).findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE);
        verify(transactionRepository).save(any(Transaction.class));
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Marquer Echouee"
    @Test
    public void initierAchat_ancienneTransactionEnAttente_() {
        Long idJoueur = 1L;
        Transaction ancienne = new Transaction(
                "2 + 3 = ?", "5", StatutTransaction.EN_ATTENTE,
                LocalDateTime.now().minusMinutes(1), 1L, idJoueur);
        ancienne.setId(50L);

        Transaction nouvelle = new Transaction(
                "4 + 6 = ?", "10", StatutTransaction.EN_ATTENTE,
                LocalDateTime.now(), 1L, idJoueur);
        nouvelle.setId(101L);

        when(apparenceRepository.findById(1L)).thenReturn(Optional.of(apparence));
        when(possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, 1L)).thenReturn(false);
        when(transactionRepository.findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE)).thenReturn(Optional.of(ancienne));
        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(ancienne)
                .thenReturn(nouvelle);

        TransactionDTO dto = marketService.initierAchat(idJoueur, 1L);

        assertEquals(StatutTransaction.ECHOUEE, ancienne.getStatut());
        assertEquals(101L, dto.getId());
        assertEquals(StatutTransaction.EN_ATTENTE, dto.getStatut());
        verify(apparenceRepository).findById(1L);
        verify(possessionRepository).existsByIdJoueurAndIdApparence(idJoueur, 1L);
        verify(transactionRepository).findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE);
        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Lever Conflict"
    @Test
    public void initierAchat_apparenceDejaPossedee_() {
        Long idJoueur = 1L;
        when(apparenceRepository.findById(1L)).thenReturn(Optional.of(apparence));
        when(possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketService.initierAchat(idJoueur, 1L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(apparenceRepository).findById(1L);
        verify(possessionRepository).existsByIdJoueurAndIdApparence(idJoueur, 1L);
        verify(transactionRepository, never()).save(any());
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Lever NotFound"
    @Test
    public void initierAchat_apparenceInexistante_() {
        when(apparenceRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketService.initierAchat(1L, 999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(apparenceRepository).findById(999L);
        verify(possessionRepository, never()).existsByIdJoueurAndIdApparence(any(), any());
        verify(transactionRepository, never()).save(any());
        verifyNoMoreInteractions(apparenceRepository, possessionRepository, transactionRepository);
    }

    // "doit Valider Et Creer Possession"
    @Test
    public void acheterApparence_bonneReponse_() {
        Long idJoueur = 1L;
        Transaction tx = new Transaction(
                "7 + 3 = ?", "10", StatutTransaction.EN_ATTENTE,
                LocalDateTime.now(), 1L, idJoueur);
        tx.setId(100L);

        Possession possession = new Possession(LocalDateTime.now(), 1L, idJoueur);

        when(transactionRepository.findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE)).thenReturn(Optional.of(tx));
        when(transactionRepository.save(tx)).thenReturn(tx);
        when(possessionRepository.save(any(Possession.class))).thenReturn(possession);

        TransactionDTO dto = marketService.acheterApparence(idJoueur, new AchatRequest(1L, " 10 "));

        assertEquals(StatutTransaction.VALIDEE, dto.getStatut());
        verify(transactionRepository).findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE);
        verify(possessionRepository).save(any(Possession.class));
        verify(transactionRepository).save(tx);
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Marquer Echouee Sans Possession"
    @Test
    public void acheterApparence_mauvaiseReponse_() {
        Long idJoueur = 1L;
        Transaction tx = new Transaction(
                "7 + 3 = ?", "10", StatutTransaction.EN_ATTENTE,
                LocalDateTime.now(), 1L, idJoueur);
        tx.setId(100L);

        when(transactionRepository.findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE)).thenReturn(Optional.of(tx));
        when(transactionRepository.save(tx)).thenReturn(tx);

        TransactionDTO dto = marketService.acheterApparence(idJoueur, new AchatRequest(1L, "999"));

        assertEquals(StatutTransaction.ECHOUEE, dto.getStatut());
        verify(transactionRepository).findByIdJoueurAndIdApparenceAndStatut(
                idJoueur, 1L, StatutTransaction.EN_ATTENTE);
        verify(possessionRepository, never()).save(any());
        verify(transactionRepository).save(tx);
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Lever NotFound"
    @Test
    public void acheterApparence_transactionAbsente_() {
        when(transactionRepository.findByIdJoueurAndIdApparenceAndStatut(
                1L, 1L, StatutTransaction.EN_ATTENTE)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketService.acheterApparence(1L, new AchatRequest(1L, "10")));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(transactionRepository).findByIdJoueurAndIdApparenceAndStatut(
                1L, 1L, StatutTransaction.EN_ATTENTE);
        verify(possessionRepository, never()).save(any());
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // doit Retourner Apparences Possedees
    @Test
    public void getMesApparences_() {
        Long idJoueur = 1L;
        Possession p = new Possession(LocalDateTime.now(), 1L, idJoueur);
        when(possessionRepository.findByIdJoueur(idJoueur)).thenReturn(List.of(p));
        when(apparenceRepository.findAllById(List.of(1L))).thenReturn(List.of(apparence));

        List<ApparenceDTO> result = marketService.getMesApparences(idJoueur);

        assertEquals(1, result.size());
        assertEquals("Crâne Doré", result.get(0).getNom());
        verify(possessionRepository).findByIdJoueur(idJoueur);
        verify(apparenceRepository).findAllById(List.of(1L));
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // doit Retourner Liste Vide
    @Test
    public void getMesApparences_aucunePossession_() {
        Long idJoueur = 1L;
        when(possessionRepository.findByIdJoueur(idJoueur)).thenReturn(List.of());
        when(apparenceRepository.findAllById(List.of())).thenReturn(List.of());

        List<ApparenceDTO> result = marketService.getMesApparences(idJoueur);

        assertTrue(result.isEmpty());
        verify(possessionRepository).findByIdJoueur(idJoueur);
        verify(apparenceRepository).findAllById(List.of());
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Creer Apparence"
    @Test
    public void creerApparence_() {
        ApparenceDTO input = new ApparenceDTO(null, "Crâne Rubis", 200.0, "crane-rubis.png", "Apparence rubis");
        Apparence saved = new Apparence("Crâne Rubis", 200.0, "crane-rubis.png", "Apparence rubis");
        saved.setId(2L);

        when(apparenceRepository.save(any(Apparence.class))).thenReturn(saved);

        ApparenceDTO result = marketService.creerApparence(input);

        assertEquals(2L, result.getId());
        assertEquals("Crâne Rubis", result.getNom());
        assertEquals(200.0, result.getPrix());
        assertEquals("crane-rubis.png", result.getImage());
        verify(apparenceRepository).save(any(Apparence.class));
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Supprimer Apparence Et Dependances"
    @Test
    public void supprimerApparence_() {
        when(apparenceRepository.existsById(1L)).thenReturn(true);

        marketService.supprimerApparence(1L);

        verify(apparenceRepository).existsById(1L);
        verify(possessionRepository).deleteByIdApparence(1L);
        verify(transactionRepository).deleteByIdApparence(1L);
        verify(apparenceRepository).deleteById(1L);
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Lever NotFound Suppression"
    @Test
    public void supprimerApparence_inexistante_() {
        when(apparenceRepository.existsById(999L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketService.supprimerApparence(999L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(apparenceRepository).existsById(999L);
        verify(possessionRepository, never()).deleteByIdApparence(any());
        verify(transactionRepository, never()).deleteByIdApparence(any());
        verify(apparenceRepository, never()).deleteById(any());
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Retirer Apparence Possedee"
    @Test
    public void retirerApparence_() {
        Long idJoueur = 1L;
        Long idApparence = 1L;
        when(possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, idApparence)).thenReturn(true);

        marketService.retirerApparence(idJoueur, idApparence);

        verify(possessionRepository).existsByIdJoueurAndIdApparence(idJoueur, idApparence);
        verify(possessionRepository).deleteByIdJoueurAndIdApparence(idJoueur, idApparence);
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }

    // "doit Lever NotFound Retrait"
    @Test
    public void retirerApparence_nonPossedee_() {
        Long idJoueur = 1L;
        Long idApparence = 1L;
        when(possessionRepository.existsByIdJoueurAndIdApparence(idJoueur, idApparence)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> marketService.retirerApparence(idJoueur, idApparence));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(possessionRepository).existsByIdJoueurAndIdApparence(idJoueur, idApparence);
        verify(possessionRepository, never()).deleteByIdJoueurAndIdApparence(any(), any());
        verifyNoMoreInteractions(apparenceRepository, transactionRepository, possessionRepository);
    }
}