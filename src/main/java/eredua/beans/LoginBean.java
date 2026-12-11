package eredua.beans;

import java.io.Serializable;

import eredua.UserHibernateDAO;
import eredua.domeinua.Erabiltzailea;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("LoginBean")
@RequestScoped
public class LoginBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private String erab;
    private String pass;
    private String password;

    @Inject
    private MarketBean marketBean;

    public String login() {
        String erabilitakoPass = (pass != null && !pass.isEmpty()) ? pass : password;

        UserHibernateDAO userDAO = new UserHibernateDAO();
        Erabiltzailea erabiltzailea = userDAO.login(erab, erabilitakoPass);

        if (erabiltzailea != null) {
            marketBean.setLogeatutakoErabiltzailea(erabiltzailea);
            return "ok";
        } else {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: Korreoa edo pasahitza okerrak dira.", null));
            return "error";
        }
    }

    public String getErab() { return erab; }
    public void setErab(String erab) { this.erab = erab; }

    public String getEmail() { return erab; }
    public void setEmail(String email) { this.erab = email; }

    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}