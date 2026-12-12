package eredua.beans;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import domain.Sale;
import domain.Seller;
import eredua.ProduktuaHibernateDAO;
import eredua.domeinua.Produktua;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("DataBilaketaBean")
@ViewScoped
public class DataBilaketaBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Date pubDate;
    private List<Sale> salesList;
    private Sale selectedSale;

    @Inject
    private MarketBean marketBean;

    @Inject
    private ProduktuaBean produktuaBean;

    @PostConstruct
    public void init() {
        this.salesList = new ArrayList<Sale>();
    }

    public void searchSales() {
        this.salesList = new ArrayList<Sale>();

        if (this.pubDate == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Aukeratu data bat bilatzeko.", null));
            return;
        }

        ProduktuaHibernateDAO dao = new ProduktuaHibernateDAO();
        List<Produktua> produktuak = dao.bilatuDataArabera(this.pubDate);

        for (Produktua p : produktuak) {
            File f = (p.getFileName() != null && !p.getFileName().trim().isEmpty())
                    ? new File(p.getFileName().trim())
                    : null;

            Seller seller = null;
            if (p.getSaltzailea() != null) {
                seller = new Seller(
                    p.getSaltzailea().getEmail(),
                    p.getSaltzailea().getIzena(),
                    p.getSaltzailea().getPasahitza()
                );
            }

            Sale s = new Sale(
                p.getTitle(),
                p.getDescription(),
                p.getStatus(),
                p.getPrice(),
                p.getPubDate(),
                f,
                seller
            );
            s.setSaleNumber(p.getId());

            this.salesList.add(s);
        }

        if (this.salesList.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Ez da produkturik aurkitu data horrekin.", null));
        }
    }

    public String selectSale(Sale sale) {
        this.selectedSale = sale;
        if (this.produktuaBean != null) {
            this.produktuaBean.setSelectedSale(sale);
        }
        return "xehetasunak";
    }

    public String atzera() {
        if (marketBean.getLogeatutakoErabiltzailea() != null) {
            return "profila";
        } else {
            return "index";
        }
    }

    public Date getPubDate() { return pubDate; }
    public void setPubDate(Date pubDate) { this.pubDate = pubDate; }

    public List<Sale> getSalesList() { return salesList; }
    public void setSalesList(List<Sale> salesList) { this.salesList = salesList; }

    public Sale getSelectedSale() { return selectedSale; }
    public void setSelectedSale(Sale selectedSale) { this.selectedSale = selectedSale; }
}