import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Ile {
    private Tuile[][] grille;
    private int taille;
    private Random random = new Random();

    public Ile(int taille) {
        this.taille = taille;
        this.grille = new Tuile[taille][taille];
        initialiserIle();
    }

    private void initialiserIle() {
        String[] nomsTuiles = {
                "Temple du Soleil", "Pont des Abîmes", "Caverne des Ombres",
                "Palais de Corail", "Jardin des Murmures", "Tour du Guet",
                "Porte de Bronze", "Temple de la Lune", "Forêt Pourpre"
        };

        int index = 0;
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (index < nomsTuiles.length) {
                    grille[i][j] = new Tuile(nomsTuiles[index]);
                    index++;
                } else {
                    grille[i][j] = new Tuile("Zone " + (i * taille + j));
                }
            }
        }
        int x, y;
        do {
            x = random.nextInt(taille);
            y = random.nextInt(taille);
        } while (grille[x][y] == null);

        grille[x][y].setHeliport(true);
        System.out.println("Héliport placé en " + grille[x][y].getNom() + " (" + x + "," + y + ")");

        for (TypeArtefact type : TypeArtefact.values()) {
            Tuile tuile;
            do {
                int i = random.nextInt(taille);
                int j = random.nextInt(taille);
                tuile = grille[i][j];
            } while (tuile == null || tuile.getTypeArtefact() != null || tuile.estHeliport());

            tuile.setTypeArtefact(type);
            System.out.println("Artefact " + type + " placé sur " + tuile.getNom());
        }

    }

    public void inonderTuilesAleatoires(int nombre) {
        List<Tuile> tuilesDisponibles = new ArrayList<>();

        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                if (!grille[i][j].estSubmergee()) {
                    tuilesDisponibles.add(grille[i][j]);
                }
            }
        }

        for (int i = 0; i < Math.min(nombre, tuilesDisponibles.size()); i++) {
            int index = random.nextInt(tuilesDisponibles.size());
            tuilesDisponibles.get(index).inonder();
            tuilesDisponibles.remove(index);
        }
    }

    public Tuile getTuile(int x, int y) {
        if (x >= 0 && x < taille && y >= 0 && y < taille) {
            return grille[x][y];
        }
        return null;
    }

    public int getTaille() {
        return taille;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                sb.append(grille[i][j].toString()).append(" | ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

}