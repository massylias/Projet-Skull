package fr.info.orleans.projetinfo.game.TestService;


import fr.info.orleans.projetinfo.game.dtos.CreateGameRequest;
import fr.info.orleans.projetinfo.game.dtos.GameDTO;
import fr.info.orleans.projetinfo.game.dtos.GameStateDTO;
import fr.info.orleans.projetinfo.game.dtos.JoinGameRequest;
import fr.info.orleans.projetinfo.game.exceptions.ActionInterditeException;
import fr.info.orleans.projetinfo.game.exceptions.ConflitException;
import fr.info.orleans.projetinfo.game.exceptions.RequeteInvalideException;
import fr.info.orleans.projetinfo.game.exceptions.RessourceIntrouvableException;
import fr.info.orleans.projetinfo.game.model.*;
import fr.info.orleans.projetinfo.game.repository.*;
import fr.info.orleans.projetinfo.game.services.IaService;
import fr.info.orleans.projetinfo.game.services.impl.GameServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestGameService {

    @Mock private PartieRepository partieRepository;
    @Mock private ParticipationRepository participationRepository;
    @Mock private TuileRepository tuileRepository;
    @Mock private EnchereRepository enchereRepository;
    @Mock private SignalementRepository signalementRepository;
    @Mock private IaService iaService;

    @InjectMocks private GameServiceImpl gameService;

    @Test
    public void testCreateGame()
    {
        CreateGameRequest request = new CreateGameRequest(4, 2);
        GameDTO resultat = gameService.createGame(request, 5L);
        assertEquals(StatutPartie.EN_ATTENTE, resultat.getStatut());
        assertEquals(4, resultat.getNbJoueurs());
        assertEquals(2, resultat.getNbIa());
        assertEquals(5L, resultat.getIdCreateur());
        assertEquals(1, resultat.getNbParticipants());

        verify(partieRepository).save(any(Partie.class));
        verify(participationRepository).save(any(Participation.class));
    }

    @Test
    public void testGetGamesAucunePartie()
    {
        when(partieRepository.findByStatutOrderByDateCreationDesc(StatutPartie.EN_ATTENTE)).thenReturn(List.of());
        List<GameDTO> resultat = gameService.getGames();
        assertTrue(resultat.isEmpty());
        verify(participationRepository, never()).countByIdPartie(any());
    }

    @Test
    public void testGetGamesUnePartie()
    {
        Partie partie =  new Partie(4,1,5L,StatutPartie.EN_ATTENTE);
        when(partieRepository.findByStatutOrderByDateCreationDesc(StatutPartie.EN_ATTENTE)).thenReturn(List.of(partie));
        when(participationRepository.countByIdPartie(any())).thenReturn(2L);
        List<GameDTO> resultat = gameService.getGames();
        assertEquals(1, resultat.size());
        assertEquals(5L, resultat.get(0).getIdCreateur());
        assertEquals(2, resultat.get(0).getNbParticipants());
    }

    @Test
    public void testJoinGamePartieExistante()
    {
        JoinGameRequest request = new JoinGameRequest();
        Partie partie =  new Partie(4,1,5L,StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(2L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(2L, 6L)).thenReturn(false);
        when(participationRepository.countByIdPartie(2L)).thenReturn(3L);
        assertDoesNotThrow(() -> gameService.joinGame(2L,6L,request));
        verify(participationRepository).save(any(Participation.class));
    }

    @Test
    public void testJoinPartieIntrouvable()
    {
        JoinGameRequest request = new JoinGameRequest();
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.joinGame(1L,6L,request));
        verify(partieRepository).findById(1L);
        verify(participationRepository, never()).existsByIdPartieAndIdJoueur(any(),any());
    }

    @Test
    public void testJoinPartieCommencee()
    {
        JoinGameRequest request = new JoinGameRequest();

        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.joinGame(1L, 6L, request));
        verify(partieRepository).findById(1L);
        verify(participationRepository, never()).existsByIdPartieAndIdJoueur(any(), any());
    }

    @Test
    public void testJoinJoueurPresent()
    {
        JoinGameRequest request = new JoinGameRequest();
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 6L)).thenReturn(true);
        assertThrows(ConflitException.class,
                () -> gameService.joinGame(1L, 6L, request));
        verify(participationRepository).existsByIdPartieAndIdJoueur(1L, 6L);
        verify(participationRepository, never()).save(any(Participation.class));
    }

    @Test
    public void testJoinPartieComplete()
    {
        JoinGameRequest request = new JoinGameRequest();
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 6L)).thenReturn(false);
        when(participationRepository.countByIdPartie(1L)).thenReturn(4L);
        assertThrows(ConflitException.class,
                () -> gameService.joinGame(1L, 6L, request));
        verify(participationRepository, never()).save(any(Participation.class));
    }

    @Test
    public void testQuittePartieInexistante()
    {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.leaveGame(1L, 5L));
        verify(participationRepository, never()).findByIdPartieAndIdJoueur(any(), any());
    }

    @Test
    public void testQuitteJoueurPasParticipant()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L)).thenReturn(Optional.empty());
        assertThrows(ActionInterditeException.class,
                () -> gameService.leaveGame(1L, 5L));
        verify(participationRepository, never()).delete(any());
        verify(participationRepository, never()).save(any());
    }

    @Test
    public void testQuittePartieEnCours()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        Participation participation = new Participation();
        when(partieRepository.findById(1L))
                .thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L))
                .thenReturn(Optional.of(participation));
        gameService.leaveGame(1L, 5L);
        assertTrue(participation.isaQuitte());
        assertTrue(participation.isEstIa());
        verify(participationRepository).save(participation);
        verify(participationRepository, never()).delete(any());
    }

    @Test
    public void testQuittePartieEnAttente()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        Participation participation = new Participation();
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L)).thenReturn(Optional.of(participation));
        gameService.leaveGame(1L, 5L);
        verify(participationRepository).delete(participation);
        verify(participationRepository, never()).save(any());
    }

     @Test
    public void testGetGamePartieIntrouvable()
     {
         when(partieRepository.findById(1L)).thenReturn(Optional.empty());
         assertThrows(RessourceIntrouvableException.class,
                 () -> gameService.getGameState(1L, 5L));
         verify(participationRepository, never()).findByIdPartieOrderByPositionAsc(any());
     }

    @Test
    public void testGetGameStateSansParticipants()
    {
        Partie partie = mock(Partie.class);
        when(partie.getId()).thenReturn(1L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of());
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of());
        GameStateDTO resultat = gameService.getGameState(1L, 5L);
        assertNotNull(resultat);
        verify(participationRepository).findByIdPartieOrderByPositionAsc(1L);
    }

    @Test
    public void testGetGameStateJoueurNonConnecte()
    {
        Partie partie = mock(Partie.class);
        when(partie.getId()).thenReturn(1L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of());
        GameStateDTO resultat = gameService.getGameState(1L, null);
        assertNotNull(resultat);
        verify(tuileRepository, never()).findByIdPartieAndIdJoueurOrderByPositionAsc(any(), any());
    }

    @Test
    public void testStartGamePartieIntrouvable()
    {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.startGame(1L, 5L));
        verify(participationRepository, never()).countByIdPartie(1L);
    }

    @Test
    public void testStartGamePartieDejaCommencee() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.startGame(1L, 5L));
        verify(participationRepository, never()).countByIdPartie(1L);
    }

    @Test
    public void testStartGamePasAssezDeJoueurs()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.countByIdPartie(1L)).thenReturn(1L);
        assertThrows(RequeteInvalideException.class,
                () -> gameService.startGame(1L, 5L));
        verify(participationRepository, never()).countByIdPartieAndEstIaTrue(1L);
    }

    @Test
    public void testStartGameSucces()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setEstIa(false);
        Participation p2 = new Participation();
        p2.setIdJoueur(6L);
        p2.setEstIa(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.countByIdPartie(1L)).thenReturn(2L);
        when(participationRepository.countByIdPartieAndEstIaTrue(1L)).thenReturn(0L);
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        gameService.startGame(1L, 5L);
        assertEquals(StatutPartie.EN_COURS, partie.getStatut());
        assertEquals(PhaseDeJeu.POSE, partie.getPhase());
        assertEquals(1, partie.getMancheCourante());
        verify(participationRepository, times(1)).save(any(Participation.class));
        //verify(tuileRepository, times(12)).save(any(Tuile.class));
        verify(partieRepository).save(partie);
    }

    @Test
    public void testPlayTuilePartieIntrouvable() {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.playTuile(1L, 5L, TypeTuile.FLEUR));
        verify(participationRepository, never()).findByIdPartieOrderByPositionAsc(any());
    }

    @Test
    public void testPlayTuileMauvaisePhase() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.playTuile(1L, 5L, TypeTuile.FLEUR));
        verify(tuileRepository, never()).findByIdPartieAndIdJoueurOrderByPositionAsc(any(), any());
    }

    @Test
    public void testPlayTuileMauvaisJoueur() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(10L);
        Participation p2 = new Participation();
        p2.setIdJoueur(5L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        assertThrows(ActionInterditeException.class,
                () -> gameService.playTuile(1L, 5L, TypeTuile.FLEUR));
        verify(tuileRepository, never()).findByIdPartieAndIdJoueurOrderByPositionAsc(any(), any());
    }

    @Test
    public void testPlayTuileAucuneTuileDisponible() {
        Partie partie = new Partie(1L, 4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of());
        assertThrows(ConflitException.class,
                () -> gameService.playTuile(1L, 5L, TypeTuile.FLEUR));
        verify(tuileRepository, never()).save(any(Tuile.class));
    }


    @Test
    public void testPlayTuileSucces() {
        Partie partie = new Partie(1L, 4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setTuilesRestantes(4);
        Tuile tuile = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        tuile.setFaceCachee(true);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of(tuile));
        gameService.playTuile(1L, 5L, TypeTuile.FLEUR);
        assertFalse(tuile.isFaceCachee());
        verify(tuileRepository).save(tuile);
        verify(partieRepository).save(partie);
    }

    @Test
    public void testBidPartieIntrouvable()
    {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.bid(1L, 5L, 2));
    }

    @Test
    public void testBidMauvaisePhase()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.DEFI);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.bid(1L, 5L, 2));
        verify(tuileRepository, never()).findByIdPartieAndIdJoueurOrderByPositionAsc(any(), any());
    }

    @Test
    public void testBidMauvaisJoueur() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(10L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        assertThrows(ActionInterditeException.class,
                () -> gameService.bid(1L, 5L, 2));
    }

    @Test
    public void testBidAucuneTuilePosee() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of());
        assertThrows(RequeteInvalideException.class,
                () -> gameService.bid(1L, 5L, 2));
        verify(enchereRepository, never()).save(any(Enchere.class));
    }

    @Test
    public void testBidMontantInsuffisant() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        partie.setEnchereMax(3);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        Tuile tuile = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        tuile.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of(tuile));
        assertThrows(RequeteInvalideException.class,
                () -> gameService.bid(1L, 5L, 3));
        verify(enchereRepository, never()).save(any(Enchere.class));
    }

    @Test
    public void testBidMontantSuperieurAuxTuilesPosees()
    {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        Tuile tuile = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        tuile.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of(tuile));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(tuile));
        assertThrows(RequeteInvalideException.class,
                () -> gameService.bid(1L, 5L, 2));
        verify(enchereRepository, never()).save(any(Enchere.class));
    }

    @Test
    void testBidSucces() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        partie.setJoueurCourant(0);
        partie.setMancheCourante(1);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setTuilesRestantes(4);
        Tuile tuile = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        tuile.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of(tuile));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(tuile));
        gameService.bid(1L, 5L, 1);
        assertEquals(1, partie.getEnchereMax());
        assertEquals(PhaseDeJeu.DEFI, partie.getPhase());
        verify(enchereRepository).save(any(Enchere.class));
    }

    @Test
    public void testSeRetirerPartieIntrouvable()
    {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.seRetirer(1L, 5L));
        verify(enchereRepository, never()).save(any());
    }

    @Test
    public void testSeRetirerMauvaisePhase() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.seRetirer(1L, 5L));
        verify(enchereRepository, never()).save(any());
    }

    @Test
    public void testSeRetirerMauvaisJoueur() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.ENCHERE);
        partie.setJoueurCourant(0);
        Participation p1 = new Participation();
        p1.setIdJoueur(10L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1));
        assertThrows(ActionInterditeException.class,
                () -> gameService.seRetirer(1L, 5L));
        verify(enchereRepository, never()).save(any());
    }

    @Test
    public void testSeRetirerSansEncherePrecedente() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.ENCHERE);
        partie.setJoueurCourant(0);
        partie.setMancheCourante(1);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setTuilesRestantes(4);
        Participation p2 = new Participation();
        p2.setIdJoueur(6L);
        p2.setTuilesRestantes(4);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        when(enchereRepository.findByIdPartieAndMancheOrderByDateEnchereAsc(1L, 1)).thenReturn(List.of());
        when(enchereRepository.countByIdPartieAndMancheAndRetireTrue(1L, 1)).thenReturn(0L);
        gameService.seRetirer(1L, 5L);
        verify(enchereRepository).save(argThat(e ->
                e.getIdJoueur().equals(5L)
                        && e.getValeur() == 0
                        && e.isRetire()
        ));
    }

    @Test
    public void testSeRetirerAvecEncherePrecedente()
    {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.ENCHERE);
        partie.setJoueurCourant(0);
        partie.setMancheCourante(1);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setTuilesRestantes(4);
        Participation p2 = new Participation();
        p2.setIdJoueur(6L);
        p2.setTuilesRestantes(4);
        Enchere enchere = new Enchere();
        enchere.setIdPartie(1L);
        enchere.setIdJoueur(5L);
        enchere.setValeur(2);
        enchere.setManche(1);
        enchere.setRetire(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        when(enchereRepository.findByIdPartieAndMancheOrderByDateEnchereAsc(1L, 1)).thenReturn(List.of(enchere));
        when(enchereRepository.countByIdPartieAndMancheAndRetireTrue(1L, 1)).thenReturn(0L);
        gameService.seRetirer(1L, 5L);
        assertTrue(enchere.isRetire());
        verify(enchereRepository).save(enchere);
    }

    @Test
    public void testResoudreDefiPartieIntrouvable() {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.resoudreDefi(1L, 5L, 2));
        verify(tuileRepository, never()).findByIdPartie(1L);
    }

    @Test
    public void testResoudreDefiMauvaisePhase()
    {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.POSE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.resoudreDefi(1L, 5L, 2));
        verify(tuileRepository, never()).findByIdPartie(1L);
    }

    @Test
    public void testResoudreDefiPasAssezDeTuiles() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.DEFI);
        Tuile tuile = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        tuile.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(tuile));
        assertThrows(ConflitException.class,
                () -> gameService.resoudreDefi(1L, 5L, 3));
        verify(participationRepository, never()).findByIdPartieAndIdJoueur(1L, 5L);
    }

    @Test
    public void testResoudreDefiParticipationIntrouvable() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.DEFI);
        Tuile tuile1 = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        Tuile tuile2 = new Tuile(1L, 6L, TypeTuile.FLEUR, 0);
        tuile1.setFaceCachee(false);
        tuile2.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(tuile1, tuile2));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.resoudreDefi(1L, 5L, 2));
        verify(participationRepository, never()).save(any());
    }

    @Test
    public void testResoudreDefiAvecCrane() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.DEFI);
        partie.setMancheCourante(1);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setScore(0);
        p1.setTuilesRestantes(4);
        Participation p2 = new Participation();
        p2.setIdJoueur(6L);
        p2.setScore(0);
        p2.setTuilesRestantes(4);
        Tuile crane = new Tuile(1L, 5L, TypeTuile.CRANE, 0);
        Tuile fleur = new Tuile(1L, 6L, TypeTuile.FLEUR, 1);
        crane.setFaceCachee(false);
        fleur.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(crane, fleur));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L)).thenReturn(Optional.of(p1));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 5L)).thenReturn(List.of(crane));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        gameService.resoudreDefi(1L, 5L, 1);
        assertEquals(3, p1.getTuilesRestantes());
        verify(participationRepository).save(p1);
        verify(tuileRepository).delete(crane);
        assertEquals(2, partie.getMancheCourante());
        assertEquals(PhaseDeJeu.POSE, partie.getPhase());
    }

    @Test
    public void testResoudreDefiSansCrane()
    {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.DEFI);
        partie.setMancheCourante(1);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setScore(0);
        p1.setTuilesRestantes(4);
        Participation p2 = new Participation();
        p2.setIdJoueur(6L);
        p2.setScore(0);
        p2.setTuilesRestantes(4);
        Tuile fleur1 = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        Tuile fleur2 = new Tuile(1L, 6L, TypeTuile.FLEUR, 1);
        fleur1.setFaceCachee(false);
        fleur2.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(fleur1, fleur2));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L)).thenReturn(Optional.of(p1));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        gameService.resoudreDefi(1L, 5L, 1);
        assertEquals(1, p1.getScore());
        verify(participationRepository).save(p1);
        assertEquals(2, partie.getMancheCourante());
        assertEquals(PhaseDeJeu.POSE, partie.getPhase());
    }

    @Test
    public void testResoudreDefiVictoire() {
        Partie partie = new Partie(1L,4, 1, 5L, StatutPartie.EN_COURS);
        partie.setPhase(PhaseDeJeu.DEFI);
        Participation p1 = new Participation();
        p1.setIdJoueur(5L);
        p1.setScore(1);
        p1.setTuilesRestantes(4);
        Participation p2 = new Participation();
        p2.setIdJoueur(6L);
        p2.setScore(0);
        p2.setTuilesRestantes(4);
        Tuile fleur = new Tuile(1L, 5L, TypeTuile.FLEUR, 0);
        fleur.setFaceCachee(false);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(tuileRepository.findByIdPartie(1L)).thenReturn(List.of(fleur));
        when(participationRepository.findByIdPartieAndIdJoueur(1L, 5L)).thenReturn(Optional.of(p1));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L)).thenReturn(List.of(p1, p2));
        gameService.resoudreDefi(1L, 5L, 1);
        assertEquals(2, p1.getScore());
        assertEquals(StatutPartie.TERMINEE, partie.getStatut());
        verify(partieRepository).save(partie);
        assertEquals(PhaseDeJeu.DEFI, partie.getPhase());
    }

    @Test
    public void testSignalerJoueurPartieIntrouvable()
    {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> gameService.signalerJoueur(1L, 5L, 6L, "Triche"));
        verify(signalementRepository, never()).save(any());
    }

    @Test
    public void testSignalerJoueurPartieEnAttente() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_ATTENTE);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(ConflitException.class,
                () -> gameService.signalerJoueur(1L, 5L, 6L, "Triche"));
        verify(participationRepository, never()).existsByIdPartieAndIdJoueur(any(), any());
    }

    @Test
    public void testSignalerJoueurLuiMeme() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        assertThrows(RequeteInvalideException.class,
                () -> gameService.signalerJoueur(1L, 5L, 5L, "Triche"));
        verify(participationRepository, never()).existsByIdPartieAndIdJoueur(any(), any());
    }

    @Test
    public void testSignalerJoueurSignaleurAbsent() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 5L)).thenReturn(false);
        assertThrows(ActionInterditeException.class,
                () -> gameService.signalerJoueur(1L, 5L, 6L, "Triche"));
        verify(participationRepository, never()).existsByIdPartieAndIdJoueur(1L, 6L);
        verify(signalementRepository, never()).save(any());
    }

    @Test
    public void testSignalerJoueurSignaleAbsent() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 5L)).thenReturn(true);
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 6L)).thenReturn(false);
        assertThrows(ActionInterditeException.class,
                () -> gameService.signalerJoueur(1L, 5L, 6L, "Triche"));
        verify(signalementRepository, never()).save(any());
    }

    @Test
    public void testSignalerJoueurDejaSignale() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 5L)).thenReturn(true);
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 6L)).thenReturn(true);
        when(signalementRepository.existsByIdPartieAndIdJoueurSignaleAndIdJoueurSignaleur(1L, 6L, 5L)).thenReturn(true);
        assertThrows(ConflitException.class,
                () -> gameService.signalerJoueur(1L, 5L, 6L, "Triche"));
        verify(signalementRepository, never()).save(any());
    }

    @Test
    void testSignalerJoueurSucces() {
        Partie partie = new Partie(4, 1, 5L, StatutPartie.EN_COURS);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 5L)).thenReturn(true);
        when(participationRepository.existsByIdPartieAndIdJoueur(1L, 6L)).thenReturn(true);
        when(signalementRepository.existsByIdPartieAndIdJoueurSignaleAndIdJoueurSignaleur(1L, 6L, 5L)).thenReturn(false);
        gameService.signalerJoueur(1L, 5L, 6L, "Triche");
        verify(signalementRepository).save(argThat(s ->
                s.getIdPartie().equals(1L)
                        && s.getIdJoueurSignaleur().equals(5L)
                        && s.getIdJoueurSignale().equals(6L)
                        && s.getRaison().equals("Triche")
                        && !s.isTraite()
        ));
    }

}

