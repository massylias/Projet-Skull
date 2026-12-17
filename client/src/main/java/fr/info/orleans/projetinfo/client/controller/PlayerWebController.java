package fr.info.orleans.projetinfo.client.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Controller
public class PlayerWebController {

    private final RestClient restClient;

    public PlayerWebController(@Value("${services.player.url}") String playerServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(playerServiceUrl)
                .build();
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        try {
            Map<?, ?> response = restClient.post()
                    .uri("/api/players/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("email", email, "password", password))
                    .retrieve()
                    .body(Map.class);

            if (response != null && response.containsKey("token")) {
                session.setAttribute("token", response.get("token"));
                session.setAttribute("email", email);
                if (response.get("player") instanceof Map<?, ?> player && player.get("id") instanceof Number idNum) {
                    session.setAttribute("playerId", idNum.longValue());
                }
                return "redirect:/profil";
            }
            model.addAttribute("error", "Identifiants invalides.");
            return "login";
        } catch (Exception e) {
            model.addAttribute("error", "Erreur de connexion : " + e.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email,
                           @RequestParam String password,
                           Model model) {
        try {
            restClient.post()
                    .uri("/api/players/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("email", email, "password", password))
                    .retrieve()
                    .toBodilessEntity();

            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", "Erreur d'inscription : " + e.getMessage());
            return "register";
        }
    }

    @GetMapping("/profil")
    public String profil(HttpSession session, Model model) {
        String token = (String) session.getAttribute("token");
        if (token == null) {
            return "redirect:/login";
        }

        try {
            Map<?, ?> player = restClient.get()
                    .uri("/api/players/me")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(Map.class);
            model.addAttribute("player", player);
            if (player != null && player.get("id") instanceof Number idNum) {
                session.setAttribute("playerId", idNum.longValue());
            }
        } catch (Exception e) {
            model.addAttribute("error", "Impossible de charger le profil : " + e.getMessage());
        }
        return "profil";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}