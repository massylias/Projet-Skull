package fr.info.orleans.projetinfo.ladder.config;

import fr.info.orleans.projetinfo.ladder.dtos.GameResultDTO;
import fr.info.orleans.projetinfo.ladder.services.LadderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class LadderDataInitializer implements CommandLineRunner {

    private final LadderService ladderService;

    public LadderDataInitializer(LadderService ladderService) {
        this.ladderService = ladderService;
    }

    @Override
    public void run(String... args) {
        if (!ladderService.getLeaderboard().isEmpty()) {
            return;
        }

        List<GameResultDTO> seed = List.of(
                new GameResultDTO(101L, 1L, 2, 3, true,  LocalDateTime.of(2026, 12, 15, 18, 30)),
                new GameResultDTO(101L, 2L, 1, 2, false, LocalDateTime.of(2026, 12, 15, 18, 30)),
                new GameResultDTO(101L, 3L, 0, 1, false, LocalDateTime.of(2026, 12, 15, 18, 30)),

                new GameResultDTO(102L, 2L, 2, 4, true,  LocalDateTime.of(2026, 12, 16, 20, 10)),
                new GameResultDTO(102L, 1L, 1, 2, false, LocalDateTime.of(2026, 12, 16, 20, 10)),
                new GameResultDTO(102L, 4L, 0, 0, false, LocalDateTime.of(2026, 12, 16, 20, 10)),

                new GameResultDTO(103L, 1L, 2, 3, true,  LocalDateTime.of(2026, 12, 17, 19, 15)),
                new GameResultDTO(103L, 3L, 1, 2, false, LocalDateTime.of(2026, 12, 17, 19, 15)),
                new GameResultDTO(103L, 4L, 0, 1, false, LocalDateTime.of(2026, 12, 17, 19, 15))
        );

        seed.forEach(ladderService::recordGameResult);
    }
}