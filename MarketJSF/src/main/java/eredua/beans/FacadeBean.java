package eredua.beans;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import dataAccess.DataAccess;

public class FacadeBean {
    private static FacadeBean singleton = new FacadeBean();
    private static BLFacade facadeInterface;

    private FacadeBean() {
        try {
            facadeInterface = new BLFacadeImplementation(new DataAccess());
        } catch (Throwable e) {
            System.out.println("FacadeBean: negozioaren logika sortzean errorea: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static BLFacade getBusinessLogic() {
        return facadeInterface;
    }
}