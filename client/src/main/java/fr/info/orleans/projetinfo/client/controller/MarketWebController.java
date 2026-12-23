package fr.info.orleans.projetinfo.client.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
public class MarketWebController {

    private final RestClient marketClient;
    private final RestClient playerClient;

    public MarketWebController(@Value("${services.market.url}") String marketServiceUrl,
                               @Value("${services.player.url}") String playerServiceUrl) {
        this.marketClient = RestClient.builder().baseUrl(marketServiceUrl).build();
        this.playerClient = RestClient.builder().baseUrl(playerServiceUrl).build();
    }

    private String resolveBearerToken(HttpSession session) {
        Object token = session.getAttribute("token");
        if (token instanceof String jwt && !jwt.isBlank()) {
            return jwt.startsWith("Bearer ") ? jwt : "Bearer " + jwt;
        }
        return null;
    }

    private Long getCurrentPlayerId(HttpSession session) {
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

    @GetMapping("/market")
    public String market(HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        model.addAttribute("email", session.getAttribute("email"));

        if (bearer == null) {
            model.addAttribute("error", "Connectez-vous pour accéder à la boutique.");
            model.addAttribute("items", Collections.emptyList());
            model.addAttribute("ownedItems", Collections.emptyList());
            return "market";
        }

        try {
            List<?> items = marketClient.get()
                    .uri("/api/market/apparences")
                    .header("Authorization", bearer)
                    .retrieve()
                    .body(List.class);
            model.addAttribute("items", items != null ? items : Collections.emptyList());

            Long playerId = getCurrentPlayerId(session);
            if (playerId != null) {
                try {
                    List<?> owned = marketClient.get()
                            .uri("/api/market/mes-apparences?idJoueur={idJoueur}", playerId)
                            .header("Authorization", bearer)
                            .retrieve()
                            .body(List.class);
                    model.addAttribute("ownedItems", owned != null ? owned : Collections.emptyList());
                } catch (Exception ignored) {
                    model.addAttribute("ownedItems", Collections.emptyList());
                }
            } else {
                model.addAttribute("ownedItems", Collections.emptyList());
            }
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de charger la boutique : " + e.getMessage());
            model.addAttribute("items", Collections.emptyList());
            model.addAttribute("ownedItems", Collections.emptyList());
        }
        return "market";
    }

    @PostMapping("/market/initier/{itemId}")
    public String initierAchat(@PathVariable Long itemId, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            Long playerId = getCurrentPlayerId(session);
            Map<?, ?> tx = marketClient.post()
                    .uri("/api/market/acheter/initier?idJoueur={idJoueur}&idApparence={idApparence}", playerId, itemId)
                    .header("Authorization", bearer)
                    .retrieve()
                    .body(Map.class);
            model.addAttribute("transaction", tx);
            model.addAttribute("selectedItemId", itemId);
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de l'initiation de l'achat : " + e.getMessage());
        }
        return market(session, model);
    }

    @PostMapping("/market/acheter")
    public String acheterApparence(@RequestParam Long idApparence,
                                   @RequestParam String reponse,
                                   HttpSession session,
                                   Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            Long playerId = getCurrentPlayerId(session);
            Map<?, ?> tx = marketClient.post()
                    .uri("/api/market/acheter?idJoueur={idJoueur}", playerId)
                    .header("Authorization", bearer)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("idApparence", idApparence, "reponse", reponse))
                    .retrieve()
                    .body(Map.class);
            if (tx != null && "VALIDEE".equals(String.valueOf(tx.get("statut")))) {
                model.addAttribute("success", "Apparence achetée avec succès !");
            } else {
                model.addAttribute("error", "Mauvaise réponse, la transaction a échoué.");
            }
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la validation de l'achat : " + e.getMessage());
        }
        return market(session, model);
    }

    @PostMapping("/market/apparences")
    public String creerApparence(@RequestParam String nom,
                                 @RequestParam Double prix,
                                 @RequestParam String image,
                                 @RequestParam(required = false, defaultValue = "") String description,
                                 HttpSession session,
                                 Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            marketClient.post()
                    .uri("/api/market/apparences")
                    .header("Authorization", bearer)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "nom", nom,
                            "prix", prix,
                            "image", image,
                            "description", description
                    ))
                    .retrieve()
                    .toBodilessEntity();
            model.addAttribute("success", "Apparence créée avec succès.");
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de créer l'apparence (droits ADMIN requis) : " + e.getMessage());
        }
        return market(session, model);
    }

    @PostMapping("/market/apparences/{id}/delete")
    public String supprimerApparence(@PathVariable Long id, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            marketClient.delete()
                    .uri("/api/market/apparences/{id}", id)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
            model.addAttribute("success", "Apparence supprimée du catalogue.");
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de supprimer l'apparence (droits ADMIN requis) : " + e.getMessage());
        }
        return market(session, model);
    }

    @PostMapping("/market/mes-apparences/{id}/retirer")
    public String retirerApparence(@PathVariable Long id, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            Long playerId = getCurrentPlayerId(session);
            marketClient.delete()
                    .uri("/api/market/mes-apparences/{idApparence}?idJoueur={idJoueur}", id, playerId)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
            model.addAttribute("success", "Apparence retirée de votre inventaire.");
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors du retrait de l'apparence : " + e.getMessage());
        }
        return market(session, model);
    }
}