package fr.mediatheque;

import java.util.Locale;

/** Type d'un prêt : standard (gratuit, 21 jours) ou longue durée (forfait, 60 jours). */
public enum TypePret {
    STANDARD,
    LONGUE_DUREE;

    /**
     * Lit la colonne {@code type} de prets.csv.
     * Vide ou {@code standard} donne {@link #STANDARD}, {@code longue} donne {@link #LONGUE_DUREE}
     * (casse ignorée).
     */
    static TypePret depuisCsv(String texte) {
        String valeur = texte.trim().toLowerCase(Locale.ROOT);
        return switch (valeur) {
            case "", "standard" -> STANDARD;
            case "longue" -> LONGUE_DUREE;
            default -> throw new IllegalArgumentException("Type de prêt inconnu : " + valeur);
        };
    }
}
