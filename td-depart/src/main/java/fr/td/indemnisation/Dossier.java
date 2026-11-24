
package fr.td.indemnisation;

import java.time.LocalDate;
import java.util.Objects;

public class Dossier {

    private final DossierId id;
    private Montant dommagesEstimes;
    private Responsabilite responsabilite;
    private Montant indemniteProposee;
    private boolean dejaConteste;

    public Dossier(DossierId id) {
        this.id = Objects.requireNonNull(id);
    }

    // A4 : responsabilite de 0, 50 ou 100 %.
    public DommagesEstimesEtResponsabiliteDeterminee enregistrerEvaluation(
            Montant dommages,
            int pourcentageResponsabilite,
            LocalDate date) {

        Objects.requireNonNull(dommages);
        Objects.requireNonNull(date);

        Responsabilite nouvelleResponsabilite =
                new Responsabilite(pourcentageResponsabilite);

        // Modification seulement apres validation.
        this.dommagesEstimes = dommages;
        this.responsabilite = nouvelleResponsabilite;

        return new DommagesEstimesEtResponsabiliteDeterminee(
                id, dommages, nouvelleResponsabilite, date
        );
    }

    // A8 : indemnisation d'un vehicule VEI.
    public IndemniteCalculee calculerIndemniteVEI(
            RapportExpertise rapport,
            Montant franchise) {

        Objects.requireNonNull(rapport);
        Objects.requireNonNull(franchise);

        if (!rapport.economiquementIrreparable()) {
            throw new IllegalArgumentException(
                    "A8 : vehicule non VEI."
            );
        }

        if (franchise.euros() > rapport.valeurVehicule().euros()) {
            throw new IllegalArgumentException(
                    "A8 : franchise superieure a la valeur du vehicule."
            );
        }

        Montant montant = new Montant(
                rapport.valeurVehicule().euros() - franchise.euros()
        );

        this.indemniteProposee = montant;

        return new IndemniteCalculee(id, montant);
    }

    // A11 : une seule contestation apres proposition.
    public PropositionIndemnisationContestee contesterIndemnite() {

        if (indemniteProposee == null) {
            throw new IllegalStateException(
                    "A11 : aucune indemnite proposee."
            );
        }

        if (dejaConteste) {
            throw new IllegalStateException(
                    "A11 : indemnite deja contestee."
            );
        }

        dejaConteste = true;

        return new PropositionIndemnisationContestee(
                id, indemniteProposee
        );
    }

    public Montant dommagesEstimes() {
        return dommagesEstimes;
    }

    public Responsabilite responsabilite() {
        return responsabilite;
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
