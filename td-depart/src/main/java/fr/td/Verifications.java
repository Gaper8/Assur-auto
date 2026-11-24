
package fr.td;

import fr.td.gestionDossierSinistre.Dossier;
import fr.td.indemnisation.DossierId;
import fr.td.indemnisation.Montant;
import fr.td.indemnisation.Responsabilite;

import static fr.td.Verificateur.*;

public class Verifications {

    public static void main(String[] args) {

        titre("Assur'Auto - Jour 1");

        verifier("A4", "la responsabilite est de 0, 50 ou 100 %", () -> {

            attendu(0, new Responsabilite(0).pourcentage());
            attendu(50, new Responsabilite(50).pourcentage());
            attendu(100, new Responsabilite(100).pourcentage());

            refuse(() -> new Responsabilite(25));
        });

        verifier("A8", "un vehicule VEI est indemnise a sa valeur expert moins la franchise", () -> {

            Dossier dossier = new Dossier(new DossierId("LAMBERT-1"));

            Montant indemnite = dossier.proposerIndemniteVEI(
                    new Montant(4800),
                    new Montant(3200),
                    new Montant(300)
            );

            attendu(new Montant(2900), indemnite);

            refuse(() -> dossier.proposerIndemniteVEI(
                    new Montant(1000),
                    new Montant(3200),
                    new Montant(300)
            ));
        });

        verifier("A11", "un assure ne peut contester une indemnite qu'une seule fois", () -> {

            Dossier dossier = new Dossier(new DossierId("LAMBERT-2"));

            refuse(dossier::contesterIndemnite);

            dossier.proposerIndemniteVEI(
                    new Montant(4800),
                    new Montant(3200),
                    new Montant(300)
            );

            dossier.contesterIndemnite();

            refuse(dossier::contesterIndemnite);
        });

        bilan();
    }
}
