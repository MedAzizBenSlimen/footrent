
package tn.footrent.proxy;

import java.math.BigDecimal;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Java class for devisReservation complex type</p>.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.</p>
 * 
 * <pre>{@code
 * <complexType name="devisReservation">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="nomTerrain" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="prixHoraire" type="{http://www.w3.org/2001/XMLSchema}decimal" minOccurs="0"/>
 *         <element name="duree" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *         <element name="prixTotal" type="{http://www.w3.org/2001/XMLSchema}decimal" minOccurs="0"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "devisReservation", propOrder = {
    "nomTerrain",
    "prixHoraire",
    "duree",
    "prixTotal"
})
public class DevisReservation {

    protected String nomTerrain;
    protected BigDecimal prixHoraire;
    protected int duree;
    protected BigDecimal prixTotal;

    /**
     * Gets the value of the nomTerrain property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getNomTerrain() {
        return nomTerrain;
    }

    /**
     * Sets the value of the nomTerrain property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setNomTerrain(String value) {
        this.nomTerrain = value;
    }

    /**
     * Gets the value of the prixHoraire property.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getPrixHoraire() {
        return prixHoraire;
    }

    /**
     * Sets the value of the prixHoraire property.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setPrixHoraire(BigDecimal value) {
        this.prixHoraire = value;
    }

    /**
     * Gets the value of the duree property.
     * 
     */
    public int getDuree() {
        return duree;
    }

    /**
     * Sets the value of the duree property.
     * 
     */
    public void setDuree(int value) {
        this.duree = value;
    }

    /**
     * Gets the value of the prixTotal property.
     * 
     * @return
     *     possible object is
     *     {@link BigDecimal }
     *     
     */
    public BigDecimal getPrixTotal() {
        return prixTotal;
    }

    /**
     * Sets the value of the prixTotal property.
     * 
     * @param value
     *     allowed object is
     *     {@link BigDecimal }
     *     
     */
    public void setPrixTotal(BigDecimal value) {
        this.prixTotal = value;
    }

}
