package eredua.domeinua;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Erabiltzailea {

    @Id
    private String email;
    private String izena;
    private String pasahitza;

    public Erabiltzailea() {} 

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIzena() { return izena; }
    public void setIzena(String izena) { this.izena = izena; }

    public String getPasahitza() { return pasahitza; }
    public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }
}