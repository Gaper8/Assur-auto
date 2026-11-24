
package fr.td.indemnisation;

import java.util.Objects;
import java.util.Optional;

public class DemanderExpertiseSiNecessaire {

    // Policy A7 : reagit a l'evaluation des dommages.
    public Optional<ExpertiseDemandee> quand(
            DommagesEstimesEtResponsabiliteDeterminee evenement,
            Expertise expertise) {

        Objects.requireNonNull(evenement);
        Objects.requireNonNull(expertise);

        if (evenement.dommages().euros() <= 1500) {
            return Optional.empty();
        }

        return Optional.of(
                expertise.demander(
                        evenement.dossierId(),
                        evenement.dommages(),
                        evenement.dateEvaluation()
                )
        );
    }
}
