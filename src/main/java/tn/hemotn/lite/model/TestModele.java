package tn.hemotn.lite.model;

import java.time.LocalDate;

/** Test de l'étape 2 : création d'objets en mémoire, sans MySQL. À supprimer à la fin du projet. */
public class TestModele {

    public static void main(String[] args) {
        Centre sfax = new Centre("CRTS-SFX", "Centre Régional de Transfusion Sanguine de Sfax", "Sfax");

        Poche recente = new Poche("PS-0001", "O-", 450, LocalDate.now().minusDays(10), sfax);
        recente.setDatePeremption(recente.getDatePrelevement().plusDays(42));

        Poche ancienne = new Poche("PS-0002", "A+", 400, LocalDate.now().minusDays(50), sfax);
        ancienne.setDatePeremption(ancienne.getDatePrelevement().plusDays(42));

        System.out.println(recente);
        System.out.println(ancienne);
        System.out.println("PS-0001 expirée ? " + recente.isExpiree());   // attendu : false
        System.out.println("PS-0002 expirée ? " + ancienne.isExpiree());  // attendu : true
    }
}