
package fr.td.indemnisation;

import java.time.LocalDate;
import java.util.Objects;

public class Expertise {

    private final DossierId dossierId;
    private boolean demandeEnregistree;

    public Expertise(DossierId dossierId) {
        this.dossierId = Objects.requireNonNull(dossierId);
    }

    // A7 : demande automatique pour des dommages > 1500 euros.
    public ExpertiseDemandee demander(
            DossierId dossierConcerne,
            Montant dommages,
            LocalDate date) {

        Objects.requireNonNull(dossierConcerne);
        Objects.requireNonNull(dommages);
        Objects.requireNonNull(date);

        if (!dossierId.equals(dossierConcerne)) {
            throw new IllegalArgumentException(
                    "Dossier d'expertise different."
            );
        }

        if (dommages.euros() <= 1500) {
            throw new IllegalArgumentException(
                    "A7 : expertise non obligatoire pour ces dommages."
            );
        }

        demandeEnregistree = true;

        return new ExpertiseDemandee(dossierId, date);
    }

    public boolean demandeEnregistree() {
        return demandeEnregistree;
    }
}
