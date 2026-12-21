package fr.info.orleans.projetinfo.game.client;

import fr.info.orleans.projetinfo.game.dtos.GameResultDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LadderClient {

    private final RestTemplate restTemplate;
    private final String ladderServiceUrl;

    public LadderClient(@Value("${ladder.service.url}") String ladderServiceUrl) {
        this.restTemplate = new RestTemplate();
        this.ladderServiceUrl = ladderServiceUrl;
    }

    public void recordGameResult(GameResultDTO resultDTO, String jwtToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        //Verifivation des tokens jwt entre services, à retirer si besoin pour test les fonctionnalité sans la securité
        if (jwtToken != null && !jwtToken.isBlank()) {
            headers.set("Authorization", jwtToken.startsWith("Bearer ") ? jwtToken : "Bearer " + jwtToken);
        }

        HttpEntity<GameResultDTO> request = new HttpEntity<>(resultDTO, headers);
        restTemplate.postForEntity(ladderServiceUrl + "/api/ladder/record", request, Void.class);
    }
}