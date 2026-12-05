package tn.hemotn.lite;

import jakarta.xml.ws.Endpoint;
import org.glassfish.grizzly.http.server.CLStaticHttpHandler;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import tn.hemotn.lite.service.PocheService;
import tn.hemotn.lite.soap.BanqueSangSoap;

import java.net.URI;

/** Lanceur de HemoTN Lite : interface web + API REST (port 8080) et service SOAP (port 8081). */
public class Main {

    public static final String URL_REST = "http://localhost:8080/api/";
    public static final String URL_SOAP = "http://localhost:8081/hemotn/soap";

    public static void main(String[] args) throws InterruptedException {
        // 1. Vérifie la connexion MySQL dès le démarrage
        int nbCentres = new PocheService().listerCentres().size();
        System.out.println("Connexion MySQL OK : " + nbCentres + " centres");

        // 2. API REST : Jersey sur le serveur Grizzly
        ResourceConfig config = new ResourceConfig()
                .packages("tn.hemotn.lite.rest")      // ressources + JacksonConfig + ErreurMetierMapper
                .register(JacksonFeature.class);      // JSON avec Jackson
        HttpServer serveurRest = GrizzlyHttpServerFactory.createHttpServer(URI.create(URL_REST), config);

        // 3. Page web : fichiers de src/main/resources/web servis sur http://localhost:8080/
        serveurRest.getServerConfiguration().addHttpHandler(
                new CLStaticHttpHandler(Main.class.getClassLoader(), "web/"), "/");

        // 4. Service SOAP : JAX-WS
        Endpoint.publish(URL_SOAP, new BanqueSangSoap());

        System.out.println("Interface web : http://localhost:8080/");
        System.out.println("API REST      : " + URL_REST + "poches");
        System.out.println("Service SOAP  : " + URL_SOAP + "?wsdl");
        System.out.println("(bouton rouge Stop pour arrêter)");

        // 5. Le programme reste actif tant qu'on ne l'arrête pas
        Thread.currentThread().join();
    }
}