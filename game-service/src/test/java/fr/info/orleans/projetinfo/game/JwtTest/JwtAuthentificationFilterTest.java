package fr.info.orleans.projetinfo.game.JwtTest;



import fr.info.orleans.projetinfo.game.jwt.JwtAuthenticationFilter;
import fr.info.orleans.projetinfo.game.jwt.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock private JwtService jwtService;
    @InjectMocks private JwtAuthenticationFilter filtre;

    private final MockHttpServletResponse reponse = new MockHttpServletResponse();

    @AfterEach
    void nettoyer() {
        SecurityContextHolder.clearContext();
    }

    private void appeler(String entete) throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest();
        if (entete != null) {
            requete.addHeader("Authorization", entete);
        }
        filtre.doFilter(requete, reponse, new MockFilterChain());
    }

    private void jetonAvecSujet(String sujet) {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(sujet);
        when(jwtService.isTokenValid("t")).thenReturn(true);
        when(jwtService.extractAllClaims("t")).thenReturn(claims);
    }

    private void verifierNonAuthentifie(int statut) {
        assertEquals(statut, reponse.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void sansEntete() throws Exception {
        appeler(null);
        verifierNonAuthentifie(200);
    }

    @Test
    void enteteSansBearer() throws Exception {
        appeler("Basic abc");
        verifierNonAuthentifie(200);
    }

    @Test
    void jetonInvalide() throws Exception {
        appeler("Bearer t");
        verifierNonAuthentifie(401);
    }

    @Test
    void sujetAbsent() throws Exception {
        jetonAvecSujet(null);
        appeler("Bearer t");
        verifierNonAuthentifie(401);
    }

    @Test
    void sujetVide() throws Exception {
        jetonAvecSujet(" ");
        appeler("Bearer t");
        verifierNonAuthentifie(401);
    }

    @Test
    void erreurDeLecture() throws Exception {
        when(jwtService.isTokenValid("t")).thenThrow(new IllegalArgumentException());
        appeler("Bearer t");
        verifierNonAuthentifie(401);
    }

    @Test
    void jetonValide() throws Exception {
        jetonAvecSujet("joueur@test.fr");
        when(jwtService.extractRoles("t")).thenReturn(List.of("ROLE_USER"));

        appeler("Bearer t");

        assertEquals("joueur@test.fr",
                SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
