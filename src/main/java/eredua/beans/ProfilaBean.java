package eredua.beans;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import eredua.JPAUtil;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

@Named("ProfilaBean")
@SessionScoped
public class ProfilaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private MarketBean marketBean;

    @Inject
    private ProduktuaBean produktuaBean;

    public String getErabiltzaileKorreoa() {
        if (marketBean != null && marketBean.getLogeatutakoErabiltzailea() != null) {
            return marketBean.getLogeatutakoErabiltzailea().getEmail();
        }
        return "";
    }

    public List<Object> getErositakoProduktuak() {
        String korreoa = getErabiltzaileKorreoa();
        if (korreoa == null || korreoa.isBlank()) {
            return new ArrayList<>();
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Produktua p WHERE p.eroslea = :korreoa", Object.class)
                    .setParameter("korreoa", korreoa)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Object> getNireSalgaiProduktuak() {
        String korreoa = getErabiltzaileKorreoa();
        if (korreoa == null || korreoa.isBlank()) {
            return new ArrayList<>();
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Produktua p WHERE p.saltzailea.email = :korreoa",
                    Object.class)
                    .setParameter("korreoa", korreoa)
                    .getResultList();
        } catch (Exception e) {
            try {
                return em.createQuery(
                        "SELECT p FROM Produktua p WHERE p.saltzaileaEmail = :korreoa",
                        Object.class)
                        .setParameter("korreoa", korreoa)
                        .getResultList();
            } catch (Exception ex) {
                ex.printStackTrace();
                return new ArrayList<>();
            }
        } finally {
            em.close();
        }
    }

    public boolean erositaDago(Object sale) {
        if (sale == null) {
            return false;
        }
        for (String getter : new String[]{"isErosita", "getErosita"}) {
            try {
                var m = sale.getClass().getMethod(getter);
                Object val = m.invoke(sale);
                if (val instanceof Boolean b) {
                    return b;
                }
                if (val != null) {
                    return Boolean.parseBoolean(val.toString());
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    public void ezabatuSalmenta(Object sale) {
        if (sale == null || erositaDago(sale)) {
            return;
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Object managed = em.merge(sale);
            if (erositaDago(managed)) {
                tx.rollback();
                return;
            }

            Object idVal = null;
            for (String getter : new String[]{"getId", "getSaleNumber"}) {
                try {
                    var m = managed.getClass().getMethod(getter);
                    idVal = m.invoke(managed);
                    if (idVal != null) {
                        break;
                    }
                } catch (Exception ignored) {
                }
            }

            if (idVal != null) {
                try {
                    Integer prodIdInt = (idVal instanceof Number num)
                            ? num.intValue()
                            : Integer.parseInt(idVal.toString());
                    em.createQuery("DELETE FROM Gogokoa g WHERE g.produktuaId = :pid")
                            .setParameter("pid", prodIdInt)
                            .executeUpdate();
                } catch (Exception ignored) {
                }
            }

            em.remove(managed);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public String egoeraEtiketa(Object sale) {
        if (sale == null) {
            return "";
        }
        try {
            var method = sale.getClass().getMethod("getStatus");
            Object val = method.invoke(sale);
            if (val != null) {
                int egoera = Integer.parseInt(val.toString());
                switch (egoera) {
                    case 1:
                        return "berria";
                    case 2:
                        return "ia berria";
                    case 3:
                        return "erabilia";
                    default:
                        return "ezezaguna";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    public String irudiaBase64(Object sale) {
        if (sale == null || produktuaBean == null) {
            return null;
        }
        try {
            var method = sale.getClass().getMethod("getFileName");
            Object val = method.invoke(sale);
            if (val != null) {
                return produktuaBean.irudiaFitxategitikBase64(val.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String saioaItxi() {
        if (marketBean != null) {
            marketBean.setLogeatutakoErabiltzailea(null);
        }
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "index?faces-redirect=true";
    }
}