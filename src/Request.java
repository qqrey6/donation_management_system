/**
 * PLACEHOLDER - Member C owns this file.
 * Written exactly according to the group naming specification so that
 * Member A's dashboard can count the pending requests.
 * Member C may replace this file with the full version.
 */
public class Request {

    private String requestID;
    private String recipientName;
    private String itemNeeded;
    private int quantity;
    private String status; // "Pending", "Approved", "Completed"
    private String date;

    public Request() {
    }

    public Request(String requestID, String recipientName, String itemNeeded,
            int quantity, String status, String date) {
        this.requestID = requestID;
        this.recipientName = recipientName;
        this.itemNeeded = itemNeeded;
        this.quantity = quantity;
        this.status = status;
        this.date = date;
    }

    public String getRequestID() {
        return requestID;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getItemNeeded() {
        return itemNeeded;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }

    public String getDate() {
        return date;
    }

    public void setRequestID(String requestID) {
        this.requestID = requestID;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public void setItemNeeded(String itemNeeded) {
        this.itemNeeded = itemNeeded;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
