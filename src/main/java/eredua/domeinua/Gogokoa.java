package eredua.domeinua;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "gogokoak",
    uniqueConstraints = @UniqueConstraint(columnNames = {"erabiltzailea_email", "produktua_id"})
)
public class Gogokoa implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "erabiltzailea_email", nullable = false)
    private String erabiltzaileaEmail;

    @Column(name = "produktua_id", nullable = false)
    private Integer produktuaId;

    @Column(name = "noiz_gehitua")
    private LocalDateTime noizGehitua;

    public Gogokoa() {
    }

    public Gogokoa(String erabiltzaileaEmail, Integer produktuaId) {
        this.erabiltzaileaEmail = erabiltzaileaEmail;
        this.produktuaId = produktuaId;
        this.noizGehitua = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getErabiltzaileaEmail() {
        return erabiltzaileaEmail;
    }

    public void setErabiltzaileaEmail(String erabiltzaileaEmail) {
        this.erabiltzaileaEmail = erabiltzaileaEmail;
    }

    public Integer getProduktuaId() {
        return produktuaId;
    }

    public void setProduktuaId(Integer produktuaId) {
        this.produktuaId = produktuaId;
    }

    public LocalDateTime getNoizGehitua() {
        return noizGehitua;
    }

    public void setNoizGehitua(LocalDateTime noizGehitua) {
        this.noizGehitua = noizGehitua;
    }
}