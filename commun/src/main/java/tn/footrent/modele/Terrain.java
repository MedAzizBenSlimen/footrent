package tn.footrent.modele;
import java.math.BigDecimal;
public record Terrain(long id, String nom, String type, BigDecimal prixHoraire, boolean actif) {}