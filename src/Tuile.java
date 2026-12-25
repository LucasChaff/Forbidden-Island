public class Tuile {
    private final String nom;
    private boolean inondee;
    private boolean submergee;
    private TypeArtefact typeArtefact;
    private boolean estHeliport;

    public Tuile(String nom) {
        this.nom = nom;
        this.inondee = false;
        this.submergee = false;
    }


    public void inonder() {
        if (submergee) return;

        if (inondee) {
            submergee = true;
        } else {
            inondee = true;
        }
    }

    // Assèche la tuile
    public void assecher() {
        inondee = false;
    }

    // Getters
    public String getNom() { return nom; }
    public boolean estInondee() { return inondee; }
    public boolean estSubmergee() { return submergee; }

    @Override
    public String toString() {
        if (submergee) return nom + " (submergée)";
        if (inondee) return nom + " (inondée)";
        if (estHeliport) return nom + " (Héliport)";
        if (typeArtefact != null) return nom + " (" + typeArtefact + ")";
        return nom + " (sèche)";
    }

    public String getEtat() {
        if (submergee) return "Submergée";
        if (inondee) return "Inondée";
        if (estHeliport) return nom + " (Héliport)";
        if (typeArtefact != null) return nom + " (" + typeArtefact + ")";
        return "Sèche";
    }

    public void setTypeArtefact(TypeArtefact type) {
        this.typeArtefact = type;
    }
    public TypeArtefact getTypeArtefact() {
        return typeArtefact;
    }
    public boolean contientArtefact() {
        return typeArtefact != null;
    }

    public void setHeliport(boolean estHeliport) {
        this.estHeliport = estHeliport;
    }
    public boolean estHeliport() {
        return estHeliport;
    }








}