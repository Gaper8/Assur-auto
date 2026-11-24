
package fr.td.gestiondossiersinistre;

import java.util.Objects;

public class Dossier {

    private final String identifiant;
    private String gestionnaire;

    public Dossier(String identifiant) {
        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "Identifiant de dossier obligatoire."
            );
        }
        this.identifiant = identifiant;
    }

    // A15 : un dossier conserve le meme gestionnaire.
    public void affecterGestionnaire(String gestionnaire) {
        if (gestionnaire == null || gestionnaire.isBlank()) {
            throw new IllegalArgumentException(
                    "Gestionnaire obligatoire."
            );
        }

        if (this.gestionnaire != null) {
            throw new IllegalStateException(
                    "A15 : gestionnaire deja affecte."
            );
        }

        this.gestionnaire = gestionnaire;
    }

    public String gestionnaire() {
        return gestionnaire;
    }

    public String identifiant() {
        return identifiant;
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Dossier dossier
                && Objects.equals(identifiant, dossier.identifiant);
    }

    @Override
    public int hashCode() {
        return identifiant.hashCode();
    }
}
