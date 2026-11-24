package fr.td.paiementIndemnites;

import fr.td.indemnisation.Montant;

public record PaiementIndemnite(boolean paye, Montant montant) {
    public PaiementIndemnite {
        if (paye == false) {

            throw new IllegalArgumentException(
                    "Le montant n'a pas été payé"
            );
        }
        if (montant == null) {
            throw new IllegalArgumentException(
                    "Le montant a payé n'a pas été indiqué"
            );
        }
    }
}
