package fr.mediatheque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StockageTest {

    private final Stockage stockage = new Stockage();

    private Pret trouver(String id) throws IOException {
        for (Pret p : stockage.chargerPrets()) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        throw new AssertionError("Prêt introuvable : " + id);
    }

    @Test
    void chargerLivres() throws IOException {
        var livres = stockage.chargerLivres();
        assertEquals(10, livres.size());
        assertEquals("Germinal", livres.get("978-2-253-00427-1").getTitre());
    }

    @Test
    void chargerAbonnes() throws IOException {
        var abonnes = stockage.chargerAbonnes();
        assertEquals(6, abonnes.size());
        assertEquals("premium", abonnes.get("A02").getType());
    }

    @Test
    void chargerPretsLitLesDatesAuFormatFrancais() throws IOException {
        Pret p001 = trouver("P001");
        assertEquals(LocalDate.of(2026, 10, 2), p001.getDateEmprunt());
        assertEquals(LocalDate.of(2026, 10, 20), p001.getDateRetourEffective());
    }

    @Test
    void pretEnCoursSansDateDeRetour() throws IOException {
        assertNull(trouver("P003").getDateRetourEffective());
    }

    @Test
    void listerFichiersDonnees() {
        assertEquals(List.of("abonnes", "livres", "prets"), stockage.listerFichiersDonnees());
    }

    @Test
    void fichierManquant(@TempDir File dossierVide) {
        assertThrows(FileNotFoundException.class, () -> new Stockage(dossierVide).chargerLivres());
    }

    @Test
    void exportDesRetards(@TempDir File dossierTemp) throws IOException {
        File sortie = new File(dossierTemp, "sortie");
        File fichier = Rapports.exporterRetards(
                stockage.chargerPrets(),
                stockage.chargerLivres(),
                stockage.chargerAbonnes(),
                LocalDate.of(2026, 11, 24),
                sortie);
        assertEquals("retards_20261124.csv", fichier.getName());
        List<String> lignes = Files.readAllLines(fichier.toPath(), StandardCharsets.UTF_8);
        assertEquals("pret;titre;abonne;jours_retard", lignes.get(0));
        assertEquals(1 + 4, lignes.size());
    }

    private static Stockage stockageAvecPrets(File dossier, String... lignes) throws IOException {
        Files.write(new File(dossier, "prets.csv").toPath(), List.of(lignes), StandardCharsets.UTF_8);
        return new Stockage(dossier);
    }

    @Test
    void chargerPretsSansColonneTypeDonneDesPretsStandard(@TempDir File dossier) throws IOException {
        Stockage s = stockageAvecPrets(dossier,
                "id;isbn;abonne;date_emprunt;date_retour_effective",
                "P1;isbn;A01;01/11/2026;");
        assertEquals(TypePret.STANDARD, s.chargerPrets().get(0).getType());
    }

    @Test
    void chargerPretsAvecColonneType(@TempDir File dossier) throws IOException {
        Stockage s = stockageAvecPrets(dossier,
                "id;isbn;abonne;date_emprunt;date_retour_effective;type",
                "P1;isbn;A01;01/11/2026;;longue",
                "P2;isbn;A01;01/11/2026;;standard",
                "P3;isbn;A01;01/11/2026;;",
                "P4;isbn;A01;01/11/2026;; Longue ");
        List<Pret> prets = s.chargerPrets();
        assertEquals(TypePret.LONGUE_DUREE, prets.get(0).getType());
        assertEquals(TypePret.STANDARD, prets.get(1).getType());
        assertEquals(TypePret.STANDARD, prets.get(2).getType());
        assertEquals(TypePret.LONGUE_DUREE, prets.get(3).getType());
    }

    @Test
    void typeDePretInconnuEstRefuse(@TempDir File dossier) throws IOException {
        Stockage s = stockageAvecPrets(dossier,
                "id;isbn;abonne;date_emprunt;date_retour_effective;type",
                "P1;isbn;A01;01/11/2026;;illimite");
        assertThrows(IllegalArgumentException.class, s::chargerPrets);
    }
}
