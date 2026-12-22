package fr.info.orleans.projetinfo.market.config;

import fr.info.orleans.projetinfo.market.model.Apparence;
import fr.info.orleans.projetinfo.market.repository.ApparenceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ApparenceRepository apparenceRepository;

    public DataInitializer(ApparenceRepository apparenceRepository) {
        this.apparenceRepository = apparenceRepository;
    }

    @Override
    public void run(String... args) {
        if (apparenceRepository.count() > 0) {
            return;
        }

        apparenceRepository.saveAll(List.of(
                new Apparence("Día de los Muertos", 5.0, "/images/apparences/dia-de-los-muertos.png",
                        "Crânes et fleurs inspirés de la fête mexicaine des morts."),
                new Apparence("Sakura", 8.0, "/images/apparences/sakura.png",
                        "Fleurs de cerisier japonaises et crânes stylisés."),
                new Apparence("Lotus", 10.0, "/images/apparences/lotus.png",
                        "Motifs de lotus inspirés de l'Inde."),
                new Apparence("Batik", 12.0, "/images/apparences/batik.png",
                        "Motifs textiles traditionnels d'Indonésie."),
                new Apparence("Kente", 15.0, "/images/apparences/kente.png",
                        "Motifs géométriques inspirés du tissu kente d'Afrique de l'Ouest.")
        ));
    }
}
