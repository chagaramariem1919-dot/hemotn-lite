package tn.hemotn.lite.repository;

import jakarta.persistence.EntityManager;
import tn.hemotn.lite.model.Centre;
import tn.hemotn.lite.model.Poche;

import java.util.List;

/**
 * Accès à la table poche : Create, Read, Update, Delete.
 * Chaque écriture se fait dans une transaction : validée (commit) si tout va bien, annulée (rollback) sinon.
 */
public class PocheRepository {

    /** READ : toutes les poches, triées par date de péremption (la plus proche d'abord). */
    public List<Poche> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Poche p ORDER BY p.datePeremption", Poche.class).getResultList();
        } finally {
            em.close();
        }
    }

    /** READ : une poche par son identifiant. Retourne null si absente. */
    public Poche findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Poche.class, id);
        } finally {
            em.close();
        }
    }

    /** READ : une poche par son numéro (ex : PS-0012). Retourne null si absente. */
    public Poche findByNumero(String numero) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Poche> res = em.createQuery("SELECT p FROM Poche p WHERE p.numero = :numero", Poche.class)
                    .setParameter("numero", numero)
                    .getResultList();
            return res.isEmpty() ? null : res.get(0);
        } finally {
            em.close();
        }
    }

    /** CREATE (si id est null) ou UPDATE (si id existe). */
    public Poche save(Poche poche) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            // on recharge le centre depuis la base (objet complet, utilisable après fermeture)
            if (poche.getCentre() != null && poche.getCentre().getId() != null) {
                poche.setCentre(em.find(Centre.class, poche.getCentre().getId()));            }
            Poche resultat;
            if (poche.getId() == null) {
                em.persist(poche);
                resultat = poche;
            } else {
                resultat = em.merge(poche);
            }
            em.getTransaction().commit();
            return resultat;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /** DELETE : retourne true si la poche existait. */
    public boolean deleteById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Poche p = em.find(Poche.class, id);
            if (p != null) em.remove(p);
            em.getTransaction().commit();
            return p != null;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}