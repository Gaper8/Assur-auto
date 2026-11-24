
package fr.td.indemnisation;

import java.util.Objects;

public class Dossier {

    private final DossierId id;
    private Montant indemniteProposee;
    private boolean dejaConteste;

    public Dossier(DossierId id) {
        this.id = Objects.requireNonNull(id);
    }

    // A8 : calcul pour un vehicule economiquement irreparable.
    public IndemniteCalculee calculerIndemniteVEI(
            RapportExpertise rapport,
            Montant franchise) {

        Objects.requireNonNull(rapport);
        Objects.requireNonNull(franchise);

        if (!rapport.economiquementIrreparable()) {
            throw new IllegalArgumentException(
                    "A8 : ce vehicule n'est pas VEI."
            );
        }

        Montant montant = new Montant(
                rapport.valeurVehicule().euros()
                        - franchise.euros()
        );

        indemniteProposee = montant;

        return new IndemniteCalculee(id, montant);
    }

    // A11 : une seule contestation apres une proposition.
    public PropositionIndemnisationContestee contesterIndemnite() {

        if (indemniteProposee == null) {
            throw new IllegalStateException(
                    "A11 : aucune indemnite proposee."
            );
        }

        if (dejaConteste) {
            throw new IllegalStateException(
                    "A11 : deja contestee."
            );
        }

        dejaConteste = true;

        return new PropositionIndemnisationContestee(
                id, indemniteProposee
        );
    }

    public Montant indemniteProposee() {
        return indemniteProposee;
    }

    public boolean dejaConteste() {
        return dejaConteste;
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
}
