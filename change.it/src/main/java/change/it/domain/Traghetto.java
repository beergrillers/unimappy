package change.it.domain;

/**
 * Represents a ferry connection with a ticket cost.
 */
public class Traghetto extends Connection {
    // attributi costo del biglietto
    private double ticketCost;

    /**
     * Returns the ticket cost for the ferry.
     * 
     * @return ticket cost
     */
    public double getTicketCost() {
        return ticketCost;
    }

    /**
     * Sets the ticket cost for the ferry.
     * 
     * @param ticketCost ticket cost to set
     */
    public void setTicketCost(double ticketCost) {
        this.ticketCost = ticketCost;
    }

}
