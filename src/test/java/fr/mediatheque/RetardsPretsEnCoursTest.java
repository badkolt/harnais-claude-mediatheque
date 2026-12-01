package fr.mediatheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** Tests sur le vrai fichier data/prets.csv, au 24/11/2026. */
class RetardsPretsEnCoursTest {

    private static final LocalDate AUJOURD_HUI = LocalDate.of(2026, 11, 24);

    private Map<String, Long> retards() throws IOException {
        return Regles.retardsPretsEnCours(new Stockage(), AUJOURD_HUI);
    }

    @Test
    void renvoieTousLesPretsNonRendusEtSeulementEux() throws IOException {
        Map<String, Long> attendu = Map.of(
                "P003", 19L, // emprunté le 15/10, échéance 05/11
                "P004", 14L, // 20/10 -> 10/11
                "P005", 9L,  // 25/10 -> 15/11
                "P006", 2L,  // 01/11 -> 22/11
                "P007", 0L,  // 03/11 -> 24/11 : échéance le jour même
                "P008", 0L,  // pas encore échu
                "P010", 0L,
                "P012", 0L);
        assertEquals(attendu, retards());
    }

    @Test
    void ignoreLesPretsRendus() throws IOException {
        Map<String, Long> retards = retards();
        assertFalse(retards.containsKey("P001"));
        assertFalse(retards.containsKey("P002")); // rendu en retard, mais rendu
    }

    @Test
    void pretPasEncoreEchuVautZeroEtPasUnNombreNegatif() throws IOException {
        assertEquals(0L, retards().get("P012")); // échéance au 11/12
    }
}
