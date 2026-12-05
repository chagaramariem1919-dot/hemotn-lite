package tn.hemotn.lite.repository;

import jakarta.persistence.EntityManager;
import tn.hemotn.lite.model.Centre;

import java.util.List;

/** Accès à la table centre (lecture seule). */
public class CentreRepository {

    public List<Centre> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Centre c ORDER BY c.id", Centre.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Centre findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Centre.class, id);
        } finally {
            em.close();
        }
    }

    /** Recherche par code (ex : CRTS-SFX), utilisée par le service SOAP. Retourne null si absent. */
    public Centre findByCode(String code) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Centre> res = em.createQuery("SELECT c FROM Centre c WHERE c.code = :code", Centre.class)
                    .setParameter("code", code)
                    .getResultList();
            return res.isEmpty() ? null : res.get(0);
        } finally {
            em.close();
        }
    }
}