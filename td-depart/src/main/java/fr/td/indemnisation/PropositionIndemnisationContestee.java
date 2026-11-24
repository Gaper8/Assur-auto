package fr.td.indemnisation;

public class PropositionIndemnisationContestee {

    private final DossierId dossierId;
    private final Montant montant;

    public PropositionIndemnisationContestee(DossierId dossierId, Montant montant, Dossier dossier) {
        if (dossier.getDejaConteste() == true) {
            throw new IllegalStateException(
                    "L'indemnisation a déjà été contesté"
            );
        }

        if (dossierId == null) {
            throw new IllegalArgumentException(
                    "L'indemnité calculé n'est rattaché à aucun dossier."
            );
        }

        if (montant == null) {
            throw new IllegalArgumentException(
                    "Aucun montant n'a été proposé."
            );
        }

        this.dossierId = dossierId;
        this.montant = montant;
        dossier.setDejaConteste(true);
    }

    public DossierId getDossierId() {
        return dossierId;
    }

    public Montant getMontant() {
        return montant;
    }
}
