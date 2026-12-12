package eredua.beans;

import java.io.File;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import domain.Sale;
import eredua.ProduktuaHibernateDAO;
import eredua.domeinua.Erabiltzailea;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;

@Named("ProduktuaBean")
@SessionScoped
public class ProduktuaBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Sale selectedSale;

    @Inject
    private MarketBean marketBean;

    private File lortuSrcWebappImagesDir(FacesContext ctx) {
        if (ctx == null) {
            return null;
        }
        Object contextObj = ctx.getExternalContext().getContext();
        if (contextObj instanceof ServletContext servletContext) {
            String realRoot = servletContext.getRealPath("/");
            if (realRoot != null) {
                Path uneko = Path.of(realRoot).toAbsolutePath().normalize();
                for (int i = 0; i < 6 && uneko != null; i++) {
                    Path kandidatua = uneko.resolve("src/main/webapp/resources/images");
                    if (Files.isDirectory(kandidatua.getParent())) {
                        return kandidatua.toFile();
                    }
                    uneko = uneko.getParent();
                }
            }
        }
        return null;
    }

    public String ikusiXehetasunak() {
        if (this.selectedSale != null) {
            return "ok";
        }
        return "error";
    }

    private String itzuleraOrria = "/produktuakerosi.xhtml";

    public String joanDatatikXehetasunetara() {
        this.itzuleraOrria = "/datarenarabera.xhtml";
        return "ok";
    }

    public String joanErositikXehetasunetara() {
        this.itzuleraOrria = "/produktuakerosi.xhtml";
        return "ok";
    }

    public String atzera() {
        if (this.itzuleraOrria == null || this.itzuleraOrria.isBlank()) {
            return "/produktuakerosi.xhtml?faces-redirect=true";
        }
        return this.itzuleraOrria + "?faces-redirect=true";
    }

    public String erosi() {
        if (this.selectedSale == null) {
            return "error";
        }

        Erabiltzailea currentBuyer = marketBean.getLogeatutakoErabiltzailea();
        if (currentBuyer == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Saioa hasi behar duzu produktua erosteko.", null));
            return "error";
        }

        if (this.selectedSale.getSeller() != null
                && this.selectedSale.getSeller().getEmail() != null
                && this.selectedSale.getSeller().getEmail().equalsIgnoreCase(currentBuyer.getEmail())) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Ezin duzu zure produktu bat erosi.", null));
            return "error";
        }

        ProduktuaHibernateDAO dao = new ProduktuaHibernateDAO();
        boolean ok = dao.markatuErosita(
            this.selectedSale.getSaleNumber(),
            this.selectedSale.getTitle(),
            this.selectedSale.getDescription(),
            currentBuyer.getEmail()
        );

        if (ok) {
            return "ok";
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Ezin izan da produktua erosi (dagoeneko salduta dago).", null));
            return "error";
        }
    }

    public String getEgoeraTestua() {
        if (selectedSale == null) {
            return "";
        }
        switch (selectedSale.getStatus()) {
            case 1:
                return "Berria";
            case 2:
                return "Ia berria";
            case 3:
                return "Erabilia";
            default:
                return "Ezezaguna";
        }
    }

    public String getIrudiaBase64() {
        if (selectedSale == null || selectedSale.getFile() == null || selectedSale.getFile().trim().isEmpty()) {
            return null;
        }
        return irudiaFitxategitikBase64(selectedSale.getFile().trim());
    }

    public String irudiaFitxategitikBase64(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return null;
        }
        try {
            String cleanName = fileName.trim();
            FacesContext ctx = FacesContext.getCurrentInstance();

            File imgFile = null;
            File projectImagesDir = lortuSrcWebappImagesDir(ctx);
            if (projectImagesDir != null) {
                File candidate = new File(projectImagesDir, cleanName);
                if (candidate.exists()) {
                    imgFile = candidate;
                }
            }

            if ((imgFile == null || !imgFile.exists()) && ctx != null) {
                String webImagesPath = ctx.getExternalContext().getRealPath("/resources/images");
                if (webImagesPath != null) {
                    File webFile = new File(webImagesPath, cleanName);
                    if (webFile.exists()) {
                        imgFile = webFile;
                    }
                }
            }

            if (imgFile != null && imgFile.exists()) {
                byte[] bytes = Files.readAllBytes(imgFile.toPath());
                String lower = cleanName.toLowerCase();
                String mime = lower.endsWith(".png") ? "image/png" : "image/jpeg";
                return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Sale getSelectedSale() {
        return selectedSale;
    }

    public void setSelectedSale(Sale selectedSale) {
        this.selectedSale = selectedSale;
    }
    
    
    
    
}