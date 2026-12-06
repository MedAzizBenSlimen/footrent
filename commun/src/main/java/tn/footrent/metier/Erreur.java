package tn.footrent.metier;
public class Erreur extends RuntimeException {
    private final int statut;

    public Erreur(int statut, String message) {
        super(message);
        this.statut = statut;
    }

    public int statut() { return statut; }
}