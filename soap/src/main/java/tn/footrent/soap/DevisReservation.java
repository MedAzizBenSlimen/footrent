package tn.footrent.soap;

import jakarta.xml.bind.annotation.*;
import java.math.BigDecimal;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"nomTerrain", "prixHoraire", "duree", "prixTotal"})
public class DevisReservation {
    private String nomTerrain;
    private BigDecimal prixHoraire;
    private int duree;
    private BigDecimal prixTotal;

    public DevisReservation() {}

    public DevisReservation(String nomTerrain, BigDecimal prixHoraire, int duree, BigDecimal prixTotal) {
        this.nomTerrain = nomTerrain;
        this.prixHoraire = prixHoraire;
        this.duree = duree;
        this.prixTotal = prixTotal;
    }
}