package fr.mediatheque;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Règles métier des prêts. */
public final class Regles {

    public static final int DUREE_PRET_JOURS = 21;
    public static final int DUREE_PRET_LONGUE_JOURS = 60;

    /** Forfait d'un prêt longue durée, en euros. Le prêt standard est gratuit. */
    public static final BigDecimal PRIX_PRET_LONGUE_DUREE = new BigDecimal("2.00");

    private Regles() {
    }

    public static int dureePretJours(Pret pret) {
        return pret.isLongueDuree() ? DUREE_PRET_LONGUE_JOURS : DUREE_PRET_JOURS;
    }

    public static LocalDate dateRetourPrevue(Pret pret) {
        return pret.getDateEmprunt().plusDays(dureePretJours(pret));
    }

    /**
     * Prix d'un prêt : gratuit en standard, forfait pour un prêt longue durée.
     * Un retard n'entraîne jamais de frais, quel que soit le type de prêt.
     */
    public static BigDecimal prixPret(Pret pret) {
        return pret.isLongueDuree() ? PRIX_PRET_LONGUE_DUREE : BigDecimal.ZERO;
    }

    public static BigDecimal recettePrets(List<Pret> prets) {
        BigDecimal total = BigDecimal.ZERO;
        for (Pret pret : prets) {
            total = total.add(prixPret(pret));
        }
        return total;
    }

    public static List<Pret> pretsLongueDuree(List<Pret> prets) {
        List<Pret> resultat = new ArrayList<>();
        for (Pret pret : prets) {
            if (pret.isLongueDuree()) {
                resultat.add(pret);
            }
        }
        return resultat;
    }

    /**
     * Nombre de jours de retard d'un prêt.
     * Si le prêt est rendu, on compare la date de retour effective à la date prévue ;
     * sinon on compare la date du jour. Jamais négatif : un prêt rendu en avance ou
     * pas encore échu vaut 0. L'échéance dépend du type de prêt (voir {@link #dureePretJours}) ;
     * un prêt longue durée peut donc être en retard, mais sans frais.
     */
    public static long joursRetard(Pret pret, LocalDate aujourdHui) {
        LocalDate reference = pret.isRendu() ? pret.getDateRetourEffective() : aujourdHui;
        return Math.max(0, ChronoUnit.DAYS.between(dateRetourPrevue(pret), reference));
    }

    public static boolean estEnRetard(Pret pret, LocalDate aujourdHui) {
        return joursRetard(pret, aujourdHui) > 0;
    }

    public static List<Pret> pretsEnCours(List<Pret> prets) {
        List<Pret> resultat = new ArrayList<>();
        for (Pret pret : prets) {
            if (!pret.isRendu()) {
                resultat.add(pret);
            }
        }
        return resultat;
    }

    public static List<Pret> pretsEnRetard(List<Pret> prets, LocalDate aujourdHui) {
        List<Pret> resultat = new ArrayList<>();
        for (Pret pret : pretsEnCours(prets)) {
            if (estEnRetard(pret, aujourdHui)) {
                resultat.add(pret);
            }
        }
        return resultat;
    }

    /**
     * Lit prets.csv et renvoie, pour chaque prêt non rendu, son nombre de jours de retard
     * à la date donnée (0 si le prêt n'est pas encore échu). Clé : identifiant du prêt.
     */
    public static Map<String, Long> retardsPretsEnCours(Stockage stockage, LocalDate aujourdHui) throws IOException {
        Map<String, Long> retards = new LinkedHashMap<>();
        for (Pret pret : pretsEnCours(stockage.chargerPrets())) {
            retards.put(pret.getId(), joursRetard(pret, aujourdHui));
        }
        return retards;
    }
}
