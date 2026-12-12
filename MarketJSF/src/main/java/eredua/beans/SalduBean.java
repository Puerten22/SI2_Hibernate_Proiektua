package eredua.beans;

import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Calendar;
import java.util.Date;

import eredua.ProduktuaHibernateDAO;
import eredua.domeinua.Erabiltzailea;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;

@Named("SalduBean")
@RequestScoped
public class SalduBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private String description;
    private int status;
    private float price;
    private Date pubDate;
    private Part imageFile;

    @Inject
    private MarketBean marketBean;

    private File lortuSrcWebappImagesDir(FacesContext ctx) {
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

    private Date gaurkoEgunaHasieran() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    public String createSale() {
        Erabiltzailea currentSeller = marketBean.getLogeatutakoErabiltzailea();
        if (currentSeller == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Saioa hasi behar duzu produktua saltzeko.", null));
            return "error";
        }

        if (this.title == null || this.title.trim().isEmpty()
                || this.description == null || this.description.trim().isEmpty()
                || this.pubDate == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Eremu guztiak bete behar dira.", null));
            return "error";
        }

        if (this.pubDate.before(gaurkoEgunaHasieran())) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Datak gaurkoa edo beranduagokoa izan behar du.", null));
            return "error";
        }

        ProduktuaHibernateDAO dao = new ProduktuaHibernateDAO();
        if (dao.badagoProduktuaSalgai(this.title, this.description)) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Dagoeneko badago salgai izenburu eta deskribapen berberak dituen produktu bat.", null));
            return "error";
        }

        File tempFile = null;
        String fileName = null;
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            File projectImagesDir = lortuSrcWebappImagesDir(facesContext);
            if (projectImagesDir != null && !projectImagesDir.exists()) {
                projectImagesDir.mkdirs();
            }

            String webImagesPath = facesContext.getExternalContext().getRealPath("/resources/images");
            File webImagesDir = (webImagesPath != null) ? new File(webImagesPath) : null;
            if (webImagesDir != null && !webImagesDir.exists()) {
                webImagesDir.mkdirs();
            }

            if (imageFile != null && imageFile.getSize() > 0) {
                String submittedName = imageFile.getSubmittedFileName();
                String extension = ".jpg";
                if (submittedName != null && submittedName.contains(".")) {
                    extension = submittedName.substring(submittedName.lastIndexOf("."));
                }

                tempFile = File.createTempFile("sale_", extension);
                try (InputStream is = imageFile.getInputStream()) {
                    Files.copy(is, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                fileName = tempFile.getName();

                if (projectImagesDir != null) {
                    File projectDest = new File(projectImagesDir, fileName);
                    Files.copy(tempFile.toPath(), projectDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }

                if (webImagesDir != null) {
                    File webDest = new File(webImagesDir, fileName);
                    Files.copy(tempFile.toPath(), webDest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }

            dao.gordeProduktua(
                this.title.trim(),
                this.description.trim(),
                this.status,
                this.price,
                this.pubDate,
                fileName,
                currentSeller.getEmail()
            );

            return "ok";

        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: " + e.getMessage(), null));
            return "error";
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public float getPrice() { return price; }
    public void setPrice(float price) { this.price = price; }

    public Date getPubDate() { return pubDate; }
    public void setPubDate(Date pubDate) { this.pubDate = pubDate; }

    public Part getImageFile() { return imageFile; }
    public void setImageFile(Part imageFile) { this.imageFile = imageFile; }
}