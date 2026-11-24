package fr.td.indemnisation;

public record Responsabilite(int pourcentage) {

    public Responsabilite {
        if (pourcentage != 0
                && pourcentage != 50
                && pourcentage != 100) {

            throw new IllegalArgumentException(
                    "A4 : responsabilite autorisee : 0, 50 ou 100 %."
            );
        }
    }
}
