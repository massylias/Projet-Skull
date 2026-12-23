package fr.info.orleans.projetinfo.game.TestClient;


import fr.info.orleans.projetinfo.game.client.PlayerClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class PlayerClientTest {

    private PlayerClient client;
    private MockRestServiceServer serveur;

    @BeforeEach
    void preparer() {
        client = new PlayerClient(new RestTemplateBuilder());
        ReflectionTestUtils.setField(client, "playerServiceUrl", "http://player");
        RestTemplate restTemplate =
                (RestTemplate) ReflectionTestUtils.getField(client, "restTemplate");
        serveur = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void retourneLeJoueur() {
        serveur.expect(requestTo("http://player/api/players/me"))
                .andExpect(header("Authorization", "Bearer abc"))
                .andRespond(withSuccess(
                        "{\"id\":5,\"email\":\"joueur@test.fr\"}",
                        MediaType.APPLICATION_JSON
                ));

        assertEquals(5L, client.getCurrentPlayer("Bearer abc").id());
        serveur.verify();
    }

    @Test
    void erreurDuPlayerService() {
        serveur.expect(requestTo("http://player/api/players/me"))
                .andRespond(withUnauthorizedRequest());

        assertThrows(IllegalStateException.class,
                () -> client.getCurrentPlayer("Bearer abc"));
    }
}
