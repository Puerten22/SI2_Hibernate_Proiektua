package eredua;

import eredua.domeinua.Gogokoa;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import java.util.Collections;
import java.util.List;

public class GogokoaHibernateDAO {

    public String ateraEmaila(Object erabiltzaileaObj) {
        if (erabiltzaileaObj == null) {
            return null;
        }
        try {
            var m = erabiltzaileaObj.getClass().getMethod("getEmail");
            Object val = m.invoke(erabiltzaileaObj);
            return (val != null) ? val.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public Integer ateraProduktuIda(Object produktuaObj) {
        if (produktuaObj == null) {
            return null;
        }
        String[] metodoIzenak = {"getSaleNumber", "getId"};
        for (String izena : metodoIzenak) {
            try {
                var m = produktuaObj.getClass().getMethod(izena);
                Object val = m.invoke(produktuaObj);
                if (val instanceof Number num) {
                    return num.intValue();
                }
                if (val != null) {
                    return Integer.parseInt(val.toString());
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public boolean gehituGogokoetara(Object erabiltzaileaObj, Object produktuaObj) {
        String email = ateraEmaila(erabiltzaileaObj);
        Integer prodId = ateraProduktuIda(produktuaObj);
        if (email == null || email.isBlank() || prodId == null) {
            return false;
        }
        if (badagoGogokoetan(erabiltzaileaObj, produktuaObj)) {
            return false;
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Gogokoa gogokoa = new Gogokoa(email, prodId);
            em.persist(gogokoa);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean kenduGogokoetatik(Long gogokoaId) {
        if (gogokoaId == null) {
            return false;
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Gogokoa gogokoa = em.find(Gogokoa.class, gogokoaId);
            if (gogokoa != null) {
                em.remove(gogokoa);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public boolean kenduErabiltzaileEtaProduktua(Object erabiltzaileaObj, Object produktuaObj) {
        String email = ateraEmaila(erabiltzaileaObj);
        Integer prodId = ateraProduktuIda(produktuaObj);
        if (email == null || email.isBlank() || prodId == null) {
            return false;
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            List<Gogokoa> zerrenda = em.createQuery(
                    "SELECT g FROM Gogokoa g WHERE g.erabiltzaileaEmail = :email AND g.produktuaId = :prodId",
                    Gogokoa.class)
                    .setParameter("email", email)
                    .setParameter("prodId", prodId)
                    .getResultList();
            for (Gogokoa g : zerrenda) {
                em.remove(g);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public List<Gogokoa> lortuErabiltzailearenGogokoak(Object erabiltzaileaObj) {
        String email = ateraEmaila(erabiltzaileaObj);
        if (email == null || email.isBlank()) {
            return Collections.emptyList();
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Gogokoa> query = em.createQuery(
                "SELECT g FROM Gogokoa g WHERE g.erabiltzaileaEmail = :email ORDER BY g.noizGehitua DESC",
                Gogokoa.class
            );
            query.setParameter("email", email);
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    public boolean badagoGogokoetan(Object erabiltzaileaObj, Object produktuaObj) {
        String email = ateraEmaila(erabiltzaileaObj);
        Integer prodId = ateraProduktuIda(produktuaObj);
        if (email == null || email.isBlank() || prodId == null) {
            return false;
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(g) FROM Gogokoa g WHERE g.erabiltzaileaEmail = :email AND g.produktuaId = :prodId",
                Long.class
            );
            query.setParameter("email", email);
            query.setParameter("prodId", prodId);
            Long kopurua = query.getSingleResult();
            return kopurua != null && kopurua > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
}