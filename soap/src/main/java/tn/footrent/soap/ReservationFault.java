package tn.footrent.soap;

import jakarta.xml.ws.WebFault;

@WebFault(name = "ReservationFault", targetNamespace = "https://footrent.tn/soap")
public class ReservationFault extends Exception {
    private final Detail detail;

    public ReservationFault(String message, int statut) {
        super(message);
        detail = new Detail();
        detail.statut = statut;
    }

    public Detail getFaultInfo() { return detail; }

    public static class Detail {
        public int statut;
    }
}