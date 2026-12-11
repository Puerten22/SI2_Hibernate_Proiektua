package eredua.beans;

import java.io.Serializable;
import eredua.domeinua.Erabiltzailea;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

@Named("MarketBean")
@SessionScoped
public class MarketBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private Erabiltzailea logeatutakoErabiltzailea;

    public Erabiltzailea getLogeatutakoErabiltzailea() {
        return logeatutakoErabiltzailea;
    }

    public void setLogeatutakoErabiltzailea(Erabiltzailea logeatutakoErabiltzailea) {
        this.logeatutakoErabiltzailea = logeatutakoErabiltzailea;
    }
}