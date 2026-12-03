package fr.mediatheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class ReglesTest {

    private static final LocalDate AUJOURD_HUI = LocalDate.of(2026, 11, 24);

    private static Pret pret(String id, LocalDate emprunt, LocalDate retour) {
        return new Pret(id, "isbn", "A1", emprunt, retour);
    }

    private static Pret pretLongue(String id, LocalDate emprunt, LocalDate retour) {
        return new Pret(id, "isbn", "A1", emprunt, retour, TypePret.LONGUE_DUREE);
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

    @Test
    void dateRetourPrevueLongueDureeSoixanteJours() {
        Pret p = pretLongue("P1", LocalDate.of(2026, 11, 1), null);
        assertEquals(LocalDate.of(2026, 12, 31), Regles.dateRetourPrevue(p));
    }

    @Test
    void pretLongueDureeNestPasEnRetardLaOuUnStandardLeSerait() {
        LocalDate emprunt = LocalDate.of(2026, 10, 15);
        assertEquals(19, Regles.joursRetard(pret("P1", emprunt, null), AUJOURD_HUI));
        assertFalse(Regles.estEnRetard(pretLongue("P2", emprunt, null), AUJOURD_HUI));
    }

    @Test
    void pretLongueDureeDepasseEstEnRetardSansFrais() {
        Pret p = pretLongue("P1", LocalDate.of(2026, 9, 1), null); // échéance le 31/10
        assertTrue(Regles.estEnRetard(p, AUJOURD_HUI));
        assertEquals(24, Regles.joursRetard(p, AUJOURD_HUI));
        assertEquals(new BigDecimal("2.00"), Regles.prixPret(p)); // forfait seul, pas de pénalité
    }

    @Test
    void prixPretStandardGratuitEtLongueDureeAuForfait() {
        assertEquals(BigDecimal.ZERO, Regles.prixPret(pret("P1", AUJOURD_HUI, null)));
        assertEquals(new BigDecimal("2.00"), Regles.prixPret(pretLongue("P2", AUJOURD_HUI, null)));
    }

    @Test
    void recetteEtComptageSurUneListeMixte() {
        List<Pret> prets = List.of(
                pret("P1", AUJOURD_HUI, null),
                pretLongue("P2", AUJOURD_HUI, null),
                pretLongue("P3", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1)));
        assertEquals(new BigDecimal("4.00"), Regles.recettePrets(prets));
        assertEquals(2, Regles.pretsLongueDuree(prets).size());
    }
}
