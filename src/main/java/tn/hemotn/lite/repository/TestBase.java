package tn.hemotn.lite.repository;

import tn.hemotn.lite.model.Centre;
import tn.hemotn.lite.model.Poche;

import java.time.LocalDate;

/** Test de l'étape 3 : lecture et CRUD sur MySQL. À supprimer à la fin du projet. */
public class TestBase {

    public static void main(String[] args) {
        CentreRepository centres = new CentreRepository();
        PocheRepository poches = new PocheRepository();

        // Nettoyage : si un ancien test a laissé PS-9999, on la supprime
        Poche ancienne = poches.findByNumero("PS-9999");
        if (ancienne != null) {
            poches.deleteById(ancienne.getId());
            System.out.println("(ancienne poche de test PS-9999 supprimée)");
        }

        System.out.println("=== Lecture ===");
        System.out.println("Centres : " + centres.findAll().size());   // attendu : 3
        System.out.println("Poches  : " + poches.findAll().size());    // attendu : 20
        System.out.println("PS-0017 : " + poches.findByNumero("PS-0017"));  // attendu : [EXPIRÉE]

        System.out.println("=== CRUD ===");
        Centre sfax = centres.findByCode("CRTS-SFX");
        Poche test = new Poche("PS-9999", "O-", 450, LocalDate.now(), sfax);
        test.setDatePeremption(LocalDate.now().plusDays(42));

        test = poches.save(test);                                     // CREATE
        System.out.println("Créée    : " + test + " (id " + test.getId() + ")");

        test.setVolume(400);
        poches.save(test);                                            // UPDATE
        System.out.println("Modifiée : " + poches.findById(test.getId()));

        boolean supprimee = poches.deleteById(test.getId());          // DELETE
        System.out.println("Supprimée : " + supprimee + ", relue : " + poches.findById(test.getId()));

        JpaUtil.fermer();
    }
}