package tn.hemotn.lite.service;

import tn.hemotn.lite.model.Centre;
import tn.hemotn.lite.model.Poche;
import tn.hemotn.lite.repository.CentreRepository;
import tn.hemotn.lite.repository.PocheRepository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Logique métier de HemoTN Lite : les 3 règles et les contrôles de données.
 * Utilisée par le service SOAP et par l'API REST (aucune règle n'est dupliquée).
 */
public class PocheService {

    public static final List<String> GROUPES = List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    public static final List<String> STATUTS = List.of("DISPONIBLE", "UTILISEE");
    public static final int DUREE_CONSERVATION_JOURS = 42;
    public static final int SEUIL_ALERTE = 3;

    private final PocheRepository poches = new PocheRepository();
    private final CentreRepository centres = new CentreRepository();

    // ===================== Règle 1 : compatibilité ABO / Rh =====================

    /** true si une poche du groupe "donneur" peut être transfusée à un patient du groupe "receveur". */
    public boolean estCompatible(String donneur, String receveur) {
        verifierGroupe(donneur);
        verifierGroupe(receveur);

        String aboDonneur = donneur.substring(0, donneur.length() - 1);   // "AB+" -> "AB"
        String aboReceveur = receveur.substring(0, receveur.length() - 1);

        // ABO : O donne à tous, AB reçoit de tous, sinon même lettre
        boolean aboOk = aboDonneur.equals("O") || aboReceveur.equals("AB") || aboDonneur.equals(aboReceveur);
        // Rh : un donneur négatif convient à tous, un donneur positif seulement à un receveur positif
        boolean rhOk = donneur.endsWith("-") || receveur.endsWith("+");

        return aboOk && rhOk;
    }

    // ===================== Règle 2 : péremption à 42 jours =====================

    public LocalDate calculerPeremption(LocalDate datePrelevement) {
        return datePrelevement.plusDays(DUREE_CONSERVATION_JOURS);
    }

    /** Une poche est utilisable si elle est disponible ET non expirée. */
    public boolean estUtilisable(Poche p) {
        return "DISPONIBLE".equals(p.getStatut()) && !p.isExpiree();
    }

    // ===================== Règle 3 : alerte de stock =====================

    /** Nombre de poches utilisables par groupe sanguin pour un centre (les 8 groupes, même à 0). */
    public Map<String, Integer> stockParGroupe(Long centreId) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        for (String g : GROUPES) {
            stock.put(g, 0);
        }
        for (Poche p : poches.findAll()) {
            if (p.getCentre().getId().equals(centreId) && estUtilisable(p)) {
                stock.merge(p.getGroupeSanguin(), 1, Integer::sum);
            }
        }
        return stock;
    }

    public boolean enAlerte(int nombrePoches) {
        return nombrePoches < SEUIL_ALERTE;
    }

    // ===================== Lecture =====================

    public List<Poche> lister() {
        return poches.findAll();
    }

    public Poche trouver(Long id) {
        return poches.findById(id);
    }

    public Poche trouverParNumero(String numero) {
        return poches.findByNumero(numero);
    }

    public List<Centre> listerCentres() {
        return centres.findAll();
    }

    public Centre trouverCentre(Long id) {
        return centres.findById(id);
    }

    // ===================== Écriture (avec contrôles) =====================

    /** Création : le statut est DISPONIBLE et la péremption est calculée automatiquement (règle 2). */
    public Poche creer(Poche p) {
        if (p.getId() != null) {
            throw new IllegalArgumentException("L'identifiant est attribué automatiquement : ne pas le fournir");
        }
        valider(p);
        if (poches.findByNumero(p.getNumero()) != null) {
            throw new IllegalArgumentException("Le numéro " + p.getNumero() + " existe déjà");
        }
        p.setStatut("DISPONIBLE");
        p.setDatePeremption(calculerPeremption(p.getDatePrelevement()));
        return poches.save(p);
    }

    /** Modification : retourne null si la poche n'existe pas. */
    public Poche modifier(Long id, Poche donnees) {
        Poche existante = poches.findById(id);
        if (existante == null) {
            return null;
        }
        valider(donnees);
        Poche memeNumero = poches.findByNumero(donnees.getNumero());
        if (memeNumero != null && !memeNumero.getId().equals(id)) {
            throw new IllegalArgumentException("Le numéro " + donnees.getNumero() + " existe déjà");
        }
        if (donnees.getStatut() != null) {
            if (!STATUTS.contains(donnees.getStatut())) {
                throw new IllegalArgumentException("Statut invalide : " + donnees.getStatut());
            }
            existante.setStatut(donnees.getStatut());
        }
        existante.setNumero(donnees.getNumero());
        existante.setGroupeSanguin(donnees.getGroupeSanguin());
        existante.setVolume(donnees.getVolume());
        existante.setDatePrelevement(donnees.getDatePrelevement());
        existante.setDatePeremption(calculerPeremption(donnees.getDatePrelevement()));
        existante.setCentre(donnees.getCentre());
        return poches.save(existante);
    }

    public boolean supprimer(Long id) {
        return poches.deleteById(id);
    }

    /** Transfert d'une poche utilisable vers un autre centre (utilisé par SOAP). */
    public Poche transferer(String numero, String codeCentreDestination) {
        Poche p = poches.findByNumero(numero);
        if (p == null) {
            throw new IllegalArgumentException("Poche introuvable : " + numero);
        }
        if (!estUtilisable(p)) {
            throw new IllegalStateException("La poche " + numero + " est expirée ou déjà utilisée");
        }
        Centre destination = centres.findByCode(codeCentreDestination);
        if (destination == null) {
            throw new IllegalArgumentException("Centre inconnu : " + codeCentreDestination);
        }
        if (destination.getId().equals(p.getCentre().getId())) {
            throw new IllegalArgumentException("La poche est déjà dans le centre " + codeCentreDestination);
        }
        p.setCentre(destination);
        return poches.save(p);
    }

    // ===================== Contrôles des données =====================

    /** Mêmes règles que le XSD et que les contraintes MySQL. */
    private void valider(Poche p) {
        if (p.getNumero() == null || !p.getNumero().matches("PS-\\d{4}")) {
            throw new IllegalArgumentException("Numéro invalide : format attendu PS-0000");
        }
        verifierGroupe(p.getGroupeSanguin());
        if (p.getVolume() < 250 || p.getVolume() > 500) {
            throw new IllegalArgumentException("Le volume doit être entre 250 et 500 ml");
        }
        if (p.getDatePrelevement() == null || p.getDatePrelevement().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date de prélèvement absente ou dans le futur");
        }
        if (p.getCentre() == null || p.getCentre().getId() == null || centres.findById(p.getCentre().getId()) == null) {
            throw new IllegalArgumentException("Centre inconnu");
        }
    }

    private void verifierGroupe(String groupe) {
        if (!GROUPES.contains(groupe)) {
            throw new IllegalArgumentException("Groupe sanguin invalide : " + groupe);
        }
    }
}