
package fr.td.indemnisation;

import java.time.LocalDate;

public record ExpertiseDemandee(
        DossierId dossierId,
        LocalDate dateDemande) {}
