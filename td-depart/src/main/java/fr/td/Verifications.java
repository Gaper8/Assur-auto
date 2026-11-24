
package fr.td;

import fr.td.expertis.ExpertisAcl;
import fr.td.expertis.ReponseExpertis;

import fr.td.indemnisation.Dossier;
import fr.td.indemnisation.DossierId;
import fr.td.indemnisation.IndemniteCalculee;
import fr.td.indemnisation.Montant;
import fr.td.indemnisation.PropositionIndemnisationContestee;
import fr.td.indemnisation.RapportExpertise;
import fr.td.indemnisation.Responsabilite;

import fr.td.paiementindemnites.PaiementIndemnite;

import static fr.td.Verificateur.*;

public class Verifications {

    private static RapportExpertise rapportVEI() {
        return new RapportExpertise(
                new Montant(3200),
                new Montant(4800),
                true
        );
    }

    public static void main(String[] args) {

        titre("Assur'Auto - Jour 1 et Jour 2");

        // J1 : A4
        verifier("A4", "responsabilite : 0, 50 ou 100 %", () -> {
            attendu(0, new Responsabilite(0).pourcentage());
            attendu(50, new Responsabilite(50).pourcentage());
            attendu(100, new Responsabilite(100).pourcentage());

            refuse(() -> new Responsabilite(25));
        });

        // J1 : A8
        verifier("A8", "indemnite VEI : valeur expert moins franchise", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-1"));

            IndemniteCalculee evenement = dossier.calculerIndemniteVEI(
                    rapportVEI(),
                    new Montant(300)
            );

            attendu(new Montant(2900), evenement.montant());

            refuse(() -> dossier.calculerIndemniteVEI(
                    new RapportExpertise(
                            new Montant(3200),
                            new Montant(1000),
                            false
                    ),
                    new Montant(300)
            ));

            attendu(new Montant(2900), dossier.indemniteProposee());
        });

        // J1 : A11
        verifier("A11", "une seule contestation de l'indemnite", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-2"));

            refuse(dossier::contesterIndemnite);

            dossier.calculerIndemniteVEI(
                    rapportVEI(), new Montant(300)
            );

            dossier.contesterIndemnite();

            refuse(dossier::contesterIndemnite);
            attendu(true, dossier.dejaConteste());
        });

        // J2 : evenement 1
        verifier("EV1", "IndemniteCalculee produit et refus sans changement", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-3"));

            attendu(null, dossier.indemniteProposee());

            refuse(() -> dossier.calculerIndemniteVEI(
                    new RapportExpertise(
                            new Montant(3200),
                            new Montant(1000),
                            false
                    ),
                    new Montant(300)
            ));

            attendu(null, dossier.indemniteProposee());

            attendu(
                    new IndemniteCalculee(
                            new DossierId("LAMBERT-3"),
                            new Montant(2900)
                    ),
                    dossier.calculerIndemniteVEI(
                            rapportVEI(), new Montant(300)
                    )
            );
        });

        // J2 : evenement 2
        verifier("EV2", "PropositionIndemnisationContestee produit et refus sans changement", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-4"));

            refuse(dossier::contesterIndemnite);
            attendu(false, dossier.dejaConteste());

            dossier.calculerIndemniteVEI(
                    rapportVEI(), new Montant(300)
            );

            attendu(
                    new PropositionIndemnisationContestee(
                            new DossierId("LAMBERT-4"),
                            new Montant(2900)
                    ),
                    dossier.contesterIndemnite()
            );

            refuse(dossier::contesterIndemnite);
            attendu(true, dossier.dejaConteste());
            attendu(new Montant(2900), dossier.indemniteProposee());
        });

        // J2 : ACL Expertis
        verifier("ACL", "Expertis : VEI, sans VEI et code inconnu", () -> {
            ExpertisAcl acl = new ExpertisAcl();

            attendu(
                    rapportVEI(),
                    acl.traduire(new ReponseExpertis(
                            3200, 4800, "VEI"
                    ))
            );

            attendu(
                    new RapportExpertise(
                            new Montant(3200),
                            new Montant(1000),
                            false
                    ),
                    acl.traduire(new ReponseExpertis(
                            3200, 1000, null
                    ))
            );

            refuse(() -> acl.traduire(
                    new ReponseExpertis(3200, 4800, "INCONNU")
            ));
        });

        // J2 : deux modeles differents du meme concept
        verifier("CTX", "deux modeles Dossier independants", () -> {

            fr.td.gestiondossiersinistre.Dossier suivi =
                    new fr.td.gestiondossiersinistre.Dossier("LAMBERT-5");

            Dossier indemnisation =
                    new Dossier(new DossierId("LAMBERT-5"));

            suivi.affecterGestionnaire("Antoine Rey");

            attendu("Antoine Rey", suivi.gestionnaire());

            refuse(() -> suivi.affecterGestionnaire("Autre gestionnaire"));

            attendu("Antoine Rey", suivi.gestionnaire());
            attendu(null, indemnisation.indemniteProposee());

            attendu(false, new PaiementIndemnite(false, 2900).paye());
        });

        bilan();
    }
}
