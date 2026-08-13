public class Donation {
    private String donationID;
    private String donorName;
    private String category;    // "Food", "Fund", "Supplies"
    private double amount;
    private int quantity;
    private String date;        // dd/MM/yyyy

    // 完整构造函数
    public Donation(String donationID, String donorName, String category, double amount, int quantity, String date) {
        this.donationID = donationID;
        this.donorName = donorName;
        this.category = category;
        this.amount = amount;
        this.quantity = quantity;
        this.date = date;
    }

    // Getters
    public String getDonationID() { return donationID; }
    public String getDonorName() { return donorName; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public int getQuantity() { return quantity; }
    public String getDate() { return date; }

    // Setters
    public void setDonationID(String donationID) { this.donationID = donationID; }
    public void setDonorName(String donorName) { this.donorName = donorName; }
    public void setCategory(String category) { this.category = category; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setDate(String date) { this.date = date; }
}