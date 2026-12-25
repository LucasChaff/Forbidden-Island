import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class VueIle {
    private Ile ile;
    private JFrame frame;
    private JButton boutonFinTour;
    private JButton boutonRecupererArtefact;
    private JPanel panelGrille;
    private List<Joueur> joueurs;
    private JLabel labelJoueur;
    private JLabel labelActions;
    private boolean modeAssecher = false;
    private JButton boutonModeAssecher;
    private JPanel panelJoueurs;
    private Controleur controleur;
    private boolean modeSacDeSable = false;


    public VueIle(Ile ile) {
        this.ile = ile;
        String[] nomsJoueurs = {"Pilote", "Ingenieur", "Plongeur",};
        Role[] roles = {Role.PILOTE, Role.INGENIEUR, Role.PLONGEUR,};

        this.controleur = new Controleur(ile, nomsJoueurs, roles);

        this.joueurs = controleur.getJoueurs();
        initialiserUI();
    }

    private void initialiserUI() {
        frame = new JFrame("Île Interdite");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout());

        // Panel d'information
        JPanel panelInfo = new JPanel(new GridLayout(1, 3));
        labelJoueur = new JLabel();
        labelActions = new JLabel();
        panelInfo.add(labelJoueur);
        panelInfo.add(labelActions);
        panelPrincipal.add(panelInfo, BorderLayout.NORTH);


        // Panel central avec grille et infos joueurs
        JPanel panelCentral = new JPanel(new GridLayout(1, 2));

        // Panel de la grille
        panelGrille = new JPanel(new GridLayout(ile.getTaille(), ile.getTaille()));
        mettreAJourUI();

        // Panel des joueurs
        panelJoueurs = new JPanel(new GridLayout(joueurs.size(), 1));
        panelJoueurs.setBorder(BorderFactory.createTitledBorder("Joueurs"));
        mettreAJourPanelJoueurs();

        panelCentral.add(panelGrille);
        panelCentral.add(panelJoueurs);

        // Panel de contrôle
        JPanel panelControle = new JPanel(new FlowLayout());

        ImageIcon icon6 = new ImageIcon(getClass().getResource("/images/assecher_zone.png"));
        Image image6 = icon6.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon6 = new ImageIcon(image6);
        boutonModeAssecher = new JButton(icon6);
        boutonModeAssecher.setBorderPainted(false);
        boutonModeAssecher.setContentAreaFilled(false);
        boutonModeAssecher.setFocusPainted(false);
        boutonModeAssecher.addActionListener(e -> {
            modeAssecher = !modeAssecher;
            boutonModeAssecher.setBackground(modeAssecher ? Color.ORANGE : null);
        });
        panelControle.add(boutonModeAssecher);

        ImageIcon icon2 = new ImageIcon(getClass().getResource("/images/recup_artefact.png"));
        Image image2 = icon2.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon2 = new ImageIcon(image2);
        boutonRecupererArtefact = new JButton(icon2);
        boutonRecupererArtefact.setBorderPainted(false);
        boutonRecupererArtefact.setContentAreaFilled(false);
        boutonRecupererArtefact.setFocusPainted(false);
        boutonRecupererArtefact.addActionListener(e -> {
            if (controleur.getActionsRestantes() <= 0) {
                JOptionPane.showMessageDialog(frame, "Plus d'actions disponibles!");
                return;
            }

            if (controleur.getJoueurActuel().recupererArtefact(ile)) {
                controleur.decrementerActions();
                verifierVictoire();
                mettreAJourUI();
                mettreAJourPanelJoueurs();
                JOptionPane.showMessageDialog(frame, "Artefact récupéré avec succès!");
            } else {
                JOptionPane.showMessageDialog(frame, "Impossible de récupérer l'artefact!\n" +
                        "Vous devez être sur une case avec artefact\n" +
                        "et posséder la clé correspondante.");
            }
        });
        panelControle.add(boutonRecupererArtefact);

        ImageIcon icon3 = new ImageIcon(getClass().getResource("/images/donner_cle.png"));
        Image image3 = icon3.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon3 = new ImageIcon(image3);
        JButton boutonDonnerCle = new JButton(icon3);
        panelControle.add(boutonDonnerCle);
        boutonDonnerCle.setBorderPainted(false);
        boutonDonnerCle.setContentAreaFilled(false);
        boutonDonnerCle.setFocusPainted(false);

        boutonDonnerCle.addActionListener(e -> {
            Joueur joueur = controleur.getJoueurActuel();
            List<Joueur> joueursEligibles;

            if (joueur.getRole() == Role.MESSAGER) {
                joueursEligibles = joueurs.stream()
                        .filter(j -> j != joueur)
                        .toList();
            } else {
                joueursEligibles = joueurs.stream()
                        .filter(j -> j != joueur && j.getX() == joueur.getX() && j.getY() == joueur.getY())
                        .toList();
            }

            if (joueursEligibles.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Aucun joueur disponible pour recevoir une clé !");
                return;
            }

            List<TypeArtefact> cles = joueur.getCles();
            if (cles.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Vous n'avez aucune clé à donner !");
                return;
            }

            Joueur[] choixJoueurs = joueursEligibles.toArray(new Joueur[0]);
            Joueur destinataire = (Joueur) JOptionPane.showInputDialog(frame,
                    "Choisissez un joueur à qui donner une clé :",
                    "Don de clé", JOptionPane.PLAIN_MESSAGE, null,
                    choixJoueurs, choixJoueurs[0]);

            if (destinataire == null) return;

            TypeArtefact cleChoisie = (TypeArtefact) JOptionPane.showInputDialog(frame,
                    "Choisissez la clé à donner :", "Don de clé",
                    JOptionPane.PLAIN_MESSAGE, null,
                    cles.toArray(), cles.get(0));

            if (cleChoisie == null) return;

            if (joueur.donnerCle(destinataire, cleChoisie)) {
                controleur.decrementerActions();
                mettreAJourUI();
                mettreAJourPanelJoueurs();
                JOptionPane.showMessageDialog(frame, "Clé donnée avec succès !");
            } else {
                JOptionPane.showMessageDialog(frame, "Impossible de donner la clé.");
            }
        });


        ImageIcon icon1 = new ImageIcon(getClass().getResource("/images/sac_de_sable.png"));
        Image image1 = icon1.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon1 = new ImageIcon(image1);
        JButton boutonSacDeSable = new JButton(icon1);
        boutonSacDeSable.setBorderPainted(false);
        boutonSacDeSable.setContentAreaFilled(false);
        boutonSacDeSable.setFocusPainted(false);
        boutonSacDeSable.addActionListener(e -> {
            Joueur joueur = controleur.getJoueurActuel();
            if (!joueur.getActionsSpeciales().contains(ActionSpeciale.SAC_DE_SABLE)) {
                JOptionPane.showMessageDialog(frame, "Vous n'avez pas de sac de sable !");
                return;
            }

            modeSacDeSable = true;
            JOptionPane.showMessageDialog(frame, "Cliquez sur une zone à assécher (même éloignée).");
        });

        panelControle.add(boutonSacDeSable);

        ImageIcon icon = new ImageIcon(getClass().getResource("/images/helicoptere.png"));
        Image image = icon.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon = new ImageIcon(image);

        JButton boutonHelicoptere = new JButton(icon);
        boutonHelicoptere.setBorderPainted(false);
        boutonHelicoptere.setContentAreaFilled(false);
        boutonHelicoptere.setFocusPainted(false);

        boutonHelicoptere.addActionListener(e -> {
            Joueur joueur = controleur.getJoueurActuel();
            if (!joueur.getActionsSpeciales().contains(ActionSpeciale.HELICOPTERE)) {
                JOptionPane.showMessageDialog(frame, "Vous n'avez pas d'hélicoptère !");
                return;
            }

            String input = JOptionPane.showInputDialog(frame, "Entrez les coordonnées de destination (x,y):");
            if (input == null || input.trim().isEmpty()) {
                return;
            }

            try {
                String[] parts = input.split(",");
                int x = Integer.parseInt(parts[0].trim());
                int y = Integer.parseInt(parts[1].trim());

                if (controleur.deplacerAvecHelicoptere(joueur, x, y, ile)) {
                    joueur.utiliserActionSpeciale(ActionSpeciale.HELICOPTERE);
                    mettreAJourUI();
                    mettreAJourPanelJoueurs();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame,
                        "Format invalide. Entrez les coordonnées sous la forme x,y");
            }
        });
        panelControle.add(boutonHelicoptere);



        ImageIcon icon5 = new ImageIcon(getClass().getResource("/images/deplacer_joueur.png"));
        Image image5 = icon5.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon5 = new ImageIcon(image5);
        JButton boutonDeplacerAutreJoueur = new JButton(icon5);
        boutonDeplacerAutreJoueur.setBorderPainted(false);
        boutonDeplacerAutreJoueur.setContentAreaFilled(false);
        boutonDeplacerAutreJoueur.setFocusPainted(false);
        boutonDeplacerAutreJoueur.addActionListener(e -> {
            if (controleur.getJoueurActuel().getRole() == Role.NAVIGATEUR) {
                Joueur joueurActuel = controleur.getJoueurActuel();
                List<Joueur> autresJoueurs = new ArrayList<>();
                for (Joueur joueur : joueurs) {
                    if (joueur != joueurActuel) {
                        autresJoueurs.add(joueur);
                    }
                }

                Joueur[] choixJoueurs = autresJoueurs.toArray(new Joueur[0]);
                Joueur joueurChoisi = (Joueur) JOptionPane.showInputDialog(frame,
                        "Choisissez un joueur à déplacer :", "Déplacement",
                        JOptionPane.PLAIN_MESSAGE, null, choixJoueurs, choixJoueurs[0]);

                if (joueurChoisi != null) {
                    String input = JOptionPane.showInputDialog(frame, "Entrez les coordonnées de la nouvelle position (x,y) :");
                    if (input != null && !input.isEmpty()) {
                        try {
                            String[] coordinates = input.split(",");
                            int newX = Integer.parseInt(coordinates[0].trim());
                            int newY = Integer.parseInt(coordinates[1].trim());

                            if (controleur.getJoueurActuel().deplacerAutreJoueur(joueurChoisi, newX, newY, ile)) {
                                controleur.decrementerActions();
                                mettreAJourUI();
                                mettreAJourPanelJoueurs();
                                JOptionPane.showMessageDialog(frame, "Joueur déplacé avec succès !");
                            } else {
                                JOptionPane.showMessageDialog(frame, "Déplacement impossible !");
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(frame, "Entrée invalide, veuillez entrer les coordonnées sous la forme x,y");
                        }
                    }
                }
            }
        });
        panelControle.add(boutonDeplacerAutreJoueur);




        ImageIcon icon4 = new ImageIcon(getClass().getResource("/images/fin_de_tour.png"));
        Image image4 = icon4.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
        icon4 = new ImageIcon(image4);
        boutonFinTour = new JButton(icon4);

        boutonFinTour.addActionListener(e -> finDeTour());
        boutonFinTour.setBorderPainted(false);
        boutonFinTour.setContentAreaFilled(false);
        boutonFinTour.setFocusPainted(false);
        panelControle.add(boutonFinTour);

        panelPrincipal.add(panelCentral, BorderLayout.CENTER);
        panelPrincipal.add(panelControle, BorderLayout.SOUTH);

        frame.add(panelPrincipal);
        frame.setVisible(true);
    }

    private void verifierVictoire() {
        boolean tousLesArtefactsCollectes = true;

        for (int i = 0; i < ile.getTaille(); i++) {
            for (int j = 0; j < ile.getTaille(); j++) {
                Tuile tuile = ile.getTuile(i, j);
                if (tuile.contientArtefact()) {
                    tousLesArtefactsCollectes = false;
                    break;
                }
            }
            if (!tousLesArtefactsCollectes) break;
        }

        if (tousLesArtefactsCollectes) {
            boolean tousLesJoueursSurHeliport = true;

            for (Joueur joueur : joueurs) {
                Tuile tuile = ile.getTuile(joueur.getX(), joueur.getY());
                if (!tuile.estHeliport()) {
                    tousLesJoueursSurHeliport = false;
                    break;
                }
            }
            if (tousLesJoueursSurHeliport) {
                JOptionPane.showMessageDialog(frame,
                        "Félicitations ! Tous les artefacts ont été récupérés et tous les joueurs sont sur l'héliport.\n" +
                                "VICTOIRE!");
                frame.dispose();
            }
        }
    }


    private void mettreAJourPanelJoueurs() {
        panelJoueurs.removeAll();

        for (Joueur joueur : joueurs) {
            JPanel panelJoueur = new JPanel(new BorderLayout());
            panelJoueur.setBorder(BorderFactory.createLineBorder(
                    joueur == controleur.getJoueurActuel() ? Color.RED : Color.GRAY, 2));

            JLabel labelInfo = new JLabel("<html><b>" + joueur.getNom() + "</b><br>" +
                    "Position: " + joueur.getX() + "," + joueur.getY() + "</html>");

            JLabel labelObjets = new JLabel("<html>Clés: " + joueur.getCles() +
                    "<br>Artefacts: " + joueur.getArtefacts() +
                    "<br>Actions spéciales: " + joueur.getActionsSpeciales() + "</html>");


            panelJoueur.add(labelInfo, BorderLayout.NORTH);
            panelJoueur.add(labelObjets, BorderLayout.CENTER);

            panelJoueurs.add(panelJoueur);
        }

        panelJoueurs.revalidate();
        panelJoueurs.repaint();
    }

    private void finDeTour() {
        controleur.finDeTour();
        verifierVictoire();
        mettreAJourUI();
        mettreAJourPanelJoueurs();
        verifierDefaite();
        JOptionPane.showMessageDialog(frame, "Tour terminé! 3 tuiles inondées.");

    }

    private void verifierDefaite() {
        boolean heliportDisparu = true;
        for (int i = 0; i < ile.getTaille(); i++) {
            for (int j = 0; j < ile.getTaille(); j++) {
                Tuile tuile = ile.getTuile(i, j);
                if (tuile != null && tuile.estHeliport() && !tuile.estSubmergee()) {
                    heliportDisparu = false;
                    break;
                }
            }
        }

        if (heliportDisparu) {
            finPartie("Défaite : l'héliport a été submergé !");
            return;
        }

        for (Joueur joueur : joueurs) {
            Tuile t = ile.getTuile(joueur.getX(), joueur.getY());
            if (t == null || t.estSubmergee()) {
                boolean peutSauter = false;
                int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] dir : directions) {
                    int nx = joueur.getX() + dir[0];
                    int ny = joueur.getY() + dir[1];
                    Tuile voisine = ile.getTuile(nx, ny);
                    if (voisine != null && !voisine.estSubmergee()) {
                        peutSauter = true;
                        break;
                    }
                }
                if (!peutSauter) {
                    finPartie("Défaite : " + joueur.getNom() + " s'est noyé !");
                    return;
                }
            }
        }

        for (TypeArtefact type : TypeArtefact.values()) {
            boolean artefactExisteSurGrille = false;
            boolean artefactSubmerge = true;

            for (int i = 0; i < ile.getTaille(); i++) {
                for (int j = 0; j < ile.getTaille(); j++) {
                    Tuile tuile = ile.getTuile(i, j);
                    if (tuile != null && type.equals(tuile.getTypeArtefact())) {
                        artefactExisteSurGrille = true;
                        if (!tuile.estSubmergee()) {
                            artefactSubmerge = false;
                        }
                    }
                }
            }

            boolean artefactDejaPris = joueurs.stream()
                    .anyMatch(j -> j.getArtefacts().contains(type));

            if (artefactExisteSurGrille && artefactSubmerge && !artefactDejaPris) {
                finPartie("Défaite : l'artefact " + type + " est devenu inaccessible !");
                return;
            }
        }

    }

    private void finPartie(String message) {
        JOptionPane.showMessageDialog(frame, message);
        frame.dispose();
    }

    private void mettreAJourUI() {
        Joueur joueur = controleur.getJoueurActuel();

        labelJoueur.setText("Joueur: " + joueur.getNom() +
                " | Position: " + joueur.getX() + "," + joueur.getY());
        labelActions.setText("Actions restantes: " + controleur.getActionsRestantes());

        panelGrille.removeAll();

        for (int i = 0; i < ile.getTaille(); i++) {
            for (int j = 0; j < ile.getTaille(); j++) {
                Tuile tuile = ile.getTuile(i, j);
                if (tuile == null) continue;

                TuilePanel panelTuile = new TuilePanel(tuile);

                if (i == joueur.getX() && j == joueur.getY()) {
                    panelTuile.setJoueurPresent(true);
                    panelTuile.setBorder(BorderFactory.createLineBorder(Color.RED, 3));

                }

                final int x = i, y = j;
                panelTuile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (controleur.getActionsRestantes() <= 0 && !modeSacDeSable) {
                            JOptionPane.showMessageDialog(frame, "Plus d'actions disponibles!");
                            return;
                        }

                        if (modeSacDeSable) {
                            if (joueur.assecherZone(ile, x, y, true)) {
                                joueur.utiliserActionSpeciale(ActionSpeciale.SAC_DE_SABLE);
                                modeSacDeSable = false;
                                mettreAJourUI();
                                JOptionPane.showMessageDialog(frame, "Zone asséchée avec Sac de Sable !");
                                mettreAJourPanelJoueurs();
                            } else {
                                JOptionPane.showMessageDialog(frame, "Assèchement impossible !");
                                mettreAJourUI();
                                mettreAJourPanelJoueurs();
                            }
                            return;
                        }

                        if (modeAssecher) {
                            if (joueur.assecherZone(ile, x, y)) {
                                if (!(joueur.getRole() == Role.INGENIEUR && joueur.estEnTrainDAssecher())) {
                                    controleur.decrementerActions();
                                }
                                modeAssecher = false;
                                boutonModeAssecher.setBackground(null);
                                mettreAJourUI();
                                JOptionPane.showMessageDialog(frame, "Zone asséchée!");
                            } else {
                                JOptionPane.showMessageDialog(frame, "Assèchement impossible!");
                            }
                        } else {
                            if (joueur.seDeplacer(x, y, ile)) {
                                controleur.decrementerActions();
                                mettreAJourUI();
                                mettreAJourPanelJoueurs();
                                verifierVictoire();
                            } else {
                                JOptionPane.showMessageDialog(frame, "Déplacement impossible!");
                            }
                        }
                    }
                });

                panelGrille.add(panelTuile);
            }
        }

        panelGrille.revalidate();
        panelGrille.repaint();
    }



    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ile ile = new Ile(3);
            new VueIle(ile);
        });
    }
}
