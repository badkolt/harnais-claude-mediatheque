package fr.mediatheque;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Génération de rapports CSV. */
public final class Rapports {

    private Rapports() {
    }

    /** Écrit la liste des prêts en retard dans un fichier CSV et renvoie ce fichier. */
    public static File exporterRetards(List<Pret> prets, Map<String, Livre> livres, Map<String, Abonne> abonnes,
                                       LocalDate aujourdHui, File dossierSortie) throws IOException {
        if (!dossierSortie.isDirectory()) {
            dossierSortie.mkdirs();
        }
        String nomFichier = "retards_" + aujourdHui.format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";
        File fichier = new File(dossierSortie, nomFichier);

        PrintWriter ecrivain = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8));
        try {
            ecrivain.println("pret;titre;abonne;jours_retard");
            for (Pret pret : Regles.pretsEnRetard(prets, aujourdHui)) {
                ecrivain.println(String.join(";",
                        pret.getId(),
                        livres.get(pret.getIsbn()).getTitre(),
                        abonnes.get(pret.getAbonne()).getNom(),
                        String.valueOf(Regles.joursRetard(pret, aujourdHui))));
            }
        } finally {
            ecrivain.close();
        }
        return fichier;
    }

    public static long tailleRapport(File fichier) {
        if (!fichier.exists()) {
            return 0;
        }
        return fichier.length();
    }
}
