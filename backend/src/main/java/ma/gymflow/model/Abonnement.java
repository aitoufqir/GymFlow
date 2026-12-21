package ma.gymflow.model;

import java.math.BigDecimal;

/** Offre d'abonnement disponible dans le club. */
public class Abonnement {
    private int id;
    private String nom;
    private int dureeMois;
    private BigDecimal prix;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getDureeMois() { return dureeMois; }
    public void setDureeMois(int dureeMois) { this.dureeMois = dureeMois; }
    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
}
