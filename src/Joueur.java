import java.util.ArrayList;
import java.util.List;

public class Joueur {
    private String nom;
    private int x;
    private int y;
    private List<TypeArtefact> cles = new ArrayList<>();
    private List<TypeArtefact> artefacts = new ArrayList<>();
    private List<ActionSpeciale> actionsSpeciales = new ArrayList<>();
    private Role role;
    private boolean aUtilisePouvoirPilote = false;
    private boolean aPartiellementAsseche = false;
    private int deplacementsSpeciauxRestants = 2;




    public Joueur(String nom, int x, int y, Role role) {
        this.nom = nom;
        this.x = x;
        this.y = y;
        this.role = role;
        this.actionsSpeciales.add(ActionSpeciale.SAC_DE_SABLE);
        this.actionsSpeciales.add(ActionSpeciale.HELICOPTERE);
        for (TypeArtefact type : TypeArtefact.values()) {
            for (int i = 0; i < 4; i++) {
                cles.add(type);  //tests avec 4 clés
            }
        }
    }

    public boolean seDeplacer(int newX, int newY, Ile ile) {
        if (estDeplacementValide(newX, newY, ile)) {

            Tuile tuileCible = ile.getTuile(newX, newY);

            if (role == Role.PILOTE) {
                if (tuileCible != null && !tuileCible.estSubmergee()) {
                    int dx = Math.abs(newX - x);
                    int dy = Math.abs(newY - y);

                    if (!aUtilisePouvoirPilote) {
                        this.x = newX;
                        this.y = newY;
                        aUtilisePouvoirPilote = true;
                        return true;
                    } else if (dx + dy == 1) {
                        this.x = newX;
                        this.y = newY;
                        return true;
                    }
                }
                return false;
            }

            if (role == Role.PLONGEUR) {
                if (tuileCible != null) {
                    this.x = newX;
                    this.y = newY;
                    return true;
                }
                return false;
            }

            if (role == Role.EXPLORATEUR) {
                int dx = Math.abs(newX - x);
                int dy = Math.abs(newY - y);
                if ((dx == 1 && dy == 0) || (dx == 0 && dy == 1) || (dx == 1 && dy == 1)) {
                    this.x = newX;
                    this.y = newY;
                    return true;
                } else {
                    return false;
                }
            }

            this.x = newX;
            this.y = newY;
            return true;
        }
        return false;
    }

    private boolean estDeplacementValide(int newX, int newY, Ile ile) {
        Tuile tuileCible = ile.getTuile(newX, newY);
        if (tuileCible == null) return false;

        int dx = Math.abs(newX - x);
        int dy = Math.abs(newY - y);

        switch (role) {
            case EXPLORATEUR:

                return dx <= 1 && dy <= 1 && (dx + dy != 0);
            case PILOTE:
                if (!aUtilisePouvoirPilote) {
                    return !tuileCible.estSubmergee();
                } else {
                    return dx + dy == 1 && !tuileCible.estSubmergee();
                }
            case PLONGEUR:
                return peutTraverserSubmergees(newX, newY, ile);

            case NAVIGATEUR:
                return (dx + dy == 1) && !tuileCible.estSubmergee();

            default:
                return dx + dy == 1 && !tuileCible.estSubmergee();
        }
    }

    public boolean assecherZone(Ile ile, int x, int y) {
        return assecherZone(ile, x, y, false);
    }

    public boolean assecherZone(Ile ile, int x, int y, boolean avecSacDeSable) {
        Tuile t = ile.getTuile(x, y);
        if (t == null || !t.estInondee()) return false;

        if (!avecSacDeSable) {
            int dx = Math.abs(x - this.x);
            int dy = Math.abs(y - this.y);

            boolean peutAssecher = false;

            if (role == Role.EXPLORATEUR) {
                peutAssecher = dx <= 1 && dy <= 1;
            } else {
                peutAssecher = (dx == 1 && dy == 0) || (dx == 0 && dy == 1) || (dx == 0 && dy == 0);
            }

            if (!peutAssecher) return false;
        }

        t.assecher();
        System.out.println(nom + " a asséché la zone " + x + ", " + y + (avecSacDeSable ? " (Sac de Sable)" : ""));

        if (role == Role.INGENIEUR && !avecSacDeSable) {
            if (!aPartiellementAsseche) {
                aPartiellementAsseche = true;
                return true;
            } else {
                aPartiellementAsseche = false;
                return true;
            }
        }

        return true;
    }

