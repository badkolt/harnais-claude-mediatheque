package fr.mediatheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class ReglesTest {

    private static final LocalDate AUJOURD_HUI = LocalDate.of(2026, 11, 24);

    private static Pret pret(String id, LocalDate emprunt, LocalDate retour) {
        return new Pret(id, "isbn", "A1", emprunt, retour);
    }

    @Test
    void dateRetourPrevueTroisSemainesApresEmprunt() {
        Pret p = pret("P1", LocalDate.of(2026, 11, 1), null);
        assertEquals(LocalDate.of(2026, 11, 22), Regles.dateRetourPrevue(p));
    }

    @Test
    void pretEnCoursEnRetard() {
        Pret p = pret("P1", LocalDate.of(2026, 10, 15), null);
        assertEquals(19, Regles.joursRetard(p, AUJOURD_HUI));
    }

    @Test
    void pretRenduEnRetard() {
        Pret p = pret("P1", LocalDate.of(2026, 10, 5), LocalDate.of(2026, 11, 2));
        assertEquals(7, Regles.joursRetard(p, AUJOURD_HUI));
    }

    @Test
    void pretRenduEnAvanceNaPasDeRetard() {
        Pret p = pret("P1", LocalDate.of(2026, 10, 2), LocalDate.of(2026, 10, 20));
        assertEquals(0, Regles.joursRetard(p, AUJOURD_HUI));
    }

    @Test
    void pretPasEncoreEchuNestPasEnRetard() {
        Pret p = pret("P1", LocalDate.of(2026, 11, 10), null);
        assertFalse(Regles.estEnRetard(p, AUJOURD_HUI));
    }

    @Test
    void retourLeJourDeLEcheanceNestPasUnRetard() {
        Pret p = pret("P1", LocalDate.of(2026, 11, 3), null);
        assertFalse(Regles.estEnRetard(p, AUJOURD_HUI));
    }

    @Test
    void pretsEnRetardIgnoreLesPretsRendus() {
        List<Pret> prets = List.of(
                pret("P1", LocalDate.of(2026, 10, 15), null),
                pret("P2", LocalDate.of(2026, 10, 5), LocalDate.of(2026, 11, 2)),
                pret("P3", LocalDate.of(2026, 11, 20), null));
        List<Pret> enRetard = Regles.pretsEnRetard(prets, AUJOURD_HUI);
        assertEquals(1, enRetard.size());
        assertEquals("P1", enRetard.get(0).getId());
    }
}
