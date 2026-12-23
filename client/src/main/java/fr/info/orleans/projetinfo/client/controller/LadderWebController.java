package fr.info.orleans.projetinfo.client.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class LadderWebController {

    private final RestClient ladderClient;
    private final RestClient playerClient;
    private final RestClient gameClient;

    public LadderWebController(@Value("${services.ladder.url}") String ladderServiceUrl,
                               @Value("${services.player.url}") String playerServiceUrl,
                               @Value("${services.game.url}") String gameServiceUrl) {
        this.ladderClient = RestClient.builder().baseUrl(ladderServiceUrl).build();
        this.playerClient = RestClient.builder().baseUrl(playerServiceUrl).build();
        this.gameClient = RestClient.builder().baseUrl(gameServiceUrl).build();
    }

    private String resolveBearerToken(HttpSession session) {
        Object token = session.getAttribute("token");
        if (token instanceof String jwt && !jwt.isBlank()) {
            return jwt.startsWith("Bearer ") ? jwt : "Bearer " + jwt;
        }
        return null;
    }

    private Long resolvePlayerId(Long requestedId, HttpSession session) {
        if (requestedId != null) {
            return requestedId;
        }
        Object cachedId = session.getAttribute("playerId");
        if (cachedId instanceof Number num) {
            return num.longValue();
        }
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return null;
        }
        Map<?, ?> me = playerClient.get()
                .uri("/api/players/me")
                .header("Authorization", bearer)
                .retrieve()
                .body(Map.class);
        if (me != null && me.get("id") instanceof Number idNum) {
            Long id = idNum.longValue();
            session.setAttribute("playerId", id);
            return id;
        }
        return null;
    }

    @GetMapping("/ladder")
    public String ladder(HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        model.addAttribute("email", session.getAttribute("email"));

        if (bearer == null) {
            model.addAttribute("error", "Connectez-vous pour consulter le classement.");
            model.addAttribute("ranking", Collections.emptyList());
            return "ladder";
        }

        try {
            List<?> ranking = ladderClient.get()
                    .uri("/api/ladder")
                    .header("Authorization", bearer)
                    .retrieve()
                    .body(List.class);
            model.addAttribute("ranking", ranking != null ? ranking : Collections.emptyList());
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de charger le classement : " + e.getMessage());
            model.addAttribute("ranking", Collections.emptyList());
        }
        return "ladder";
    }

    @GetMapping("/history")
    public String history(@RequestParam(required = false) Long playerId,
                          HttpSession session,
                          Model model) {
        Long targetId = resolvePlayerId(playerId, session);
        model.addAttribute("targetPlayerId", targetId);
        model.addAttribute("email", session.getAttribute("email"));

        if (targetId == null) {
            model.addAttribute("error", "Connectez-vous ou saisissez un ID joueur pour consulter l'historique.");
            model.addAttribute("history", Collections.emptyList());
            return "history";
        }

        String bearer = resolveBearerToken(session);
        try {
            var req = ladderClient.get().uri("/api/ladder/history/{playerId}", targetId);
            if (bearer != null) {
                req = req.header("Authorization", bearer);
            }
            List<?> hist = req.retrieve().body(List.class);
            model.addAttribute("history", hist != null ? hist : Collections.emptyList());
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de charger l'historique : " + e.getMessage());
            model.addAttribute("history", Collections.emptyList());
        }
        return "history";
    }

    @PostMapping("/history/report")
    public String reportFromHistory(@RequestParam Long idPartie,
                                    @RequestParam Long idJoueurSignale,
                                    @RequestParam String raison,
                                    @RequestParam(required = false) Long targetPlayerId,
                                    HttpSession session,
                                    Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueurSignaleur = resolvePlayerId(null, session);
        if (bearer == null || idJoueurSignaleur == null) {
            return "redirect:/login";
        }
        try {
            gameClient.post()
                    .uri("/api/games/{id}/report?idJoueurSignaleur={sig}&idJoueurSignale={cible}&raison={raison}",
                            idPartie, idJoueurSignaleur, idJoueurSignale, raison)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
            model.addAttribute("success", "Signalement envoyé pour la partie #" + idPartie + ".");
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors du signalement : " + e.getMessage());
        }
        return history(targetPlayerId, session, model);
    }

    @PostMapping("/history/delete")
    public String deleteHistory(@RequestParam Long playerId,
                                HttpSession session,
                                Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            ladderClient.delete()
                    .uri("/api/ladder/history/{playerId}", playerId)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
            model.addAttribute("success", "Historique du joueur #" + playerId + " supprimé.");
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de supprimer l'historique (droits ADMIN requis) : " + e.getMessage());
        }
        return history(playerId, session, model);
    }
}