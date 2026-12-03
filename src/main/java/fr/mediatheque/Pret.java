package fr.mediatheque;

import java.time.LocalDate;
import java.util.Objects;

public class Pret {

    private final String id;
    private final String isbn;
    private final String abonne;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetourEffective;
    private final TypePret type;

    /** Prêt standard. */
    public Pret(String id, String isbn, String abonne, LocalDate dateEmprunt, LocalDate dateRetourEffective) {
        this(id, isbn, abonne, dateEmprunt, dateRetourEffective, TypePret.STANDARD);
    }

    public Pret(String id, String isbn, String abonne, LocalDate dateEmprunt, LocalDate dateRetourEffective,
                TypePret type) {
        this.id = id;
        this.isbn = isbn;
        this.abonne = abonne;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourEffective = dateRetourEffective;
        this.type = Objects.requireNonNull(type, "type de prêt obligatoire");
    }

    public String getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAbonne() {
        return abonne;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    /** Date de retour effective, ou {@code null} si le livre n'est pas encore rendu. */
    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    public boolean isRendu() {
        return dateRetourEffective != null;
    }

    public TypePret getType() {
        return type;
    }

    public boolean isLongueDuree() {
        return type == TypePret.LONGUE_DUREE;
    }
}
