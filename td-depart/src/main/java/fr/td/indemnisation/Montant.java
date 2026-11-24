package fr.td.indemnisation;

public record Montant(int euros) {

    public Montant {
        if (euros < 0) {
            throw new IllegalArgumentException(
                    "Un montant ne peut pas etre negatif."
            );
        }
    }
}
