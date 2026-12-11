package eredua.beans;

import java.io.Serializable;

import eredua.UserHibernateDAO;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("RegisterBean")
@RequestScoped
public class RegisterBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String erab;
    private String izena;
    private String pass;
    private String pass2;
    private String pasahitza;
    private String password;

    public String register() {
        String erabilitakoPass = (pass != null && !pass.isEmpty()) ? pass
                : ((pasahitza != null && !pasahitza.isEmpty()) ? pasahitza : password);

        if (erab == null || erab.trim().isEmpty()
                || izena == null || izena.trim().isEmpty()
                || erabilitakoPass == null || erabilitakoPass.trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Eremu guztiak bete behar dira.", null));
            return "error";
        }

        if (pass2 != null && !pass2.isEmpty() && !erabilitakoPass.equals(pass2)) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Bi pasahitzek berdinak izan behar dute.", null));
            return "error";
        }

        UserHibernateDAO userDAO = new UserHibernateDAO();
        boolean ok = userDAO.register(erab.trim(), izena.trim(), erabilitakoPass);

        if (ok) {
            return "ok";
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Korreo hori dagoeneko erregistratuta dago.", null));
            return "error";
        }
    }

    public String getErab() { return erab; }
    public void setErab(String erab) { this.erab = erab; }

    public String getEmail() { return erab; }
    public void setEmail(String email) { this.erab = email; }

    public String getIzena() { return izena; }
    public void setIzena(String izena) { this.izena = izena; }

    public String getName() { return izena; }
    public void setName(String name) { this.izena = name; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }

    public String getPass2() { return pass2; }
    public void setPass2(String pass2) { this.pass2 = pass2; }

    public String getPasahitza() { return pasahitza; }
    public void setPasahitza(String pasahitza) { this.pasahitza = pasahitza; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}