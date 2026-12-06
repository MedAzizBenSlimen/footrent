package tn.footrent.client;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.WebServiceException;
import tn.footrent.proxy.*;

public class SoapClient {
    private IReservationWS port() {
        var contrat = getClass().getResource("/contrat/reservation.wsdl");
        var port = new ReservationService(contrat).getReservationPort();
        var contexte = ((BindingProvider) port).getRequestContext();
        contexte.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY,
            System.getProperty("footrent.soap", "http://localhost:8081/footrent/soap"));
        contexte.put("com.sun.xml.ws.connect.timeout", 4000);
        contexte.put("com.sun.xml.ws.request.timeout", 8000);
        return port;
    }

    public DevisReservation devis(long id, int duree) throws Exception {
        try { return port().calculerPrix(id, duree); }
        catch (WebServiceException e) { throw new IllegalStateException("Service SOAP indisponible ou délai dépassé.", e); }
    }

    public boolean disponible(long id, String date, String heure, int duree) throws Exception {
        try { return port().verifierDisponibilite(id, date, heure, duree); }
        catch (WebServiceException e) { throw new IllegalStateException("Service SOAP indisponible ou délai dépassé.", e); }
    }
}