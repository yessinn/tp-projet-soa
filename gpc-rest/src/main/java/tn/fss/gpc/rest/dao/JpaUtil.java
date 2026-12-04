package tn.fss.gpc.rest.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Point d'accès unique à JPA : une EntityManagerFactory pour toute l'application,
 * un EntityManager (et une transaction) par opération.
 *
 * Connexion modifiable sans recompiler : variables d'environnement DB_URL, DB_USER, DB_PASSWORD
 * (ou propriétés système -Ddb.url, -Ddb.user, -Ddb.password).
 */
public final class JpaUtil {

    private static volatile EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static EntityManagerFactory factory() {
        if (emf == null) {
            synchronized (JpaUtil.class) {
                if (emf == null) {
                    Map<String, Object> props = new HashMap<>();
                    put(props, "jakarta.persistence.jdbc.url", "DB_URL", "db.url");
                    put(props, "jakarta.persistence.jdbc.user", "DB_USER", "db.user");
                    put(props, "jakarta.persistence.jdbc.password", "DB_PASSWORD", "db.password");
                    emf = Persistence.createEntityManagerFactory("gpcPU", props);
                }
            }
        }
        return emf;
    }

    private static void put(Map<String, Object> props, String cle, String env, String sys) {
        String v = System.getProperty(sys, System.getenv(env));
        if (v != null) {
            props.put(cle, v);
        }
    }

    /** Lecture seule : ouvre un EntityManager, exécute, ferme. */
    public static <T> T lire(Function<EntityManager, T> action) {
        EntityManager em = factory().createEntityManager();
        try {
            return action.apply(em);
        } finally {
            em.close();
        }
    }

    /** Écriture : même chose dans une transaction (commit si tout va bien, rollback sinon). */
    public static <T> T ecrire(Function<EntityManager, T> action) {
        EntityManager em = factory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T res = action.apply(em);
            tx.commit();
            return res;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public static void fermer() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
