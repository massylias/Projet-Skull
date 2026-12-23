package fr.info.orleans.projetinfo.game.TestController;


import fr.info.orleans.projetinfo.game.client.PlayerClient;
import fr.info.orleans.projetinfo.game.config.SecurityConfig;
import fr.info.orleans.projetinfo.game.controller.GameController;
import fr.info.orleans.projetinfo.game.dtos.PlayerIdentityDTO;
import fr.info.orleans.projetinfo.game.exceptions.RessourceIntrouvableException;
import fr.info.orleans.projetinfo.game.jwt.JwtService;
import fr.info.orleans.projetinfo.game.model.TypeTuile;
import fr.info.orleans.projetinfo.game.services.GameService;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
@Import(SecurityConfig.class)
class GameControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private GameService gameService;
    @MockBean private PlayerClient playerClient;
    @MockBean private JwtService jwtService;

    @BeforeEach
    public void jetonValide() {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("joueur@test.fr");
        when(jwtService.isTokenValid("test")).thenReturn(true);
        when(jwtService.extractAllClaims("test")).thenReturn(claims);
        when(jwtService.extractRoles("test")).thenReturn(List.of("ROLE_PLAYER"));
    }

    private void joueurConnecte() {
        PlayerIdentityDTO joueur =
                new PlayerIdentityDTO(5L, "joueur@test.fr");

        when(playerClient.getCurrentPlayer("Bearer test")).thenReturn(joueur);
    }

    private void verifierOk(MockHttpServletRequestBuilder requete) throws Exception {
        mockMvc.perform(requete.header("Authorization", "Bearer test"))
                .andExpect(status().isOk());
    }

    @Test
    public void sansAuthentification_refuse() throws Exception {
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(gameService);
    }

    @Test
    @WithMockUser
    public void getGames() throws Exception {
        when(gameService.getGames()).thenReturn(List.of());

        mockMvc.perform(get("/api/games")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    public void createGame() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nbJoueurs\":4,\"nbIa\":2}"));

        verify(gameService).createGame(any(), eq(5L));
    }

    @Test
    @WithMockUser
    public void createGame_requeteInvalide() throws Exception {
        mockMvc.perform(post("/api/games")
                        .header("Authorization", "Bearer test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(gameService);
    }

    @Test
    @WithMockUser
    public void getGameState() throws Exception {
        joueurConnecte();

        verifierOk(get("/api/games/1"));

        verify(gameService).getGameState(1L, 5L);
    }

    @Test
    @WithMockUser
    public void getGameState_partieIntrouvable() throws Exception {
        joueurConnecte();
        when(gameService.getGameState(1L, 5L))
                .thenThrow(new RessourceIntrouvableException("Partie introuvable"));

        mockMvc.perform(get("/api/games/1").header("Authorization", "Bearer test"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    public void joinGame() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"));

        verify(gameService).joinGame(eq(1L), eq(5L), any());
    }

    @Test
    @WithMockUser
    public void leaveGame() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/leave"));

        verify(gameService).leaveGame(1L, 5L);
    }

    @Test
    @WithMockUser
    public void startGame() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/start"));

        verify(gameService).startGame(1L, 5L);
    }

    @Test
    @WithMockUser
    public void playTuile() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/play-tuile").param("typeTuile", "FLEUR"));

        verify(gameService).playTuile(1L, 5L, TypeTuile.FLEUR);
    }

    @Test
    @WithMockUser
    public void bid() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/bid").param("montant", "2"));

        verify(gameService).bid(1L, 5L, 2);
    }

    @Test
    @WithMockUser
    public void seRetirer() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/se-retirer"));

        verify(gameService).seRetirer(1L, 5L);
    }

    @Test
    @WithMockUser
    public void resoudreDefi() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/defi").param("nombreTuiles", "3"));

        verify(gameService).resoudreDefi(1L, 5L, 3);
    }

    @Test
    @WithMockUser
    public void signalerJoueur() throws Exception {
        joueurConnecte();

        verifierOk(post("/api/games/1/report")
                .param("idJoueurSignale", "7")
                .param("raison", "Triche"));

        verify(gameService).signalerJoueur(1L, 5L, 7L, "Triche");
    }

    @Test
    @WithMockUser
    void joueurNonIdentifie() {
        assertThrows(ServletException.class, () -> mockMvc.perform(
                get("/api/games/1").header("Authorization", "Bearer test")));
    }

    @Test
    @WithMockUser
    void joueurSansIdentifiant() {
        PlayerIdentityDTO joueur = new PlayerIdentityDTO(null, "joueur@test.fr");
        when(playerClient.getCurrentPlayer("Bearer test")).thenReturn(joueur);
        assertThrows(ServletException.class, () -> mockMvc.perform(
                get("/api/games/1").header("Authorization", "Bearer test")));
    }
}
