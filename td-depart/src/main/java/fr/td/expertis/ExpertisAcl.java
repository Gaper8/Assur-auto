
package fr.td.expertis;

import fr.td.indemnisation.Montant;
import fr.td.indemnisation.RapportExpertise;

public class ExpertisAcl {

    public RapportExpertise traduire(ReponseExpertis reponse) {

        if (reponse == null) {
            throw new IllegalArgumentException(
                    "Reponse Expertis absente."
            );
        }

        boolean vei;

        if ("VEI".equals(reponse.code())) {
            vei = true;

        } else if (reponse.code() == null
                || reponse.code().isBlank()) {
            vei = false;

        } else {
            throw new IllegalArgumentException(
                    "Code Expertis inconnu : " + reponse.code()
            );
        }

        return new RapportExpertise(
                new Montant(reponse.valeurVehiculeEuros()),
                new Montant(reponse.coutReparationEuros()),
                vei
        );
    }
}
