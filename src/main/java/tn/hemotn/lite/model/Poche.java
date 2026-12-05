package tn.hemotn.lite.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Poche de sang (entité principale du CRUD).
 * Table MySQL : poche. Chaque poche appartient à un centre.
 */
@Entity
@Table(name = "poche")
public class Poche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 10)
    private String numero;              // format PS-0001

    @Column(name = "groupe_sanguin", nullable = false, length = 3)
    private String groupeSanguin;       // A+, A-, B+, B-, AB+, AB-, O+, O-

    @Column(name = "volume", nullable = false)
    private int volume;                 // entre 250 et 500 ml

    @Column(name = "date_prelevement", nullable = false)
    private LocalDate datePrelevement;

    @Column(name = "date_peremption", nullable = false)
    private LocalDate datePeremption;   // date de prélèvement + 42 jours

    @Column(name = "statut", nullable = false, length = 20)
    private String statut;              // DISPONIBLE ou UTILISEE

    @ManyToOne(optional = false)
    @JoinColumn(name = "centre_id", nullable = false)
    private Centre centre;              // plusieurs poches -> un centre

    public Poche() {
    }

    public Poche(String numero, String groupeSanguin, int volume, LocalDate datePrelevement, Centre centre) {
        this.numero = numero;
        this.groupeSanguin = groupeSanguin;
        this.volume = volume;
        this.datePrelevement = datePrelevement;
        this.centre = centre;
        this.statut = "DISPONIBLE";
    }

    /** Règle de péremption : une poche est expirée si sa date de péremption est dépassée. */
    public boolean isExpiree() {
        return datePeremption != null && datePeremption.isBefore(LocalDate.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }

    public int getVolume() { return volume; }
    public void setVolume(int volume) { this.volume = volume; }

    public LocalDate getDatePrelevement() { return datePrelevement; }
    public void setDatePrelevement(LocalDate datePrelevement) { this.datePrelevement = datePrelevement; }

    public LocalDate getDatePeremption() { return datePeremption; }
    public void setDatePeremption(LocalDate datePeremption) { this.datePeremption = datePeremption; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Centre getCentre() { return centre; }
    public void setCentre(Centre centre) { this.centre = centre; }

    @Override
    public String toString() {
        return numero + " " + groupeSanguin + " " + volume + "ml, péremption " + datePeremption
                + (isExpiree() ? " [EXPIRÉE]" : "") + ", " + statut + ", " + centre;
    }
}