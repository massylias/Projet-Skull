package fr.info.orleans.projetinfo.market.controller;

import fr.info.orleans.projetinfo.market.dtos.AchatRequest;
import fr.info.orleans.projetinfo.market.dtos.ApparenceDTO;
import fr.info.orleans.projetinfo.market.dtos.TransactionDTO;
import fr.info.orleans.projetinfo.market.services.MarketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market")
public class MarketController {

    private final MarketService marketService;

    public MarketController(MarketService marketService) {
        this.marketService = marketService;
    }


    @GetMapping("/apparences")
    public ResponseEntity<List<ApparenceDTO>> getApparences() {
        return ResponseEntity.ok(marketService.getApparencesDisponibles());
    }


    @PostMapping("/acheter/initier")
    public ResponseEntity<TransactionDTO> initierAchat(@RequestParam Long idJoueur,
                                                       @RequestParam Long idApparence) {
        return ResponseEntity.ok(marketService.initierAchat(idJoueur, idApparence));
    }

    @PostMapping("/acheter")
    public ResponseEntity<TransactionDTO> acheterApparence(@RequestParam Long idJoueur,
                                                           @Valid @RequestBody AchatRequest request) {
        return ResponseEntity.ok(marketService.acheterApparence(idJoueur, request));
    }


    @GetMapping("/mes-apparences")
    public ResponseEntity<List<ApparenceDTO>> getMesApparences(@RequestParam Long idJoueur) {
        return ResponseEntity.ok(marketService.getMesApparences(idJoueur));
    }
    // Créer une apparence (ADMIN)
    @PostMapping("/apparences")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApparenceDTO> creerApparence(@RequestBody @Valid ApparenceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(marketService.creerApparence(dto));
    }

    // Supprimer une apparence du catalogue (ADMIN)
    @DeleteMapping("/apparences/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerApparence(@PathVariable Long id) {
        marketService.supprimerApparence(id);
        return ResponseEntity.noContent().build();
    }

    // Retirer une apparence de son inventaire (USER)
    @DeleteMapping("/mes-apparences/{idApparence}")
    public ResponseEntity<Void> retirerApparence(@RequestParam Long idJoueur,
                                                 @PathVariable Long idApparence) {
        marketService.retirerApparence(idJoueur, idApparence);
        return ResponseEntity.noContent().build();
    }
}