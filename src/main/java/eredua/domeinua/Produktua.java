package eredua.domeinua;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
@Table(name = "produktuak")
public class Produktua implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;
    private String description;
    private int status;
    private float price;

    @Temporal(TemporalType.DATE)
    private Date pubDate;

    private String fileName;
    private boolean erosita = false;
    private String eroslea = null;

    @ManyToOne
    private Erabiltzailea saltzailea;

    public Produktua() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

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

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public boolean isErosita() { return erosita; }
    public void setErosita(boolean erosita) { this.erosita = erosita; }

    public String getEroslea() { return eroslea; }
    public void setEroslea(String eroslea) { this.eroslea = eroslea; }

    public Erabiltzailea getSaltzailea() { return saltzailea; }
    public void setSaltzailea(Erabiltzailea saltzailea) { this.saltzailea = saltzailea; }
}