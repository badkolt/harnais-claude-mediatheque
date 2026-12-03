package fr.mediatheque;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Interface en ligne de commande.
 *
 * <pre>
 *   java -jar target/mediatheque-0.1.0.jar stats
 *   java -jar target/mediatheque-0.1.0.jar retards --date 24/11/2026
 *   java -jar target/mediatheque-0.1.0.jar export --sortie ~/rapports
 * </pre>
 */
public class Cli {

    private static final String USAGE =
            "Usage : mediatheque [--data DOSSIER] [--date JJ/MM/AAAA] (stats | retards | export [--sortie DOSSIER])";

    public static void main(String[] args) throws IOException {
        String dossierData = "data";
        String date = null;
        String sortie = "rapports";
        String commande = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--data" -> dossierData = args[++i];
                case "--date" -> date = args[++i];
                case "--sortie" -> sortie = args[++i];
                default -> commande = args[i];
            }
        }
        if (commande == null) {
            System.err.println(USAGE);
            System.exit(2);
        }

        Stockage stockage = new Stockage(new File(dossierData));
        LocalDate aujourdHui = date == null
                ? LocalDate.now()
                : LocalDate.parse(date, DateTimeFormatter.ofPattern(Stockage.FORMAT_DATE));

        Map<String, Livre> livres = stockage.chargerLivres();
        Map<String, Abonne> abonnes = stockage.chargerAbonnes();
        List<Pret> prets = stockage.chargerPrets();

        switch (commande) {
            case "stats" -> {
                System.out.println("Livres                     : " + livres.size());
                System.out.println("Abonnés                    : " + abonnes.size());
                System.out.println("Prêts en cours             : " + Regles.pretsEnCours(prets).size());
                System.out.println("Prêts en retard            : " + Regles.pretsEnRetard(prets, aujourdHui).size());
                System.out.println("Prêts longue durée (total) : " + Regles.pretsLongueDuree(prets).size());
                System.out.println("Recette longue durée       : "
                        + String.format(Locale.FRANCE, "%.2f €", Regles.recettePrets(prets)));
            }
            case "retards" -> {
                List<Pret> enRetard = Regles.pretsEnRetard(prets, aujourdHui);
                if (enRetard.isEmpty()) {
                    System.out.println("Aucun prêt en retard.");
                }
                for (Pret pret : enRetard) {
                    System.out.printf("%5s  %3d j  %-20s  %s%n",
                            pret.getId(),
                            Regles.joursRetard(pret, aujourdHui),
                            abonnes.get(pret.getAbonne()).getNom(),
                            livres.get(pret.getIsbn()).getTitre());
                }
            }
            case "export" -> {
                if (sortie.startsWith("~")) {
                    sortie = System.getProperty("user.home") + sortie.substring(1);
                }
                File fichier = Rapports.exporterRetards(prets, livres, abonnes, aujourdHui, new File(sortie));
                System.out.println("Rapport écrit : " + fichier.getPath()
                        + " (" + Rapports.tailleRapport(fichier) + " octets)");
            }
            default -> {
                System.err.println(USAGE);
                System.exit(2);
            }
        }
    }
}
