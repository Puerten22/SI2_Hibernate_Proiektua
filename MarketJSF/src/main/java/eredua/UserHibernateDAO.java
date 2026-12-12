package eredua;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import eredua.domeinua.Erabiltzailea;

public class UserHibernateDAO {

    /**
     * Erabiltzailea MariaDB datu-basean bilatzen du (Hibernate bidez)
     * korreoa eta pasahitza bat datozen egiaztatzeko.
     */
    public Erabiltzailea login(String email, String pasahitza) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            TypedQuery<Erabiltzailea> q = em.createQuery(
                "SELECT e FROM Erabiltzailea e WHERE e.email = :email AND e.pasahitza = :pass",
                Erabiltzailea.class);
            q.setParameter("email", email);
            q.setParameter("pass", pasahitza);
            
            Erabiltzailea erab = q.getSingleResult();
            em.getTransaction().commit();
            return erab;
        } catch (NoResultException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            return null;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Erabiltzaile berri bat txertatzen du MariaDB datu-basean (Hibernate bidez),
     * aurretik korreo hori existitzen ez bada.
     */
    public boolean register(String email, String izena, String pasahitza) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            
            
            if (em.find(Erabiltzailea.class, email) != null) {
                em.getTransaction().rollback();
                return false;
            }
            
            Erabiltzailea berria = new Erabiltzailea();
            berria.setEmail(email);
            berria.setIzena(izena);
            berria.setPasahitza(pasahitza);

            em.persist(berria);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
}