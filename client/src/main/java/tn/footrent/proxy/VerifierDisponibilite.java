
package tn.footrent.proxy;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Java class for verifierDisponibilite complex type</p>.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.</p>
 * 
 * <pre>{@code
 * <complexType name="verifierDisponibilite">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="terrainId" type="{http://www.w3.org/2001/XMLSchema}long"/>
 *         <element name="date" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="heureDebut" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/>
 *         <element name="duree" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "verifierDisponibilite", propOrder = {
    "terrainId",
    "date",
    "heureDebut",
    "duree"
})
public class VerifierDisponibilite {

    protected long terrainId;
    protected String date;
    protected String heureDebut;
    protected int duree;

    /**
     * Gets the value of the terrainId property.
     * 
     */
    public long getTerrainId() {
        return terrainId;
    }

    /**
     * Sets the value of the terrainId property.
     * 
     */
    public void setTerrainId(long value) {
        this.terrainId = value;
    }

    /**
     * Gets the value of the date property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getDate() {
        return date;
    }

    /**
     * Sets the value of the date property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setDate(String value) {
        this.date = value;
    }

    /**
     * Gets the value of the heureDebut property.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getHeureDebut() {
        return heureDebut;
    }

    /**
     * Sets the value of the heureDebut property.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setHeureDebut(String value) {
        this.heureDebut = value;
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

}
