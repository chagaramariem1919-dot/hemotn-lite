package tn.hemotn.lite.service;

import tn.hemotn.lite.model.Poche;
import tn.hemotn.lite.repository.CentreRepository;
import tn.hemotn.lite.repository.JpaUtil;

import java.time.LocalDate;
import java.util.Map;

/** Test de l'étape 5A : les 3 règles métier et les contrôles. À supprimer à la fin du projet. */
public class TestService {

    public static void main(String[] args) {
        PocheService service = new PocheService();
        CentreRepository centres = new CentreRepository();

        System.out.println("=== Règle 1 : compatibilité ABO/Rh ===");
        System.out.println("O- donne à AB+ : " + service.estCompatible("O-", "AB+"));  // true
        System.out.println("A+ donne à O+  : " + service.estCompatible("A+", "O+"));   // false (ABO)
        System.out.println("B+ donne à B-  : " + service.estCompatible("B+", "B-"));   // false (Rh)
        System.out.println("A- donne à AB+ : " + service.estCompatible("A-", "AB+"));  // true

        System.out.println("=== Règle 2 : péremption à 42 jours ===");
        System.out.println("Prélevée le 2026-12-05, périme le " + service.calculerPeremption(LocalDate.of(2026, 12, 5)));
        System.out.println("PS-0015 utilisable : " + service.estUtilisable(service.trouverParNumero("PS-0015")));  // true
        System.out.println("PS-0017 utilisable : " + service.estUtilisable(service.trouverParNumero("PS-0017")));  // false

        System.out.println("=== Règle 3 : stock de Tunis (alerte si < 3) ===");
        Map<String, Integer> stock = service.stockParGroupe(centres.findByCode("CNTS-TUN").getId());
        for (Map.Entry<String, Integer> e : stock.entrySet()) {
            String etat = service.enAlerte(e.getValue()) ? "ALERTE" : "OK";
            System.out.printf("%-4s: %d  %s%n", e.getKey(), e.getValue(), etat);
        }

        System.out.println("=== Contrôles à la création ===");
        // Nettoyage si un ancien test a laissé PS-9998
        Poche ancienne = service.trouverParNumero("PS-9998");
        if (ancienne != null) service.supprimer(ancienne.getId());

        try {
            service.creer(new Poche("PS-9998", "O-", 600, LocalDate.now(), centres.findByCode("CNTS-TUN")));
        } catch (IllegalArgumentException e) {
            System.out.println("Volume 600 refusé : " + e.getMessage());
        }

        Poche creee = service.creer(new Poche("PS-9998", "O-", 450, LocalDate.now(), centres.findByCode("CNTS-TUN")));
        System.out.println("Créée : " + creee);   // péremption calculée automatiquement
        System.out.println("Supprimée : " + service.supprimer(creee.getId()));

        JpaUtil.fermer();
    }
}