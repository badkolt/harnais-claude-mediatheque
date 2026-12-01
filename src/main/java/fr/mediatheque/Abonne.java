package fr.mediatheque;

public class Abonne {

    private final String id;
    private final String nom;
    private final String type;

    public Abonne(String id, String nom, String type) {
        this.id = id;
        this.nom = nom;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getType() {
        return type;
    }

    public boolean isPremium() {
        return "premium".equals(type);
    }
}
