package fr.mediatheque;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lecture des données de la médiathèque depuis des fichiers CSV. */
public class Stockage {

    public static final String FORMAT_DATE = "dd/MM/yyyy";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern(FORMAT_DATE);
    private static final String SEPARATEUR = ";";

    private final File dossier;

    public Stockage() {
        this(new File("data"));
    }

    public Stockage(File dossier) {
        this.dossier = dossier;
    }

    private File fichier(String nom) {
        return new File(dossier, nom);
    }

    private List<String[]> lireCsv(File fichier) throws IOException {
        if (!fichier.exists()) {
            throw new FileNotFoundException("Fichier introuvable : " + fichier.getName());
        }
        List<String[]> lignes = new ArrayList<>();
        BufferedReader lecteur = new BufferedReader(
                new InputStreamReader(new FileInputStream(fichier), StandardCharsets.UTF_8));
        try {
            String ligne = lecteur.readLine(); // en-tête
            while ((ligne = lecteur.readLine()) != null) {
                if (!ligne.isBlank()) {
                    lignes.add(ligne.split(SEPARATEUR, -1));
                }
            }
        } finally {
            lecteur.close();
        }
        return lignes;
    }

    static LocalDate lireDate(String texte) {
        String valeur = texte.trim();
        if (valeur.isEmpty()) {
            return null;
        }
        return LocalDate.parse(valeur, FORMAT);
    }

    public Map<String, Livre> chargerLivres() throws IOException {
        Map<String, Livre> livres = new LinkedHashMap<>();
        for (String[] l : lireCsv(fichier("livres.csv"))) {
            livres.put(l[0], new Livre(l[0], l[1], l[2], Integer.parseInt(l[3])));
        }
        return livres;
    }

    public Map<String, Abonne> chargerAbonnes() throws IOException {
        Map<String, Abonne> abonnes = new LinkedHashMap<>();
        for (String[] l : lireCsv(fichier("abonnes.csv"))) {
            abonnes.put(l[0], new Abonne(l[0], l[1], l[2]));
        }
        return abonnes;
    }

    public List<Pret> chargerPrets() throws IOException {
        List<Pret> prets = new ArrayList<>();
        for (String[] l : lireCsv(fichier("prets.csv"))) {
            TypePret type = l.length > 5 ? TypePret.depuisCsv(l[5]) : TypePret.STANDARD;
            prets.add(new Pret(l[0], l[1], l[2], lireDate(l[3]), lireDate(l[4]), type));
        }
        return prets;
    }

    public List<String> listerFichiersDonnees() {
        List<String> noms = new ArrayList<>();
        File[] fichiers = dossier.listFiles();
        if (fichiers != null) {
            for (File f : fichiers) {
                String nom = f.getName();
                if (nom.endsWith(".csv")) {
                    noms.add(nom.substring(0, nom.length() - ".csv".length()));
                }
            }
        }
        Collections.sort(noms);
        return noms;
    }
}
