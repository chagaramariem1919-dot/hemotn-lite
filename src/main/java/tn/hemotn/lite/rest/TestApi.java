package tn.hemotn.lite.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Étape 8 : tests du CRUD REST avec le client HTTP inclus dans Java.
 * Le serveur Main doit être lancé avant. À supprimer à la fin du projet.
 */
public class TestApi {

    private static final String API = "http://localhost:8080/api";
    // Notre serveur Grizzly parle HTTP/1.1 : on l'indique au client (sinon il propose HTTP/2)
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        nettoyer();   // si un ancien test a laissé PS-0021, on la supprime

        envoyer("1. GET centres", "GET", "/centres", null);

        // CREATE : la péremption n'est pas envoyée, le service la calcule (règle 2)
        HttpResponse<String> rep = envoyer("2. POST PS-0021", "POST", "/poches", """
                {"numero":"PS-0021","groupeSanguin":"O-","volume":450,
                 "datePrelevement":"2026-12-05","centre":{"id":3}}""");
        if (rep.statusCode() != 201) {
            System.out.println("Création échouée : test arrêté. Regardez la console du serveur (onglet Main).");
            return;
        }
        long id = JSON.readTree(rep.body()).get("id").asLong();
        System.out.println("   Location : " + rep.headers().firstValue("Location").orElse("-"));

        envoyer("3. GET poche créée", "GET", "/poches/" + id, null);
        envoyer("4. GET stock Sfax (O- passe à 1)", "GET", "/stock/3", null);

        envoyer("5. PUT volume 400 + UTILISEE", "PUT", "/poches/" + id, """
                {"numero":"PS-0021","groupeSanguin":"O-","volume":400,
                 "datePrelevement":"2026-12-05","statut":"UTILISEE","centre":{"id":3}}""");

        envoyer("6. POST numéro en double", "POST", "/poches", """
                {"numero":"PS-0021","groupeSanguin":"A+","volume":450,
                 "datePrelevement":"2026-12-05","centre":{"id":3}}""");
        envoyer("7. POST groupe C+", "POST", "/poches", """
                {"numero":"PS-0022","groupeSanguin":"C+","volume":450,
                 "datePrelevement":"2026-12-05","centre":{"id":3}}""");
        envoyer("8. POST volume 600", "POST", "/poches", """
                {"numero":"PS-0022","groupeSanguin":"A+","volume":600,
                 "datePrelevement":"2026-12-05","centre":{"id":3}}""");
        envoyer("9. POST date future", "POST", "/poches", """
                {"numero":"PS-0022","groupeSanguin":"A+","volume":450,
                 "datePrelevement":"2030-01-01","centre":{"id":3}}""");

        envoyer("10. DELETE", "DELETE", "/poches/" + id, null);
        envoyer("11. GET après suppression", "GET", "/poches/" + id, null);
        envoyer("12. DELETE à nouveau", "DELETE", "/poches/" + id, null);
    }

    /** Envoie une requête HTTP, affiche le code de retour et le corps de la réponse. */
    private static HttpResponse<String> envoyer(String titre, String methode, String chemin, String json)
            throws Exception {
        HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create(API + chemin));
        if (json != null) {
            requete.header("Content-Type", "application/json")
                    .method(methode, HttpRequest.BodyPublishers.ofString(json));
        } else {
            requete.method(methode, HttpRequest.BodyPublishers.noBody());
        }
        HttpResponse<String> rep = HTTP.send(requete.build(), HttpResponse.BodyHandlers.ofString());
        System.out.println(titre + " -> " + rep.statusCode());
        if (!rep.body().isEmpty()) {
            System.out.println("   " + rep.body());
        }
        return rep;
    }

    /** Supprime PS-0021 si elle existe déjà, pour que le test soit rejouable. */
    private static void nettoyer() throws Exception {
        HttpResponse<String> rep = HTTP.send(
                HttpRequest.newBuilder(URI.create(API + "/poches")).build(),
                HttpResponse.BodyHandlers.ofString());
        for (JsonNode p : JSON.readTree(rep.body())) {
            if ("PS-0021".equals(p.get("numero").asText())) {
                HTTP.send(HttpRequest.newBuilder(URI.create(API + "/poches/" + p.get("id").asLong()))
                        .DELETE().build(), HttpResponse.BodyHandlers.discarding());
            }
        }
    }
}