package eredua.beans;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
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

@Named("ErosiBean")
@ViewScoped
public class ErosiBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String searchText = "";
    private List<Sale> salesList;
    private Sale selectedSale;

    @Inject
    private MarketBean marketBean;

    @PostConstruct
    public void init() {
        searchSales();
    }

    public void searchSales() {
        ProduktuaHibernateDAO dao = new ProduktuaHibernateDAO();
        List<Produktua> produktuak = dao.bilatuProduktuak(this.searchText == null ? "" : this.searchText);

        this.salesList = new ArrayList<Sale>();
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
            s.setErosita(p.isErosita());
            s.setEroslea(p.getEroslea());

            this.salesList.add(s);
        }

        if (this.salesList.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Ez da produkturik aurkitu bilaketa horrekin.", null));
        }
    }

    public String selectSale(Sale sale) {
        this.selectedSale = sale;
        return "xehetasunak";
    }

    public String atzera() {
        if (marketBean.getLogeatutakoErabiltzailea() != null) {
            return "profila";
        } else {
            return "index";
        }
    }

    public String getSearchText() { return searchText; }
    public void setSearchText(String searchText) { this.searchText = searchText; }

    public List<Sale> getSalesList() { return salesList; }
    public void setSalesList(List<Sale> salesList) { this.salesList = salesList; }

    public Sale getSelectedSale() { return selectedSale; }
    public void setSelectedSale(Sale selectedSale) { this.selectedSale = selectedSale; }
}