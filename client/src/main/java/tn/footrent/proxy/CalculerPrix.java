
package tn.footrent.proxy;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Java class for calculerPrix complex type</p>.
 * 
 * <p>The following schema fragment specifies the expected content contained within this class.</p>
 * 
 * <pre>{@code
 * <complexType name="calculerPrix">
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="terrainId" type="{http://www.w3.org/2001/XMLSchema}long"/>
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
@XmlType(name = "calculerPrix", propOrder = {
    "terrainId",
    "duree"
})
public class CalculerPrix {

    protected long terrainId;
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
