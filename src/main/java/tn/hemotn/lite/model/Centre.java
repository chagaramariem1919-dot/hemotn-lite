package tn.hemotn.lite.model;

import jakarta.persistence.*;

/**
 * Centre de transfusion sanguine (ex : CRTS de Sfax).
 * Table MySQL : centre. Données en lecture seule dans HemoTN Lite.
 */
@Entity
@Table(name = "centre")
public class Centre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "nom", nullable = false, length = 120)
    private String nom;

    @Column(name = "ville", nullable = false, length = 50)
    private String ville;

    public Centre() {
    }

    public Centre(String code, String nom, String ville) {
        this.code = code;
        this.nom = nom;
        this.ville = ville;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    @Override
    public String toString() {
        return code + " (" + ville + ")";
    }
}