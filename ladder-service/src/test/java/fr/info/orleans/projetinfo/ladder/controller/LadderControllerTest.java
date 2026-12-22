package fr.info.orleans.projetinfo.ladder.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.info.orleans.projetinfo.ladder.config.SecurityConfig;
import fr.info.orleans.projetinfo.ladder.dtos.GameHistoryDTO;
import fr.info.orleans.projetinfo.ladder.dtos.GameResultDTO;
import fr.info.orleans.projetinfo.ladder.dtos.PlayerStatsDTO;
import fr.info.orleans.projetinfo.ladder.jwt.JwtAuthenticationFilter;
import fr.info.orleans.projetinfo.ladder.jwt.JwtService;
import fr.info.orleans.projetinfo.ladder.services.LadderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LadderController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
public class LadderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LadderService ladderService;

    @MockBean
    private JwtService jwtService;

    @Test
    // GET /api/ladder — Doit refuser l'accès sans authentification
    public void getLeaderboardKO() throws Exception {
        mockMvc.perform(get("/api/ladder"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(ladderService);
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    // GET /api/ladder — Doit retourner le classement si authentifié
    public void getLeaderboardOK() throws Exception {
        PlayerStatsDTO stats = new PlayerStatsDTO(1L, 3, 2, 105.0);
        when(ladderService.getLeaderboard()).thenReturn(List.of(stats));

        mockMvc.perform(get("/api/ladder"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idJoueur").value(1));
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    // POST /api/ladder/record — Doit enregistrer un résultat et retourner 200
    public void recordGameResultOK() throws Exception {
        GameResultDTO dto = new GameResultDTO(10L, 1L, 100, 0, true, LocalDateTime.of(2026, 12, 20, 18, 0));

        mockMvc.perform(post("/api/ladder/record")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
        verify(ladderService).recordGameResult(any(GameResultDTO.class));
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    // GET /api/ladder/history/{playerId} — Doit retourner l'historique du joueur
    public void getPlayerHistoryOK() throws Exception {
        GameHistoryDTO history = new GameHistoryDTO(10L, List.of());
        when(ladderService.getPlayerHistory(1L)).thenReturn(List.of(history));

        mockMvc.perform(get("/api/ladder/history/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idPartie").value(10));
    }


    // DELETE /api/ladder/history/{playerId} — Doit supprimer l'historique du joueur concerné (ADMIN)
    @Test
    @WithMockUser(roles = "USER")
    void deletePlayerHistoryKO() throws Exception {
        mockMvc.perform(delete("/api/ladder/history/1"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ladderService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deletePlayerHistoryOK() throws Exception {
        mockMvc.perform(delete("/api/ladder/history/1"))
                .andExpect(status().isOk());

        verify(ladderService).deletePlayerHistory(1L);
    }
}