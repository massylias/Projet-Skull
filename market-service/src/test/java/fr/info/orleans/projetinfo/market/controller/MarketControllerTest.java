package fr.info.orleans.projetinfo.market.controller;

import fr.info.orleans.projetinfo.market.config.SecurityConfig;
import fr.info.orleans.projetinfo.market.dtos.AchatRequest;
import fr.info.orleans.projetinfo.market.dtos.ApparenceDTO;
import fr.info.orleans.projetinfo.market.dtos.TransactionDTO;
import fr.info.orleans.projetinfo.market.jwt.JwtAuthenticationFilter;
import fr.info.orleans.projetinfo.market.jwt.JwtService;
import fr.info.orleans.projetinfo.market.services.MarketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarketController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
public class MarketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MarketService marketService;

    @MockBean
    private JwtService jwtService;

    @Test
    public void testGetApparencesKOSansToken() throws Exception {
        mockMvc.perform(get("/api/market/apparences"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(marketService);
    }

    @Test
    public void testInitierAchatKOSansToken() throws Exception {
        mockMvc.perform(post("/api/market/acheter/initier")
                        .param("idJoueur", "1")
                        .param("idApparence", "1"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(marketService);
    }

    @Test
    public void testFiltreJwtOKBearerTokenValide() throws Exception {
        doReturn(true).when(jwtService).isTokenValid("token-ok");
        doReturn("test").when(jwtService).extractUsername("token-ok");
        doReturn(List.of("ROLE_USER")).when(jwtService).extractRoles("token-ok");
        doReturn(List.of()).when(marketService).getApparencesDisponibles();

        mockMvc.perform(get("/api/market/apparences")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-ok"))
                .andExpect(status().isOk());

        verify(marketService).getApparencesDisponibles();
    }

    // GET /api/market/apparences

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testGetApparencesOK() throws Exception {
        ApparenceDTO dto = new ApparenceDTO();
        dto.setId(1L);
        dto.setNom("Crâne Doré");
        dto.setPrix(150.0);

        doReturn(List.of(dto)).when(marketService).getApparencesDisponibles();

        mockMvc.perform(get("/api/market/apparences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nom").value("Crâne Doré"));
    }

    // POST /api/market/acheter/initier

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testInitierAchatOK() throws Exception {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(1L);
        dto.setOperation("3 + 4 = ?");

        doReturn(dto).when(marketService).initierAchat(1L, 1L);

        mockMvc.perform(post("/api/market/acheter/initier")
                        .param("idJoueur", "1")
                        .param("idApparence", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testInitierAchatKOConflitApparence() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Déjà possédée"))
                .when(marketService).initierAchat(1L, 1L);

        mockMvc.perform(post("/api/market/acheter/initier")
                        .param("idJoueur", "1")
                        .param("idApparence", "1"))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testInitierAchatKOParamManquant() throws Exception {
        mockMvc.perform(post("/api/market/acheter/initier")
                        .param("idJoueur", "1"))
                .andExpect(status().isBadRequest());
    }

    // POST /api/market/acheter

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testAcheterApparenceOK() throws Exception {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(1L);

        doReturn(dto).when(marketService).acheterApparence(eq(1L), any(AchatRequest.class));

        mockMvc.perform(post("/api/market/acheter")
                        .param("idJoueur", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idApparence\":1,\"reponse\":\"7\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testAcheterApparenceKOTransactionAbsente() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction introuvable"))
                .when(marketService).acheterApparence(eq(1L), any(AchatRequest.class));

        mockMvc.perform(post("/api/market/acheter")
                        .param("idJoueur", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idApparence\":1,\"reponse\":\"7\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testAcheterApparenceKOBodyInvalide() throws Exception {
        mockMvc.perform(post("/api/market/acheter")
                        .param("idJoueur", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // GET /api/market/mes-apparences

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testGetMesApparencesOK() throws Exception {
        doReturn(List.of()).when(marketService).getMesApparences(1L);

        mockMvc.perform(get("/api/market/mes-apparences")
                        .param("idJoueur", "1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "test", roles = "USER")
    public void testGetMesApparencesKOParamManquant() throws Exception {
        mockMvc.perform(get("/api/market/mes-apparences"))
                .andExpect(status().isBadRequest());
    }

    // POST /api/market/apparences (ADMIN)

    @Test
    @WithMockUser(username = "admin@projet-skull.com", roles = "ADMIN")
    public void testCreerApparenceOK() throws Exception {
        ApparenceDTO dto = new ApparenceDTO(2L, "Crâne Rubis", 200.0, "crane-rubis.png", "Apparence rubis");
        doReturn(dto).when(marketService).creerApparence(any(ApparenceDTO.class));

        mockMvc.perform(post("/api/market/apparences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Crâne Rubis\",\"prix\":200.0,\"image\":\"crane-rubis.png\",\"description\":\"Apparence rubis\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nom").value("Crâne Rubis"));
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    public void testCreerApparenceKOForbiddenUser() throws Exception {
        mockMvc.perform(post("/api/market/apparences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Crâne Rubis\",\"prix\":200.0,\"image\":\"crane-rubis.png\",\"description\":\"Apparence rubis\"}"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(marketService);
    }

    // DELETE /api/market/apparences/{id} (ADMIN)

    @Test
    @WithMockUser(username = "admin@projet-skull.com", roles = "ADMIN")
    public void testSupprimerApparenceOK() throws Exception {
        mockMvc.perform(delete("/api/market/apparences/1"))
                .andExpect(status().isNoContent());

        verify(marketService).supprimerApparence(1L);
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    public void testSupprimerApparenceKOForbiddenUser() throws Exception {
        mockMvc.perform(delete("/api/market/apparences/1"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(marketService);
    }

    @Test
    @WithMockUser(username = "admin@projet-skull.com", roles = "ADMIN")
    public void testSupprimerApparenceKONotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Apparence introuvable"))
                .when(marketService).supprimerApparence(999L);

        mockMvc.perform(delete("/api/market/apparences/999"))
                .andExpect(status().isNotFound());
    }

    // DELETE /api/market/mes-apparences/{idApparence}

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    public void testRetirerApparenceOK() throws Exception {
        mockMvc.perform(delete("/api/market/mes-apparences/1")
                        .param("idJoueur", "1"))
                .andExpect(status().isNoContent());

        verify(marketService).retirerApparence(1L, 1L);
    }

    @Test
    @WithMockUser(username = "test@projet-skull.com", roles = "USER")
    public void testRetirerApparenceKONotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Apparence non possédée"))
                .when(marketService).retirerApparence(1L, 1L);

        mockMvc.perform(delete("/api/market/mes-apparences/1")
                        .param("idJoueur", "1"))
                .andExpect(status().isNotFound());
    }
}