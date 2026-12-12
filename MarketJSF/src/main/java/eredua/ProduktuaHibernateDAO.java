package eredua;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import eredua.domeinua.Erabiltzailea;
import eredua.domeinua.Produktua;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class ProduktuaHibernateDAO {

    public boolean badagoProduktuaSalgai(String title, String description) {
        if (title == null || description == null) {
            return false;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> q = em.createQuery(
                "SELECT COUNT(p) FROM Produktua p WHERE LOWER(p.title) = :t AND LOWER(p.description) = :d AND (p.erosita = false OR p.erosita IS NULL)",
                Long.class);
            q.setParameter("t", title.trim().toLowerCase());
            q.setParameter("d", description.trim().toLowerCase());
            return q.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public void gordeProduktua(String title, String description, int status, float price,
                              Date pubDate, String fileName, String saltzaileEmaila) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Produktua p = new Produktua();
            p.setTitle(title);
            p.setDescription(description);
            p.setStatus(status);
            p.setPrice(price);
            p.setPubDate(pubDate);
            p.setFileName(fileName);
            p.setErosita(false);
            p.setEroslea(null);

            if (saltzaileEmaila != null) {
                Erabiltzailea saltzailea = em.find(Erabiltzailea.class, saltzaileEmaila);
                p.setSaltzailea(saltzailea);
            }

            em.persist(p);
            em.getTransaction().commit();
            System.out.println("MariaDB-n gordeta: " + title);
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public List<Produktua> bilatuProduktuak(String desc) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String filter = (desc == null) ? "" : desc.trim().toLowerCase();
            TypedQuery<Produktua> q = em.createQuery(
                "SELECT p FROM Produktua p WHERE LOWER(p.title) LIKE :desc AND (p.erosita = false OR p.erosita IS NULL)",
                Produktua.class);
            q.setParameter("desc", "%" + filter + "%");
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Produktua> bilatuDataArabera(Date data) {
        if (data == null) {
            return new ArrayList<>();
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Calendar hasiera = Calendar.getInstance();
            hasiera.setTime(data);
            hasiera.set(Calendar.HOUR_OF_DAY, 0);
            hasiera.set(Calendar.MINUTE, 0);
            hasiera.set(Calendar.SECOND, 0);
            hasiera.set(Calendar.MILLISECOND, 0);

            Calendar bukaera = (Calendar) hasiera.clone();
            bukaera.add(Calendar.DAY_OF_MONTH, 1);

            TypedQuery<Produktua> q = em.createQuery(
                "SELECT p FROM Produktua p WHERE p.pubDate >= :hasiera AND p.pubDate < :bukaera ORDER BY p.id DESC",
                Produktua.class);
            q.setParameter("hasiera", hasiera.getTime());
            q.setParameter("bukaera", bukaera.getTime());
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public boolean markatuErosita(Integer id, String title, String description, String erosleEmaila) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Produktua p = null;
            if (id != null) {
                p = em.find(Produktua.class, id);
            }
            if (p == null) {
                TypedQuery<Produktua> q = em.createQuery(
                    "SELECT p FROM Produktua p WHERE p.title = :t AND p.description = :d AND (p.erosita = false OR p.erosita IS NULL)",
                    Produktua.class);
                q.setParameter("t", title);
                q.setParameter("d", description);
                List<Produktua> emaitzak = q.getResultList();
                if (!emaitzak.isEmpty()) {
                    p = emaitzak.get(0);
                }
            }

            if (p == null || p.isErosita()) {
                em.getTransaction().rollback();
                return false;
            }

            p.setErosita(true);
            p.setEroslea(erosleEmaila);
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