package fr.info.orleans.projetinfo.player.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.info.orleans.projetinfo.player.config.CustomUserDetailsService;
import fr.info.orleans.projetinfo.player.config.SecurityConfig;
import fr.info.orleans.projetinfo.player.dtos.LoginRequest;
import fr.info.orleans.projetinfo.player.dtos.LoginResponse;
import fr.info.orleans.projetinfo.player.dtos.PlayerDTO;
import fr.info.orleans.projetinfo.player.dtos.RegisterRequest;
import fr.info.orleans.projetinfo.player.jwt.JwtAuthentificationFilter;
import fr.info.orleans.projetinfo.player.jwt.JwtService;
import fr.info.orleans.projetinfo.player.services.PlayerService;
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

@WebMvcTest(PlayerController.class)
@Import({SecurityConfig.class,JwtAuthentificationFilter.class})
public class PlayerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PlayerService playerService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private PlayerDTO joueurTestDTO() {
        return new PlayerDTO(1L, "test@projet-skull.com", "USER", false, LocalDateTime.of(2026, 12, 1, 10, 0));
    }

    @Test
    // POST /api/players/register - Doit inscrire un joueur et retourner 201
    public void registerPlayerOK() throws Exception {
        RegisterRequest req = new RegisterRequest("test@projet-skull.com", "password123");
        when(playerService.savePlayer(any())).thenReturn(joueurTestDTO());

        mockMvc.perform(post("/api/players/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@projet-skull.com"));
    }

    @Test
    // POST /api/players/register - Doit rejeter une inscription invalide avec 400
    public void registerPlayerKO() throws Exception {
        RegisterRequest req = new RegisterRequest("pas-un-email", "123");

        mockMvc.perform(post("/api/players/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(playerService);
    }

    @Test
    // POST /api/players/login - Doit connecter un joueur et retourner 200 avec le token
    public void loginOK() throws Exception {
        LoginRequest req = new LoginRequest("test@projet-skull.com", "password123");
        when(playerService.loginPlayer(any())).thenReturn(new LoginResponse("jwt-token", joueurTestDTO()));

        mockMvc.perform(post("/api/players/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }


    @Test
    // POST /api/players/login - Doit rejeter une connexion invalide avec 400
    public void loginKO() throws Exception {
        LoginRequest req = new LoginRequest("pas-un-email", "");

        mockMvc.perform(post("/api/players/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(playerService);
    }

    @Test
    // GET /api/players - Doit refuser l'accès sans authentification
    public void getAllPlayersKO() throws Exception {
        mockMvc.perform(get("/api/players"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(playerService);
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    // GET /api/players - Doit retourner la liste des joueurs si authentifié
    public void getAllPlayersOK() throws Exception {
        when(playerService.getAllPlayers()).thenReturn(List.of(joueurTestDTO()));

        mockMvc.perform(get("/api/players"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    // GET /api/players/{id} - Doit retourner le joueur par son identifiant
    public void getPlayerByIdOK() throws Exception {
        when(playerService.getPlayerById(1L)).thenReturn(joueurTestDTO());

        mockMvc.perform(get("/api/players/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@projet-skull.com"));
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    // GET /api/players/me - Doit retourner le profil du joueur connecté via Principal
    public void getMeOK() throws Exception {
        when(playerService.getPlayerByEmail("test@projet-skull.com")).thenReturn(joueurTestDTO());

        mockMvc.perform(get("/api/players/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@projet-skull.com"));
    }

    @Test
    @WithMockUser(roles = "USER")
    // PUT /api/players/{id}/ban - Doit refuser le bannissement à un non-admin
    public void banPlayerKO() throws Exception {
        mockMvc.perform(put("/api/players/1/ban"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(playerService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    // PUT /api/players/{id}/ban - Doit bannir un joueur si ADMIN
    public void banPlayerOK() throws Exception {
        mockMvc.perform(put("/api/players/1/ban"))
                .andExpect(status().isNoContent());
        verify(playerService).banPlayer(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    // PUT /api/players/{id}/deban - Doit débannir un joueur si ADMIN
    public void debanPlayerOK() throws Exception {
        mockMvc.perform(put("/api/players/1/deban"))
                .andExpect(status().isNoContent());
        verify(playerService).debanPlayer(1L);
    }
}