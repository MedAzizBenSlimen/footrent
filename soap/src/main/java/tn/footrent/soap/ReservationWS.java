package tn.footrent.soap;

import jakarta.jws.WebService;
import tn.footrent.metier.*;

@WebService(endpointInterface="tn.footrent.soap.IReservationWS", serviceName="ReservationService",
    portName="ReservationPort", targetNamespace="https://footrent.tn/soap")
public class ReservationWS implements IReservationWS {
    private final FootRentService service = new FootRentService();

    @Override
    public DevisReservation calculerPrix(long terrainId, int duree) throws ReservationFault {
        try {
            var devis = service.calculerPrix(terrainId, duree);
            return new DevisReservation(devis.terrain().nom(), devis.terrain().prixHoraire(), duree, devis.total());
        } catch (Erreur e) {
            throw new ReservationFault(e.getMessage(), e.statut());
        }
    }

    @Override
    public boolean verifierDisponibilite(long terrainId, String date, String heureDebut, int duree)
            throws ReservationFault {
        try {
            return service.disponible(terrainId, date, heureDebut, duree);
        } catch (Erreur e) {
            throw new ReservationFault(e.getMessage(), e.statut());
        }
    }
}