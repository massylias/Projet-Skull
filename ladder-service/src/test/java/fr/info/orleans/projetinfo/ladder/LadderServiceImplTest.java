package fr.info.orleans.projetinfo.ladder;

import fr.info.orleans.projetinfo.ladder.dtos.GameHistoryDTO;
import fr.info.orleans.projetinfo.ladder.dtos.GameResultDTO;
import fr.info.orleans.projetinfo.ladder.dtos.PlayerStatsDTO;
import fr.info.orleans.projetinfo.ladder.model.Historique;
import fr.info.orleans.projetinfo.ladder.repository.HistoriqueRepository;
import fr.info.orleans.projetinfo.ladder.services.impl.LadderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LadderServiceImplTest {

    @Mock
    private HistoriqueRepository historiqueRepository;

    @InjectMocks
    private LadderServiceImpl ladderService;

    private GameResultDTO resultatTest;

    @BeforeEach
    public void setUp() {
        LocalDateTime dateFin = LocalDateTime.of(2026, 12, 20, 18, 0);
        resultatTest = new GameResultDTO(10L, 1L, 100, 0, true, dateFin);
    }

    @Test
    // Doit enregistrer un résultat de partie s'il n'existe pas déjà
    public void recordGameResult_success() {
        when(historiqueRepository.existsByIdPartieAndIdJoueur(10L, 1L)).thenReturn(false);

        ladderService.recordGameResult(resultatTest);

        verify(historiqueRepository).save(any(Historique.class));
    }

    @Test
    // Doit lever une exception 409 si le résultat existe déjà pour ce joueur et cette partie
    public void recordGameResult_alreadyExists() {
        when(historiqueRepository.existsByIdPartieAndIdJoueur(10L, 1L)).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> ladderService.recordGameResult(resultatTest));
        verify(historiqueRepository, never()).save(any());
    }

    @Test
    // Doit calculer et trier le classement des joueurs
    public void getLeaderboard_returnsList() {
        Historique h1 = new Historique(100, 0, true, 1L, 10L, LocalDateTime.now());
        Historique h2 = new Historique(50, 2, false, 2L, 10L, LocalDateTime.now());
        Historique h3 = new Historique(120, 0, true, 1L, 11L, LocalDateTime.now());

        when(historiqueRepository.findAll()).thenReturn(List.of(h1, h2, h3));

        List<PlayerStatsDTO> result = ladderService.getLeaderboard();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getIdJoueur());
        assertEquals(2, result.get(0).getTotalParties());
        assertEquals(2, result.get(0).getTotalVictoires());
        assertEquals(110.0, result.get(0).getScoreMoyen());
    }

    @Test
    // Doit retourner l'historique regroupé par partie pour un joueur
    public void getPlayerHistory_found() {
        Historique hJoueur = new Historique(100, 0, true, 1L, 10L, LocalDateTime.now());
        Historique hAdversaire = new Historique(40, 3, false, 2L, 10L, LocalDateTime.now());

        when(historiqueRepository.findByIdJoueur(1L)).thenReturn(List.of(hJoueur));
        when(historiqueRepository.findByIdPartie(10L)).thenReturn(List.of(hJoueur, hAdversaire));

        List<GameHistoryDTO> result = ladderService.getPlayerHistory(1L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getIdPartie());
        assertEquals(2, result.get(0).getResultats().size());
    }

    @Test
    // Doit retourner une liste vide si le joueur n'a aucune partie
    public void getPlayerHistory_empty() {
        when(historiqueRepository.findByIdJoueur(99L)).thenReturn(List.of());

        List<GameHistoryDTO> result = ladderService.getPlayerHistory(99L);

        assertTrue(result.isEmpty());
    }

    @Test
    // Doit déléguer la suppression de l'historique au repository
    void deletePlayerHistory_success() {
        Long playerId = 1L;

        ladderService.deletePlayerHistory(playerId);

        verify(historiqueRepository).deleteByIdJoueur(playerId);
    }
}