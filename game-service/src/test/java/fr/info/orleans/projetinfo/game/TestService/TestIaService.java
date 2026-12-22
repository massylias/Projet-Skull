package fr.info.orleans.projetinfo.game.TestService;

import fr.info.orleans.projetinfo.game.dtos.PlayActionRequest;
import fr.info.orleans.projetinfo.game.dtos.TypeAction;
import fr.info.orleans.projetinfo.game.exceptions.RessourceIntrouvableException;
import fr.info.orleans.projetinfo.game.model.*;
import fr.info.orleans.projetinfo.game.repository.ParticipationRepository;
import fr.info.orleans.projetinfo.game.repository.PartieRepository;
import fr.info.orleans.projetinfo.game.repository.TuileRepository;
import fr.info.orleans.projetinfo.game.services.IaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestIaService {

    @Mock private PartieRepository partieRepository;
    @Mock private ParticipationRepository participationRepository;
    @Mock private TuileRepository tuileRepository;
    @Mock private Random random;

    @InjectMocks private IaService iaService;

    @BeforeEach
    void initialisation() {
        ReflectionTestUtils.setField(iaService, "random", random);
    }

    private void preparerPartie(PhaseDeJeu phase, Integer enchereMax, Tuile... tuiles) {
        Partie partie = new Partie();
        partie.setPhase(phase);
        partie.setEnchereMax(enchereMax);
        Participation participation = new Participation();
        participation.setIdJoueur(10L);
        when(partieRepository.findById(1L)).thenReturn(Optional.of(partie));
        when(participationRepository.findByIdPartieOrderByPositionAsc(1L))
                .thenReturn(List.of(participation));
        when(tuileRepository.findByIdPartieAndIdJoueurOrderByPositionAsc(1L, 10L))
                .thenReturn(List.of(tuiles));
    }

    private Tuile tuile(TypeTuile type, boolean faceCachee) {
        Tuile tuile = new Tuile(1L, 10L, type, 0);
        tuile.setFaceCachee(faceCachee);
        return tuile;
    }

    private void tirage(int valeur) {
        when(random.nextInt(anyInt())).thenReturn(valeur);
    }

    private void verifier(TypeAction attendue) {
        assertEquals(attendue, iaService.deciderCoup(1L, 10L).getAction());
    }

    @Test
    public void partieInexistante() {
        when(partieRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RessourceIntrouvableException.class,
                () -> iaService.deciderCoup(1L, 10L));
    }

    @Test
    public void premierePose() {
        preparerPartie(PhaseDeJeu.POSE, null, tuile(TypeTuile.FLEUR, true));
        tirage(0);
        PlayActionRequest resultat = iaService.deciderCoup(1L, 10L);
        assertEquals(TypeAction.POSER_TUILE, resultat.getAction());
        assertEquals(TypeTuile.FLEUR, resultat.getTypeTuile());
    }

    @Test
    public void mainVide_encherit() {
        preparerPartie(PhaseDeJeu.POSE, 1, tuile(TypeTuile.FLEUR, false));
        PlayActionRequest resultat = iaService.deciderCoup(1L, 10L);
        assertEquals(TypeAction.ENCHERIR, resultat.getAction());
        assertEquals(2, resultat.getValeur());
    }

    @Test
    public void phasePose_tirageFaible_pose() {
        preparerPartie(PhaseDeJeu.POSE, null,
                tuile(TypeTuile.FLEUR, false), tuile(TypeTuile.CRANE, true));
        tirage(0);
        verifier(TypeAction.POSER_TUILE);
    }

    @Test
    public void phasePose_tirageFort_encherit() {
        preparerPartie(PhaseDeJeu.POSE, null,
                tuile(TypeTuile.FLEUR, false), tuile(TypeTuile.CRANE, true));
        tirage(90);
        verifier(TypeAction.ENCHERIR);
    }

    @Test
    public void enchereMaximale_seRetire() {
        preparerPartie(PhaseDeJeu.ENCHERE, 1, tuile(TypeTuile.FLEUR, false));
        verifier(TypeAction.SE_RETIRER);
    }

    @Test
    public void sansCrane_tirageFaible_encherit() {
        preparerPartie(PhaseDeJeu.ENCHERE, 0, tuile(TypeTuile.FLEUR, false));
        tirage(50);
        verifier(TypeAction.ENCHERIR);
    }

    @Test
    public void sansCrane_tirageFort_seRetire() {
        preparerPartie(PhaseDeJeu.ENCHERE, 0, tuile(TypeTuile.FLEUR, false));
        tirage(90);
        verifier(TypeAction.SE_RETIRER);
    }

    @Test
    public void avecCrane_tirageFaible_encherit() {
        preparerPartie(PhaseDeJeu.ENCHERE, 0, tuile(TypeTuile.CRANE, false));
        tirage(10);
        verifier(TypeAction.ENCHERIR);
    }

    @Test
    public void avecCrane_tirageFort_seRetire() {
        preparerPartie(PhaseDeJeu.ENCHERE, 0, tuile(TypeTuile.CRANE, false));
        tirage(50);
        verifier(TypeAction.SE_RETIRER);
    }
}