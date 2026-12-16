package fr.info.orleans.projetinfo.market.controller;

import fr.info.orleans.projetinfo.market.dtos.AchatRequest;
import fr.info.orleans.projetinfo.market.dtos.ApparenceDTO;
import fr.info.orleans.projetinfo.market.dtos.TransactionDTO;
import fr.info.orleans.projetinfo.market.services.MarketService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}