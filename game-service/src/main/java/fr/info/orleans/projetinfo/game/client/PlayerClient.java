
package fr.info.orleans.projetinfo.game.client;

import fr.info.orleans.projetinfo.game.dtos.PlayerIdentityDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.boot.web.client.RestTemplateBuilder;

@Component
public class PlayerClient {

    private final RestTemplate restTemplate;

    @Value("${player.service.url}")
    private String playerServiceUrl;

    public PlayerClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    public PlayerIdentityDTO getCurrentPlayer(String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            return restTemplate.exchange(
                    playerServiceUrl + "/api/players/me",
                    HttpMethod.GET,
                    request,
                    PlayerIdentityDTO.class
            ).getBody();

        } catch (RestClientException e) {
            throw new IllegalStateException(
                    "Impossible de récupérer le joueur connecté auprès de PlayerService",
                    e
            );
        }
    }
}
