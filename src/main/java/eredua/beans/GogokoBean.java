package eredua.beans;

import eredua.GogokoaHibernateDAO;
import eredua.JPAUtil;
import eredua.domeinua.Gogokoa;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

@Named("gogokoBean")
@ViewScoped
public class GogokoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private MarketBean marketBean;

    private final GogokoaHibernateDAO gogokoaDAO = new GogokoaHibernateDAO();
    private List<Gogokoa> gogokoak;

    private Object unekoErabiltzailea() {
        return (marketBean != null) ? marketBean.getLogeatutakoErabiltzailea() : null;
    }

    @PostConstruct
    public void init() {
        kargatuGogokoak();
    }

    public void kargatuGogokoak() {
        Object erabiltzailea = unekoErabiltzailea();
        if (erabiltzailea != null) {
            gogokoak = gogokoaDAO.lortuErabiltzailearenGogokoak(erabiltzailea);
        } else {
            gogokoak = Collections.emptyList();
        }
    }

    public String joanGogokoetara() {
        kargatuGogokoak();
        return "gogoko?faces-redirect=true";
    }

    public void aldatuGogokoa(Object produktuaObj) {
        if (dagoGogokoetan(produktuaObj)) {
            kenduProduktutik(produktuaObj);
        } else {
            gehitu(produktuaObj);
        }
    }

    public void gehitu(Object produktuaObj) {
        Object erabiltzailea = unekoErabiltzailea();
        if (erabiltzailea == null || produktuaObj == null) {
            return;
        }

        boolean ondo = gogokoaDAO.gehituGogokoetara(erabiltzailea, produktuaObj);
        if (ondo) {
            kargatuGogokoak();
        }
    }

    public void kenduProduktutik(Object produktuaObj) {
        Object erabiltzailea = unekoErabiltzailea();
        if (erabiltzailea == null || produktuaObj == null) {
            return;
        }

        boolean ondo = gogokoaDAO.kenduErabiltzaileEtaProduktua(erabiltzailea, produktuaObj);
        if (ondo) {
            kargatuGogokoak();
        }
    }

    public void kendu(Gogokoa gogokoa) {
        if (gogokoa == null || gogokoa.getId() == null) {
            return;
        }

        boolean ondo = gogokoaDAO.kenduGogokoetatik(gogokoa.getId());
        if (ondo) {
            kargatuGogokoak();
        }
    }

    public boolean dagoGogokoetan(Object produktuaObj) {
        return gogokoaDAO.badagoGogokoetan(unekoErabiltzailea(), produktuaObj);
    }

    public Object bilatuProduktua(Integer prodId) {
        if (prodId == null) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Object prod = em.createQuery("SELECT p FROM Produktua p WHERE p.id = :id", Object.class)
                    .setParameter("id", prodId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
            if (prod == null) {
                prod = em.createQuery("SELECT p FROM Produktua p WHERE p.saleNumber = :id", Object.class)
                        .setParameter("id", prodId)
                        .getResultStream()
                        .findFirst()
                        .orElse(null);
            }
            return prod;
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    public boolean erositaDago(Integer prodId) {
        Object prod = bilatuProduktua(prodId);
        if (prod == null) {
            return false;
        }
        String[] metodoak = {"isErosita", "getErosita"};
        for (String izena : metodoak) {
            try {
                var m = prod.getClass().getMethod(izena);
                Object val = m.invoke(prod);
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

    public String produktuaEremua(Integer prodId, String... getterAukerak) {
        Object prod = bilatuProduktua(prodId);
        if (prod == null || getterAukerak == null) {
            return "";
        }
        for (String getterIzena : getterAukerak) {
            try {
                var m = prod.getClass().getMethod(getterIzena);
                Object val = m.invoke(prod);
                if (val != null) {
                    return val.toString();
                }
            } catch (Exception ignored) {
            }
        }
        return "";
    }

    public List<Gogokoa> getGogokoak() {
        if (gogokoak == null) {
            kargatuGogokoak();
        }
        return gogokoak;
    }

    public void setGogokoak(List<Gogokoa> gogokoak) {
        this.gogokoak = gogokoak;
    }
}