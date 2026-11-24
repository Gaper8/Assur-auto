
package fr.td.indemnisation;

import java.util.Objects;

public class CalculFranchise {

    // A5 et A6 : calcul de la franchise
    public Montant calculer(
            Garantie garantie,
            Responsabilite responsabilite,
            boolean tiersIdentifie,
            boolean reparateurAgree) {

        Objects.requireNonNull(garantie);
        Objects.requireNonNull(responsabilite);

        // A6 : pas de franchise si l'assure n'est pas
        // responsable et que le tiers est identifie.
        if (responsabilite.pourcentage() == 0 && tiersIdentifie) {
            return new Montant(0);
        }

        // A5 : bareme des franchises
        return switch (garantie) {
            case TOUS_RISQUES -> new Montant(300);
            case VOL -> new Montant(500);
            case BRIS_DE_GLACE ->
                    new Montant(reparateurAgree ? 0 : 100);
        };
    }
}
