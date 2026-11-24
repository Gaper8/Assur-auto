
package fr.td.paiementindemnites;

public record PaiementIndemnite(
        boolean paye,
        int montantEuros) {

    public PaiementIndemnite {
        if (montantEuros < 0) {
            throw new IllegalArgumentException(
                    "Montant de paiement negatif."
            );
        }
    }
}
