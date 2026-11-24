
package fr.td.indemnisation;

import java.util.Objects;

public record RapportExpertise(
        Montant valeurVehicule,
        Montant coutReparation,
        boolean economiquementIrreparable) {

    public RapportExpertise {
        Objects.requireNonNull(valeurVehicule);
        Objects.requireNonNull(coutReparation);

        if (economiquementIrreparable !=
                (coutReparation.euros() > valeurVehicule.euros())) {

            throw new IllegalArgumentException(
                    "A8 : expertise incoherente."
            );
        }
    }
}
