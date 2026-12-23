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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class GameWebController {

    private final RestClient gameClient;
    private final RestClient playerClient;

    public GameWebController(@Value("${services.game.url}") String gameServiceUrl,
                             @Value("${services.player.url}") String playerServiceUrl) {
        this.gameClient = RestClient.builder().baseUrl(gameServiceUrl).build();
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

    @GetMapping("/lobby")
    public String lobby(HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        model.addAttribute("email", session.getAttribute("email"));
        model.addAttribute("playerId", getCurrentPlayerId(session));

        if (bearer == null) {
            model.addAttribute("error", "Connectez-vous pour consulter le lobby et rejoindre une partie.");
            model.addAttribute("games", Collections.emptyList());
            return "lobby";
        }

        try {
            List<?> games = gameClient.get()
                    .uri("/api/games")
                    .header("Authorization", bearer)
                    .retrieve()
                    .body(List.class);
            model.addAttribute("games", games != null ? games : Collections.emptyList());
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de charger les parties : " + e.getMessage());
            model.addAttribute("games", Collections.emptyList());
        }
        return "lobby";
    }

    @PostMapping("/lobby/create")
    public String createGame(@RequestParam int nbJoueurs,
                             @RequestParam int nbIa,
                             HttpSession session,
                             Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            Long idCreateur = getCurrentPlayerId(session);
            Map<?, ?> created = gameClient.post()
                    .uri("/api/games?idCreateur={idCreateur}", idCreateur)
                    .header("Authorization", bearer)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("nbJoueurs", nbJoueurs, "nbIa", nbIa))
                    .retrieve()
                    .body(Map.class);
            if (created != null && created.get("id") != null) {
                return "redirect:/partie/" + created.get("id");
            }
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la création : " + e.getMessage());
        }
        return lobby(session, model);
    }

    @PostMapping("/lobby/join/{id}")
    public String joinGame(@PathVariable Long id,
                           @RequestParam(required = false) String motifFleur,
                           @RequestParam(required = false) String motifCrane,
                           HttpSession session,
                           Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) {
            return "redirect:/login";
        }
        try {
            Long idJoueur = getCurrentPlayerId(session);
            Map<String, Object> body = new HashMap<>();
            if (motifFleur != null && !motifFleur.isBlank()) {
                body.put("motifFleur", motifFleur);
            }
            if (motifCrane != null && !motifCrane.isBlank()) {
                body.put("motifCrane", motifCrane);
            }
            gameClient.post()
                    .uri("/api/games/{id}/join?idJoueur={idJoueur}", id, idJoueur)
                    .header("Authorization", bearer)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
            return "redirect:/partie/" + id;
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de rejoindre la partie : " + e.getMessage());
            return lobby(session, model);
        }
    }

    @GetMapping("/partie/{id}")
    public String partie(@PathVariable Long id, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueur = getCurrentPlayerId(session);
        model.addAttribute("gameId", id);
        model.addAttribute("playerId", idJoueur);
        model.addAttribute("email", session.getAttribute("email"));

        if (bearer == null) {
            model.addAttribute("error", "Connectez-vous pour accéder à cette partie.");
            return "partie";
        }

        try {
            Map<?, ?> gameState = (idJoueur != null)
                    ? gameClient.get()
                    .uri("/api/games/{id}?idJoueur={idJoueur}", id, idJoueur)
                    .header("Authorization", bearer)
                    .retrieve()
                    .body(Map.class)
                    : gameClient.get()
                    .uri("/api/games/{id}", id)
                    .header("Authorization", bearer)
                    .retrieve()
                    .body(Map.class);
            model.addAttribute("game", gameState);
        } catch (Exception e) {
            model.addAttribute("error", "Partie introuvable : " + e.getMessage());
        }
        return "partie";
    }

    @PostMapping("/partie/{id}/start")
    public String startGame(@PathVariable Long id, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        if (bearer == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/start", id)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            model.addAttribute("error", "Erreur au démarrage : " + e.getMessage());
            return partie(id, session, model);
        }
        return "redirect:/partie/" + id;
    }

    @PostMapping("/partie/{id}/play-tuile")
    public String playTuile(@PathVariable Long id,
                            @RequestParam String typeTuile,
                            HttpSession session,
                            Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueur = getCurrentPlayerId(session);
        if (bearer == null || idJoueur == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/play-tuile?idJoueur={idJoueur}&typeTuile={typeTuile}", id, idJoueur, typeTuile)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            model.addAttribute("error", "Action impossible : " + e.getMessage());
            return partie(id, session, model);
        }
        return "redirect:/partie/" + id;
    }

    @PostMapping("/partie/{id}/bid")
    public String bid(@PathVariable Long id,
                      @RequestParam int montant,
                      HttpSession session,
                      Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueur = getCurrentPlayerId(session);
        if (bearer == null || idJoueur == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/bid?idJoueur={idJoueur}&montant={montant}", id, idJoueur, montant)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            model.addAttribute("error", "Enchère invalide : " + e.getMessage());
            return partie(id, session, model);
        }
        return "redirect:/partie/" + id;
    }

    @PostMapping("/partie/{id}/se-retirer")
    public String seRetirer(@PathVariable Long id, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueur = getCurrentPlayerId(session);
        if (bearer == null || idJoueur == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/se-retirer?idJoueur={idJoueur}", id, idJoueur)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            model.addAttribute("error", "Retrait impossible : " + e.getMessage());
            return partie(id, session, model);
        }
        return "redirect:/partie/" + id;
    }

    @PostMapping("/partie/{id}/defi")
    public String defi(@PathVariable Long id,
                       @RequestParam int nombreTuiles,
                       HttpSession session,
                       Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueur = getCurrentPlayerId(session);
        if (bearer == null || idJoueur == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/defi?idJoueur={idJoueur}&nombreTuiles={nombreTuiles}", id, idJoueur, nombreTuiles)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            model.addAttribute("error", "Défi impossible : " + e.getMessage());
            return partie(id, session, model);
        }
        return "redirect:/partie/" + id;
    }

    @PostMapping("/partie/{id}/leave")
    public String leave(@PathVariable Long id, HttpSession session, Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueur = getCurrentPlayerId(session);
        if (bearer == null || idJoueur == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/leave?idJoueur={idJoueur}", id, idJoueur)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
            return "redirect:/lobby";
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de quitter : " + e.getMessage());
            return partie(id, session, model);
        }
    }

    @PostMapping("/partie/{id}/report")
    public String report(@PathVariable Long id,
                         @RequestParam Long idJoueurSignale,
                         @RequestParam String raison,
                         HttpSession session,
                         Model model) {
        String bearer = resolveBearerToken(session);
        Long idJoueurSignaleur = getCurrentPlayerId(session);
        if (bearer == null || idJoueurSignaleur == null) return "redirect:/login";
        try {
            gameClient.post()
                    .uri("/api/games/{id}/report?idJoueurSignaleur={sig}&idJoueurSignale={cible}&raison={raison}",
                            id, idJoueurSignaleur, idJoueurSignale, raison)
                    .header("Authorization", bearer)
                    .retrieve()
                    .toBodilessEntity();
            model.addAttribute("success", "Signalement envoyé.");
        } catch (Exception e) {
            model.addAttribute("error", "Erreur signalement : " + e.getMessage());
        }
        return partie(id, session, model);
    }
}