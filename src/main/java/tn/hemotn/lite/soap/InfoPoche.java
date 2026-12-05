package tn.hemotn.lite.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;
import tn.hemotn.lite.model.Poche;

/**
 * Fiche d'une poche renvoyée par le service SOAP.
 * JAXB transforme automatiquement cet objet en XML (et inversement côté client).
 * On n'envoie pas directement l'entité JPA : ce DTO fixe un contrat XML simple et stable.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "infoPoche",
        propOrder = {"numero", "groupeSanguin", "volume", "datePeremption", "statut", "centre", "utilisable"})
public class InfoPoche {

    private String numero;
    private String groupeSanguin;
    private int volume;
    private String datePeremption;   // format ISO : 2027-01-12
    private String statut;
    private String centre;           // code du centre : CRTS-SFX
    private boolean utilisable;      // disponible ET non expirée (règle 2)

    /** Constructeur vide obligatoire pour JAXB. */
    public InfoPoche() {
    }

    public static InfoPoche depuis(Poche p, boolean utilisable) {
        InfoPoche info = new InfoPoche();
        info.numero = p.getNumero();
        info.groupeSanguin = p.getGroupeSanguin();
        info.volume = p.getVolume();
        info.datePeremption = p.getDatePeremption().toString();
        info.statut = p.getStatut();
        info.centre = p.getCentre().getCode();
        info.utilisable = utilisable;
        return info;
    }

    public String getNumero() { return numero; }
    public String getGroupeSanguin() { return groupeSanguin; }
    public int getVolume() { return volume; }
    public String getDatePeremption() { return datePeremption; }
    public String getStatut() { return statut; }
    public String getCentre() { return centre; }
    public boolean isUtilisable() { return utilisable; }
}