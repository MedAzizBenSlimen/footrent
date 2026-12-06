package tn.footrent.soap;

import jakarta.xml.ws.Endpoint;
import java.util.concurrent.CountDownLatch;

public class ServeurSoap {
    public static void main(String[] args) throws InterruptedException {
        String adresse = "http://localhost:8081/footrent/soap";
        Endpoint endpoint = Endpoint.publish(adresse, new ReservationWS());
        Runtime.getRuntime().addShutdownHook(new Thread(endpoint::stop));
        System.out.println("WSDL : " + adresse + "?wsdl");
        new CountDownLatch(1).await();
    }
}