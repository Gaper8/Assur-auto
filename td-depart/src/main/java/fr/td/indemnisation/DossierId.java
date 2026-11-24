package fr.td.indemnisation;

public record DossierId(String valeur) {

    public DossierId {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Un dossier doit avoir un identifiant."
            );
        }
    }
}
