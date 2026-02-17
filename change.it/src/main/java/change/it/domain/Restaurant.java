package change.it.domain;

/**
 * Represents a restaurant point of interest with cuisine type and
 * opening/closing hours.
 */
public class Restaurant extends PointOfInterest {
    private String tipoCucina;
    private String orariApertura;
    private String orariChiusura;

    /**
     * Returns the cuisine type of the restaurant.
     * 
     * @return cuisine type
     */
    public String getTipoCucina() {
        return tipoCucina;
    }

    /**
     * Sets the cuisine type of the restaurant.
     * 
     * @param tipoCucina the cuisine type to set
     */
    public void setTipoCucina(String tipoCucina) {
        this.tipoCucina = tipoCucina;
    }

    /**
     * Returns the opening hours of the restaurant.
     * 
     * @return opening hours
     */
    public String getOrariApertura() {
        return orariApertura;
    }

    /**
     * Sets the opening hours of the restaurant.
     * 
     * @param orariApertura opening hours to set
     */
    public void setOrariApertura(String orariApertura) {
        this.orariApertura = orariApertura;
    }

    /**
     * Returns the closing hours of the restaurant.
     * 
     * @return closing hours
     */
    public String getOrariChiusura() {
        return orariChiusura;
    }

    /**
     * Sets the closing hours of the restaurant.
     * 
     * @param orariChiusura closing hours to set
     */
    public void setOrariChiusura(String orariChiusura) {
        this.orariChiusura = orariChiusura;
    }
}
