
package fr.td;

import fr.td.expertis.ExpertisAcl;
import fr.td.expertis.ReponseExpertis;

import fr.td.indemnisation.CalculFranchise;
import fr.td.indemnisation.DemanderExpertiseSiNecessaire;
import fr.td.indemnisation.DommagesEstimesEtResponsabiliteDeterminee;
import fr.td.indemnisation.Dossier;
import fr.td.indemnisation.DossierId;
import fr.td.indemnisation.Expertise;
import fr.td.indemnisation.ExpertiseDemandee;
import fr.td.indemnisation.Garantie;
import fr.td.indemnisation.IndemniteCalculee;
import fr.td.indemnisation.Montant;
import fr.td.indemnisation.PropositionIndemnisationContestee;
import fr.td.indemnisation.RapportExpertise;
import fr.td.indemnisation.Responsabilite;

import fr.td.paiementindemnites.PaiementIndemnite;

import java.time.LocalDate;
import java.util.Optional;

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

        titre("Assur'Auto - J1 et J2");

        // J1 - A4
        verifier("A4", "responsabilite : 0, 50 ou 100 %", () -> {
            attendu(0, new Responsabilite(0).pourcentage());
            attendu(50, new Responsabilite(50).pourcentage());
            attendu(100, new Responsabilite(100).pourcentage());

            refuse(() -> new Responsabilite(25));
        });

        // J1 - A8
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

        // J1 - A11
        verifier("A11", "une seule contestation de l'indemnite", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-2"));

            refuse(dossier::contesterIndemnite);

            dossier.calculerIndemniteVEI(
                    rapportVEI(),
                    new Montant(300)
            );

            dossier.contesterIndemnite();

            refuse(dossier::contesterIndemnite);
            attendu(true, dossier.dejaConteste());
        });

        // J2 - Evenement 1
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
                            rapportVEI(),
                            new Montant(300)
                    )
            );
        });

        // J2 - Evenement 2
        verifier("EV2", "PropositionIndemnisationContestee produit et refus", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-4"));

            refuse(dossier::contesterIndemnite);
            attendu(false, dossier.dejaConteste());

            dossier.calculerIndemniteVEI(
                    rapportVEI(),
                    new Montant(300)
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

        // J2 - ACL Expertis
        verifier("ACL", "Expertis : VEI et code inconnu", () -> {
            ExpertisAcl acl = new ExpertisAcl();

            attendu(
                    rapportVEI(),
                    acl.traduire(
                            new ReponseExpertis(3200, 4800, "VEI")
                    )
            );

            attendu(
                    new RapportExpertise(
                            new Montant(3200),
                            new Montant(1000),
                            false
                    ),
                    acl.traduire(
                            new ReponseExpertis(3200, 1000, null)
                    )
            );

            refuse(() -> acl.traduire(
                    new ReponseExpertis(3200, 4800, "INCONNU")
            ));
        });

        // J2 - Deux modeles Dossier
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


        // ============================================
        // JOUR 3 - ETAPE 2
        // ============================================

        titre("Assur'Auto - J3 Etape 2");

        // DOMAIN SERVICE - CAS COURANT
        verifier("FR1", "A5 : franchises du bareme", () -> {
            CalculFranchise calcul = new CalculFranchise();

            attendu(new Montant(300), calcul.calculer(
                    Garantie.TOUS_RISQUES,
                    new Responsabilite(100),
                    false,
                    false
            ));

            attendu(new Montant(500), calcul.calculer(
                    Garantie.VOL,
                    new Responsabilite(100),
                    false,
                    false
            ));

            attendu(new Montant(100), calcul.calculer(
                    Garantie.BRIS_DE_GLACE,
                    new Responsabilite(100),
                    false,
                    false
            ));
        });

        // DOMAIN SERVICE - CAS LIMITE
        verifier("FR2", "A5 et A6 : franchise nulle", () -> {
            CalculFranchise calcul = new CalculFranchise();

            attendu(new Montant(0), calcul.calculer(
                    Garantie.BRIS_DE_GLACE,
                    new Responsabilite(100),
                    false,
                    true
            ));

            attendu(new Montant(0), calcul.calculer(
                    Garantie.TOUS_RISQUES,
                    new Responsabilite(0),
                    true,
                    false
            ));
        });


        // ============================================
        // AGREGAT PRINCIPAL - REGLE A4
        // ============================================

        // A4 - Commande acceptee
        verifier("A4+", "evaluation acceptee : evenement produit", () -> {
            DossierId id = new DossierId("DIALLO-1");
            Dossier dossier = new Dossier(id);

            LocalDate date = LocalDate.of(2026, 11, 10);

            attendu(
                    new DommagesEstimesEtResponsabiliteDeterminee(
                            id,
                            new Montant(900),
                            new Responsabilite(50),
                            date
                    ),
                    dossier.enregistrerEvaluation(
                            new Montant(900),
                            50,
                            date
                    )
            );

            attendu(new Responsabilite(50), dossier.responsabilite());
        });

        // A4 - Commande refusee
        verifier("A4-", "evaluation refusee : etat inchange", () -> {
            Dossier dossier = new Dossier(new DossierId("DIALLO-2"));

            refuse(() -> dossier.enregistrerEvaluation(
                    new Montant(900),
                    25,
                    LocalDate.of(2026, 11, 10)
            ));

            attendu(null, dossier.responsabilite());
            attendu(null, dossier.dommagesEstimes());
        });


        // ============================================
        // AGREGAT PRINCIPAL - REGLE A8
        // ============================================

        // A8 - Commande acceptee
        verifier("A8+", "calcul VEI accepte : evenement produit", () -> {
            DossierId id = new DossierId("LAMBERT-6");
            Dossier dossier = new Dossier(id);

            attendu(
                    new IndemniteCalculee(
                            id,
                            new Montant(2900)
                    ),
                    dossier.calculerIndemniteVEI(
                            rapportVEI(),
                            new Montant(300)
                    )
            );
        });

        // A8 - Commande refusee
        verifier("A8-", "calcul VEI refuse : etat inchange", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-7"));

            // Vehicule non VEI
            refuse(() -> dossier.calculerIndemniteVEI(
                    new RapportExpertise(
                            new Montant(3200),
                            new Montant(1000),
                            false
                    ),
                    new Montant(300)
            ));

            // Franchise superieure a la valeur du vehicule
            refuse(() -> dossier.calculerIndemniteVEI(
                    rapportVEI(),
                    new Montant(3300)
            ));

            attendu(null, dossier.indemniteProposee());
        });


        // ============================================
        // AGREGAT PRINCIPAL - REGLE A11
        // ============================================

        // A11 - Commande acceptee
        verifier("A11+", "contestation acceptee : evenement produit", () -> {
            DossierId id = new DossierId("LAMBERT-8");
            Dossier dossier = new Dossier(id);

            dossier.calculerIndemniteVEI(
                    rapportVEI(),
                    new Montant(300)
            );

            attendu(
                    new PropositionIndemnisationContestee(
                            id,
                            new Montant(2900)
                    ),
                    dossier.contesterIndemnite()
            );
        });

        // A11 - Commande refusee
        verifier("A11-", "deuxieme contestation refusee : etat inchange", () -> {
            Dossier dossier = new Dossier(new DossierId("LAMBERT-9"));

            dossier.calculerIndemniteVEI(
                    rapportVEI(),
                    new Montant(300)
            );

            dossier.contesterIndemnite();

            refuse(dossier::contesterIndemnite);

            attendu(true, dossier.dejaConteste());
            attendu(new Montant(2900), dossier.indemniteProposee());
        });


        // ============================================
        // POLICY - REGLE A7
        // ============================================

        verifier("POL", "A7 : evenement d'expertise produit", () -> {
            DossierId id = new DossierId("LAMBERT-10");
            LocalDate date = LocalDate.of(2026, 11, 11);

            Dossier dossier = new Dossier(id);
            Expertise expertise = new Expertise(id);

            // La commande produit un evenement.
            DommagesEstimesEtResponsabiliteDeterminee evenement =
                    dossier.enregistrerEvaluation(
                            new Montant(4800),
                            100,
                            date
                    );

            // La policy declenche la demande d'expertise.
            attendu(
                    Optional.of(new ExpertiseDemandee(id, date)),
                    new DemanderExpertiseSiNecessaire().quand(
                            evenement,
                            expertise
                    )
            );

            attendu(true, expertise.demandeEnregistree());

            // Cas sous le seuil : aucune demande obligatoire.
            DossierId autreId = new DossierId("DIALLO-11");

            Dossier dossierSimple = new Dossier(autreId);
            Expertise autreExpertise = new Expertise(autreId);

            DommagesEstimesEtResponsabiliteDeterminee petitSinistre =
                    dossierSimple.enregistrerEvaluation(
                            new Montant(900),
                            50,
                            date
                    );

            attendu(
                    Optional.empty(),
                    new DemanderExpertiseSiNecessaire().quand(
                            petitSinistre,
                            autreExpertise
                    )
            );

            attendu(false, autreExpertise.demandeEnregistree());

            // En dessous de 1500 euros, l'expertise n'est
            // pas obligatoire, mais une demande reste possible.
            attendu(
                    new ExpertiseDemandee(autreId, date),
                    autreExpertise.demander(
                            autreId,
                            new Montant(900),
                            date
                    )
            );

            attendu(true, autreExpertise.demandeEnregistree());


            // A5 : M. Diallo est assure tous risques.
            Montant franchise = new CalculFranchise().calculer(
                    Garantie.TOUS_RISQUES,
                    new Responsabilite(50),
                    false,
                    false
            );

            attendu(new Montant(300), franchise);

        });

        verifier("A7-LIM", "seuil de 1500 euros", () -> {
            LocalDate date = LocalDate.of(2026, 11, 11);
            DemanderExpertiseSiNecessaire policy =
                    new DemanderExpertiseSiNecessaire();

            DossierId id1 = new DossierId("SEUIL-1500");
            Dossier dossier1 = new Dossier(id1);
            Expertise expertise1 = new Expertise(id1);

            var evenement1 = dossier1.enregistrerEvaluation(
                    new Montant(1500), 50, date
            );

            attendu(Optional.empty(), policy.quand(evenement1, expertise1));
            attendu(false, expertise1.demandeEnregistree());

            DossierId id2 = new DossierId("SEUIL-1501");
            Dossier dossier2 = new Dossier(id2);
            Expertise expertise2 = new Expertise(id2);

            var evenement2 = dossier2.enregistrerEvaluation(
                    new Montant(1501), 50, date
            );

            attendu(
                    Optional.of(new ExpertiseDemandee(id2, date)),
                    policy.quand(evenement2, expertise2)
            );
        });

        // SC1 : cas nominal - M. Diallo
        verifier("SC1", "M. Diallo : evaluation acceptee", () -> {
            DossierId id = new DossierId("DIALLO-SC1");
            Dossier dossier = new Dossier(id);
            Expertise expertise = new Expertise(id);

            LocalDate date = LocalDate.of(2026, 11, 10);

            // Enregistrer les dommages et la responsabilite
            DommagesEstimesEtResponsabiliteDeterminee evenement =
                    dossier.enregistrerEvaluation(
                            new Montant(900),
                            50,
                            date
                    );

            // Verifier l'evenement produit
            attendu(
                    new DommagesEstimesEtResponsabiliteDeterminee(
                            id,
                            new Montant(900),
                            new Responsabilite(50),
                            date
                    ),
                    evenement
            );

            // A7 : pas d'expertise obligatoire pour 900 euros
            attendu(
                    Optional.empty(),
                    new DemanderExpertiseSiNecessaire().quand(
                            evenement,
                            expertise
                    )
            );

            attendu(false, expertise.demandeEnregistree());
        });

        // SC2 : cas de refus - M. Lambert
        verifier("SC2", "M. Lambert : deuxieme contestation refusee", () -> {
            DossierId id = new DossierId("LAMBERT-SC2");
            Dossier dossier = new Dossier(id);

            LocalDate date = LocalDate.of(2026, 11, 9);

            // Enregistrer l'evaluation
            attendu(
                    new DommagesEstimesEtResponsabiliteDeterminee(
                            id,
                            new Montant(4800),
                            new Responsabilite(100),
                            date
                    ),
                    dossier.enregistrerEvaluation(
                            new Montant(4800),
                            100,
                            date
                    )
            );

            // A8 : calculer l'indemnite VEI
            attendu(
                    new IndemniteCalculee(id, new Montant(2900)),
                    dossier.calculerIndemniteVEI(
                            rapportVEI(),
                            new Montant(300)
                    )
            );

            // A11 : premiere contestation acceptee
            attendu(
                    new PropositionIndemnisationContestee(
                            id,
                            new Montant(2900)
                    ),
                    dossier.contesterIndemnite()
            );

            // A11 : deuxieme contestation refusee
            refuse(dossier::contesterIndemnite);

            // Le dossier n'a pas ete modifie par le refus
            attendu(true, dossier.dejaConteste());
            attendu(new Montant(2900), dossier.indemniteProposee());
        });


        // SC3 : M. Lambert - policy A7
        verifier("SC3", "M. Lambert : expertise demandee", () -> {
            DossierId id = new DossierId("LAMBERT-SC3");

            Dossier dossier = new Dossier(id);
            Expertise expertise = new Expertise(id);

            LocalDate date = LocalDate.of(2026, 11, 11);

            // 1. Commande sur l'agregat principal
            DommagesEstimesEtResponsabiliteDeterminee evenement =
                    dossier.enregistrerEvaluation(
                            new Montant(4800),
                            100,
                            date
                    );

            // 2. Evenement attendu
            attendu(
                    new DommagesEstimesEtResponsabiliteDeterminee(
                            id,
                            new Montant(4800),
                            new Responsabilite(100),
                            date
                    ),
                    evenement
            );

            // 3. La policy appelle Expertise.demander()
            // 4. Expertise produit l'evenement ExpertiseDemandee
            attendu(
                    Optional.of(new ExpertiseDemandee(id, date)),
                    new DemanderExpertiseSiNecessaire().quand(
                            evenement,
                            expertise
                    )
            );

            // 5. Verification de l'etat du second agregat
            attendu(true, expertise.demandeEnregistree());
        });


        verifier("EXP", "une expertise ne concerne pas un autre dossier", () -> {
            DossierId id = new DossierId("LAMBERT-EXP");
            Expertise expertise = new Expertise(id);

            refuse(() -> expertise.demander(
                    new DossierId("AUTRE-DOSSIER"),
                    new Montant(4800),
                    LocalDate.of(2026, 11, 11)
            ));

            attendu(false, expertise.demandeEnregistree());
        });



        bilan();
    }
}