    public boolean deplacerAutreJoueur(Joueur autreJoueur, int newX, int newY, Ile ile) {
        if (role == Role.NAVIGATEUR) {
            Tuile tuileCible = ile.getTuile(newX, newY);
            if (tuileCible != null && !tuileCible.estSubmergee()) {
                autreJoueur.setX(newX);
                autreJoueur.setY(newY);
                System.out.println(nom + " a déplacé " + autreJoueur.getNom() + " vers " + newX + ", " + newY);
                return true;
            }
        }
        return false;
    }

    // Getters
    public int getX() { return x; }
    public int getY() { return y; }
    public String getNom() { return nom; }



    public void ajouterCle(TypeArtefact cle) {
        cles.add(cle);
    }
    public List<TypeArtefact> getCles() {
        return cles;
    }

    public List<TypeArtefact> getArtefacts() {
        return artefacts;
    }

    public boolean recupererArtefact(Ile ile) {
        Tuile t = ile.getTuile(x, y);
        if (t != null && t.contientArtefact()) {
            TypeArtefact artefact = t.getTypeArtefact();
            int nbCles = compterCles(artefact);

            if (nbCles >= 4) {
                artefacts.add(artefact);
                retirerCles(artefact, 4);
                t.setTypeArtefact(null);
                System.out.println(nom + " a récupéré l'artefact " + artefact);
                return true;
            } else {
                System.out.println(nom + " n'a pas assez de clés pour récupérer cet artefact. (" + nbCles + "/4)");
            }
        } else {
            System.out.println(nom + " n'est pas sur une tuile contenant un artefact.");
        }
        return false;
    }


    private int compterCles(TypeArtefact type) {
        int count = 0;
        for (TypeArtefact cle : cles) {
            if (cle == type) count++;
        }
        return count;
    }

    private void retirerCles(TypeArtefact type, int n) {
        int retirées = 0;
        for (int i = 0; i < cles.size() && retirées < n; ) {
            if (cles.get(i) == type) {
                cles.remove(i);
                retirées++;
            } else {
                i++;
            }
        }
    }

    public boolean donnerCle(Joueur destinataire, TypeArtefact cle) {
        if (cles.contains(cle)) {
            if (role == Role.MESSAGER) {
                cles.remove(cle);
                destinataire.ajouterCle(cle);
                System.out.println(nom + " (Messager) a donné une clé " + cle + " à distance à " + destinataire.getNom());
                return true;
            } else if (this.x == destinataire.x && this.y == destinataire.y) {
                cles.remove(cle);
                destinataire.ajouterCle(cle);
                System.out.println(nom + " a donné une clé " + cle + " à " + destinataire.getNom());
                return true;
            }
        }
        System.out.println("Don impossible : même position requise et clé en possession.");
        return false;
    }




    @Override
    public String toString() {
        return nom + " (" + x + ", " + y + ") - Clés : " + cles + " - Artefacts : " + artefacts;
    }

    public List<ActionSpeciale> getActionsSpeciales() {
        return actionsSpeciales;
    }

    public void ajouterActionSpeciale(ActionSpeciale action) {
        actionsSpeciales.add(action);
    }

    public boolean utiliserActionSpeciale(ActionSpeciale action) {
        return actionsSpeciales.remove(action);
    }

    public boolean estEnTrainDAssecher() {
        return aPartiellementAsseche;
    }

    private boolean peutTraverserSubmergees(int cibleX, int cibleY, Ile ile) {
        boolean[][] visite = new boolean[ile.getTaille()][ile.getTaille()];
        return dfs(x, y, cibleX, cibleY, ile, visite);
    }

    private boolean dfs(int actuelX, int actuelY, int cibleX, int cibleY, Ile ile, boolean[][] visite) {
        if (actuelX == cibleX && actuelY == cibleY) {
            Tuile tuile = ile.getTuile(actuelX, actuelY);
            return tuile != null && !tuile.estSubmergee();
        }

        visite[actuelX][actuelY] = true;

        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};

        for (int i = 0; i < 4; i++) {
            int nx = actuelX + dx[i];
            int ny = actuelY + dy[i];

            Tuile voisine = ile.getTuile(nx, ny);

            if (nx >= 0 && nx < ile.getTaille() && ny >= 0 && ny < ile.getTaille() && !visite[nx][ny]) {
                if (voisine != null) {
                    if (!voisine.estSubmergee() && (nx == cibleX && ny == cibleY)) {
                        return true;
                    }
                    if (voisine.estSubmergee()) {
                        if (dfs(nx, ny, cibleX, cibleY, ile, visite)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    // Getters et setters
    public Role getRole() {
        return role;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void resetPouvoirPilote() {
        this.aUtilisePouvoirPilote = false;
    }

    public void resetPouvoirNavigateur() {
        this.deplacementsSpeciauxRestants = 2;
    }
    public void resetPouvoirIngenieur() {
        this.aPartiellementAsseche = false;
    }
}