package fr.td.indemnisation;

public class IndemniteCalculee {
    private final DossierId dossierId;
    private final Montant montant;


    public IndemniteCalculee(DossierId dossierId, Montant montant) {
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
    }

    public DossierId getDossierId() {
        return dossierId;
    }

    public Montant getMontant() {
        return montant;
    }
}
