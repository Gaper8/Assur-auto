package fr.td.indemnisation;

import java.util.Objects;

public class Dossier {

    private final DossierId id;
    private Montant indemniteProposee;
    private boolean dejaConteste;

    public Dossier(DossierId id) {
        this.id = Objects.requireNonNull(id);
    }

    // A8 : calcul pour un vehicule economiquement irreparable (VEI).
    public Montant proposerIndemniteVEI(
            Montant coutReparation,
            Montant valeurVehicule,
            Montant franchise) {

        if (coutReparation.euros() <= valeurVehicule.euros()) {
            throw new IllegalArgumentException(
                    "A8 : ce vehicule n'est pas VEI."
            );
        }

        indemniteProposee = new Montant(
                valeurVehicule.euros() - franchise.euros()
        );

        return indemniteProposee;
    }

    // A11 : une seule contestation apres une proposition.
    public void contesterIndemnite() {

        if (indemniteProposee == null) {
            throw new IllegalStateException(
                    "A11 : aucune indemnite n'a ete proposee."
            );
        }

        if (dejaConteste) {
            throw new IllegalStateException(
                    "A11 : une seule contestation est autorisee."
            );
        }

        dejaConteste = true;
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Dossier dossier
                && id.equals(dossier.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public boolean getDejaConteste() {
        return dejaConteste;
    }

    public void setDejaConteste(boolean dejaConteste) {
        dejaConteste = dejaConteste;
    }
}
