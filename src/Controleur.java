import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JCheckBox;
import java.awt.GridLayout;


public class Controleur {
    private List<Joueur> joueurs;
    private int joueurActuelIndex;
    private Ile ile;
    private int actionsRestantes;
    private Random random = new Random();


    public Controleur(Ile ile, String[] nomsJoueurs, Role[] roles) {
        this.ile = ile;
        this.joueurs = new ArrayList<>();
        for (int i = 0; i < nomsJoueurs.length; i++) {
            Joueur joueur = new Joueur(nomsJoueurs[i], 0, 0, roles[i]);
            joueurs.add(joueur);
        }
        this.joueurActuelIndex = 0;
        this.actionsRestantes = 3;
    }


    public void finDeTour() {
        ile.inonderTuilesAleatoires(3);
        donnerCleAleatoire(getJoueurActuel());
        donnerActionSpecialeAleatoire(getJoueurActuel());
        joueurActuelIndex = (joueurActuelIndex + 1) % joueurs.size();
        actionsRestantes = 3;
        Joueur joueurSuivant = getJoueurActuel();
        if (joueurSuivant.getRole() == Role.PILOTE) {
            joueurSuivant.resetPouvoirPilote();
        }
        if (joueurSuivant.getRole() == Role.NAVIGATEUR) {
            joueurSuivant.resetPouvoirNavigateur();
        }

        if (joueurSuivant.getRole() == Role.INGENIEUR) {
            joueurSuivant.resetPouvoirIngenieur();
        }
    }

    // Getters
    public Joueur getJoueurActuel() {
        return joueurs.get(joueurActuelIndex);
    }

    public List<Joueur> getJoueurs() {
        return joueurs;
    }

    public int getActionsRestantes() {
        return actionsRestantes;
    }

    public void decrementerActions() {
        actionsRestantes--;
    }


    private void donnerCleAleatoire(Joueur joueur) {
        if (random.nextBoolean()) {
            TypeArtefact[] types = TypeArtefact.values();
            TypeArtefact cle = types[random.nextInt(types.length)];
            joueur.ajouterCle(cle);
            System.out.println(joueur.getNom() + " a reçu une clé : " + cle);
        }
    }

    private void donnerActionSpecialeAleatoire(Joueur joueur) {
        double chanceDon = 0.6;

        if (random.nextDouble() < chanceDon) {
            List<ActionSpeciale> actionsDisponibles = new ArrayList<>();
            for (ActionSpeciale action : ActionSpeciale.values()) {
                if (!joueur.getActionsSpeciales().contains(action)) {
                    actionsDisponibles.add(action);
                }
            }

            if (!actionsDisponibles.isEmpty()) {
                ActionSpeciale actionChoisie = actionsDisponibles.get(random.nextInt(actionsDisponibles.size()));
                joueur.ajouterActionSpeciale(actionChoisie);
                System.out.println(joueur.getNom() + " a reçu une action spéciale : " + actionChoisie);
            } else {
                System.out.println(joueur.getNom() + " possède déjà toutes les actions spéciales.");
            }
        } else {
            System.out.println(joueur.getNom() + " n’a pas reçu d’action spéciale ce tour-ci.");
        }
    }


    public boolean deplacerAvecHelicoptere(Joueur joueur, int x, int y, Ile ile) {
        Tuile destination = ile.getTuile(x, y);
        if (destination == null || destination.estSubmergee()) {
            JOptionPane.showMessageDialog(null, "Destination invalide ou submergée.");
            return false;
        }

        int ancienneX = joueur.getX();
        int ancienneY = joueur.getY();

        List<Joueur> joueursMemeCase = new ArrayList<>();
        for (Joueur autre : joueurs) {
            if (autre != joueur && autre.getX() == ancienneX && autre.getY() == ancienneY) {
                joueursMemeCase.add(autre);
            }
        }
        if (!joueursMemeCase.isEmpty()) {
            String[] options = new String[joueursMemeCase.size()];
            for (int i = 0; i < joueursMemeCase.size(); i++) {
                options[i] = joueursMemeCase.get(i).getNom();
            }
            List<String> joueursChoisis = new ArrayList<>();
            JCheckBox[] checkBoxes = new JCheckBox[options.length];
            JPanel panel = new JPanel(new GridLayout(options.length, 1));

            for (int i = 0; i < options.length; i++) {
                checkBoxes[i] = new JCheckBox(options[i]);
                panel.add(checkBoxes[i]);
            }

            int result = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "Choisissez les joueurs à déplacer avec vous",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                for (int i = 0; i < checkBoxes.length; i++) {
                    if (checkBoxes[i].isSelected()) {
                        joueursChoisis.add(options[i]);
                    }
                }
            }
            joueur.setX(x);
            joueur.setY(y);
            for (Joueur autre : joueursMemeCase) {
                if (joueursChoisis.contains(autre.getNom())) {
                    autre.setX(x);
                    autre.setY(y);
                }
            }

        } else {
            joueur.setX(x);
            joueur.setY(y);
        }

        return true;
    }







}