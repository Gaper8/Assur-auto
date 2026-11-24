
package fr.td.indemnisation;

import java.time.LocalDate;

public record DommagesEstimesEtResponsabiliteDeterminee(
        DossierId dossierId,
        Montant dommages,
        Responsabilite responsabilite,
        LocalDate dateEvaluation) {}
