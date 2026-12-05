package tn.hemotn.lite.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Point d'accès unique à JPA.
 * La fabrique (EntityManagerFactory) est créée une seule fois au démarrage,
 * puis chaque opération ouvre son propre EntityManager.
 */
public final class JpaUtil {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("hemotnLitePU");

    private JpaUtil() {
    }

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    public static void fermer() {
        EMF.close();
    }
}