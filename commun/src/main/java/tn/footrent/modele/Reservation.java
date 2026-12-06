package tn.footrent.modele;
import java.math.BigDecimal;
public record Reservation(long id, long terrainId, String nomClient, String date,
                          String heureDebut, int duree, BigDecimal prixTotal) {}