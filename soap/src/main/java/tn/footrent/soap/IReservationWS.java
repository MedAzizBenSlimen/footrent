package tn.footrent.soap;

import jakarta.jws.*;

@WebService(targetNamespace = "https://footrent.tn/soap")
public interface IReservationWS {
    @WebMethod DevisReservation calculerPrix(@WebParam(name="terrainId") long terrainId,
        @WebParam(name="duree") int duree) throws ReservationFault;

    @WebMethod boolean verifierDisponibilite(@WebParam(name="terrainId") long terrainId,
        @WebParam(name="date") String date, @WebParam(name="heureDebut") String heureDebut,
        @WebParam(name="duree") int duree) throws ReservationFault;
}