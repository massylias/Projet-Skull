package fr.info.orleans.projetinfo.game.TestController;

import fr.info.orleans.projetinfo.game.config.SecurityConfig;
import fr.info.orleans.projetinfo.game.controller.SignalementController;
import fr.info.orleans.projetinfo.game.jwt.JwtService;
import fr.info.orleans.projetinfo.game.model.Signalement;
import fr.info.orleans.projetinfo.game.repository.SignalementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SignalementController.class)
@Import(SecurityConfig.class)
class SignalementControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private SignalementRepository signalementRepository;
    @MockBean private JwtService jwtService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_listeLesSignalements() throws Exception {
        when(signalementRepository.findByTraiteOrderByDateSignalementDesc(false))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/signalements")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void joueur_refuse() throws Exception {
        mockMvc.perform(get("/api/signalements")).andExpect(status().isForbidden());

        verifyNoInteractions(signalementRepository);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_traiteUnSignalement() throws Exception {
        Signalement signalement = new Signalement();
        when(signalementRepository.findById(1L)).thenReturn(Optional.of(signalement));

        mockMvc.perform(put("/api/signalements/1/traiter")).andExpect(status().isOk());

        assertTrue(signalement.isTraite());
        verify(signalementRepository).save(signalement);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void signalementIntrouvable() throws Exception {
        when(signalementRepository.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/signalements/1/traiter")).andExpect(status().isNotFound());
    }
}
