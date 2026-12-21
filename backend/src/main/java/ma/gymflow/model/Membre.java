package ma.gymflow.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Adhérent inscrit à GymFlow. */
public class Membre {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String sexe;
    private int abonnementDureeMois;
    private BigDecimal abonnementPrix;
    private String forfait;
    private LocalDate dateInscription;
    private String statut;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public int getAbonnementDureeMois() {
        return abonnementDureeMois;
    }

    public void setAbonnementDureeMois(int abonnementDureeMois) {
        this.abonnementDureeMois = abonnementDureeMois;
    }

    public BigDecimal getAbonnementPrix() {
        return abonnementPrix;
    }

    public void setAbonnementPrix(BigDecimal abonnementPrix) {
        this.abonnementPrix = abonnementPrix;
    }

    public String getForfait() {
        return forfait;
    }

    public void setForfait(String forfait) {
        this.forfait = forfait;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
