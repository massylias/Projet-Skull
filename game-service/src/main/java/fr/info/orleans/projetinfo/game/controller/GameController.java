
package fr.info.orleans.projetinfo.game.controller;

import fr.info.orleans.projetinfo.game.client.PlayerClient;
import fr.info.orleans.projetinfo.game.dtos.*;
import fr.info.orleans.projetinfo.game.model.TypeTuile;
import fr.info.orleans.projetinfo.game.services.GameService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;
    private final PlayerClient playerClient;

    public GameController(
            GameService gameService,
            PlayerClient playerClient
    ) {
        this.gameService = gameService;
        this.playerClient = playerClient;
    }

    // Récupérer le joueur connecté
    private Long getCurrentPlayerId(String authorization) {
        PlayerIdentityDTO player =
                playerClient.getCurrentPlayer(authorization);

        if (player == null || player.id() == null) {
            throw new IllegalStateException(
                    "Impossible d'identifier le joueur connecté"
            );
        }

        return player.id();
    }

    // Créer une partie
    @PostMapping
    public ResponseEntity<GameDTO> createGame(
            @Valid @RequestBody CreateGameRequest request,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idCreateur = getCurrentPlayerId(authorization);

        return ResponseEntity.ok(
                gameService.createGame(request, idCreateur)
        );
    }

    // Lister les parties ouvertes
    @GetMapping
    public ResponseEntity<List<GameDTO>> getGames() {
        return ResponseEntity.ok(gameService.getGames());
    }

    // Consulter l'état d'une partie
    @GetMapping("/{id}")
    public ResponseEntity<GameStateDTO> getGameState(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        return ResponseEntity.ok(
                gameService.getGameState(id, idJoueur)
        );
    }

    // Rejoindre une partie
    @PostMapping("/{id}/join")
    public ResponseEntity<Void> joinGame(
            @PathVariable Long id,
            @RequestBody JoinGameRequest request,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.joinGame(id, idJoueur, request);

        return ResponseEntity.ok().build();
    }

    // Quitter une partie
    @PostMapping("/{id}/leave")
    public ResponseEntity<Void> leaveGame(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.leaveGame(id, idJoueur);

        return ResponseEntity.ok().build();
    }

    // Démarrer une partie
    @PostMapping("/{id}/start")
    public ResponseEntity<Void> startGame(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.startGame(id, idJoueur);

        return ResponseEntity.ok().build();
    }

    // Poser une tuile
    @PostMapping("/{id}/play-tuile")
    public ResponseEntity<Void> playTuile(
            @PathVariable Long id,
            @RequestParam(required = false) TypeTuile typeTuile,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.playTuile(id, idJoueur, typeTuile);

        return ResponseEntity.ok().build();
    }

    // Lancer une enchère
    @PostMapping("/{id}/bid")
    public ResponseEntity<Void> bid(
            @PathVariable Long id,
            @RequestParam int montant,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.bid(id, idJoueur, montant);

        return ResponseEntity.ok().build();
    }

    // Se retirer d'une enchère
    @PostMapping("/{id}/se-retirer")
    public ResponseEntity<Void> seRetirer(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.seRetirer(id, idJoueur);

        return ResponseEntity.ok().build();
    }

    // Résoudre un défi
    @PostMapping("/{id}/defi")
    public ResponseEntity<Void> resoudreDefi(
            @PathVariable Long id,
            @RequestParam int nombreTuiles,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueur = getCurrentPlayerId(authorization);

        gameService.resoudreDefi(id, idJoueur, nombreTuiles);

        return ResponseEntity.ok().build();
    }

    // Signaler un joueur
    @PostMapping("/{id}/report")
    public ResponseEntity<Void> signalerJoueur(
            @PathVariable Long id,
            @RequestParam Long idJoueurSignale,
            @RequestParam String raison,
            @RequestHeader("Authorization") String authorization
    ) {
        Long idJoueurSignaleur = getCurrentPlayerId(authorization);

        gameService.signalerJoueur(
                id,
                idJoueurSignaleur,
                idJoueurSignale,
                raison
        );

        return ResponseEntity.ok().build();
    }
}
