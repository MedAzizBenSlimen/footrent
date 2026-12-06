
package tn.footrent.proxy;

import javax.xml.namespace.QName;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the tn.footrent.proxy package. 
 * <p>An ObjectFactory allows you to programmatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private static final QName _ReservationFault_QNAME = new QName("https://footrent.tn/soap", "ReservationFault");
    private static final QName _CalculerPrix_QNAME = new QName("https://footrent.tn/soap", "calculerPrix");
    private static final QName _CalculerPrixResponse_QNAME = new QName("https://footrent.tn/soap", "calculerPrixResponse");
    private static final QName _DevisReservation_QNAME = new QName("https://footrent.tn/soap", "devisReservation");
    private static final QName _VerifierDisponibilite_QNAME = new QName("https://footrent.tn/soap", "verifierDisponibilite");
    private static final QName _VerifierDisponibiliteResponse_QNAME = new QName("https://footrent.tn/soap", "verifierDisponibiliteResponse");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: tn.footrent.proxy
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link Detail }
     * 
     * @return
     *     the new instance of {@link Detail }
     */
    public Detail createDetail() {
        return new Detail();
    }

    /**
     * Create an instance of {@link CalculerPrix }
     * 
     * @return
     *     the new instance of {@link CalculerPrix }
     */
    public CalculerPrix createCalculerPrix() {
        return new CalculerPrix();
    }

    /**
     * Create an instance of {@link CalculerPrixResponse }
     * 
     * @return
     *     the new instance of {@link CalculerPrixResponse }
     */
    public CalculerPrixResponse createCalculerPrixResponse() {
        return new CalculerPrixResponse();
    }

    /**
     * Create an instance of {@link DevisReservation }
     * 
     * @return
     *     the new instance of {@link DevisReservation }
     */
    public DevisReservation createDevisReservation() {
        return new DevisReservation();
    }

    /**
     * Create an instance of {@link VerifierDisponibilite }
     * 
     * @return
     *     the new instance of {@link VerifierDisponibilite }
     */
    public VerifierDisponibilite createVerifierDisponibilite() {
        return new VerifierDisponibilite();
    }

    /**
     * Create an instance of {@link VerifierDisponibiliteResponse }
     * 
     * @return
     *     the new instance of {@link VerifierDisponibiliteResponse }
     */
    public VerifierDisponibiliteResponse createVerifierDisponibiliteResponse() {
        return new VerifierDisponibiliteResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link Detail }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link Detail }{@code >}
     */
    @XmlElementDecl(namespace = "https://footrent.tn/soap", name = "ReservationFault")
    public JAXBElement<Detail> createReservationFault(Detail value) {
        return new JAXBElement<>(_ReservationFault_QNAME, Detail.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CalculerPrix }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link CalculerPrix }{@code >}
     */
    @XmlElementDecl(namespace = "https://footrent.tn/soap", name = "calculerPrix")
    public JAXBElement<CalculerPrix> createCalculerPrix(CalculerPrix value) {
        return new JAXBElement<>(_CalculerPrix_QNAME, CalculerPrix.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link CalculerPrixResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link CalculerPrixResponse }{@code >}
     */
    @XmlElementDecl(namespace = "https://footrent.tn/soap", name = "calculerPrixResponse")
    public JAXBElement<CalculerPrixResponse> createCalculerPrixResponse(CalculerPrixResponse value) {
        return new JAXBElement<>(_CalculerPrixResponse_QNAME, CalculerPrixResponse.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link DevisReservation }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link DevisReservation }{@code >}
     */
    @XmlElementDecl(namespace = "https://footrent.tn/soap", name = "devisReservation")
    public JAXBElement<DevisReservation> createDevisReservation(DevisReservation value) {
        return new JAXBElement<>(_DevisReservation_QNAME, DevisReservation.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link VerifierDisponibilite }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link VerifierDisponibilite }{@code >}
     */
    @XmlElementDecl(namespace = "https://footrent.tn/soap", name = "verifierDisponibilite")
    public JAXBElement<VerifierDisponibilite> createVerifierDisponibilite(VerifierDisponibilite value) {
        return new JAXBElement<>(_VerifierDisponibilite_QNAME, VerifierDisponibilite.class, null, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link VerifierDisponibiliteResponse }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link VerifierDisponibiliteResponse }{@code >}
     */
    @XmlElementDecl(namespace = "https://footrent.tn/soap", name = "verifierDisponibiliteResponse")
    public JAXBElement<VerifierDisponibiliteResponse> createVerifierDisponibiliteResponse(VerifierDisponibiliteResponse value) {
        return new JAXBElement<>(_VerifierDisponibiliteResponse_QNAME, VerifierDisponibiliteResponse.class, null, value);
    }

}
