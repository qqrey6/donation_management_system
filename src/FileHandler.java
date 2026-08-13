import java.io.*;
import java.util.ArrayList;

public class FileHandler {

    // File names
    private static final String DONATION_FILE = "donations.csv";
    private static final String REQUEST_FILE = "requests.csv";
    private static final String USER_FILE = "users.csv";

    // =========================================================
    // DONATION - SAVE
    // =========================================================

    public static void saveDonations(ArrayList<Donation> donationList) {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(DONATION_FILE))) {

            // Write CSV header
            writer.write("donationID,donorName,category,amount,quantity,date");
            writer.newLine();

            // Write donation records
            for (Donation donation : donationList) {

                writer.write(
                        donation.getDonationID() + "," +
                        donation.getDonorName() + "," +
                        donation.getCategory() + "," +
                        donation.getAmount() + "," +
                        donation.getQuantity() + "," +
                        donation.getDate()
                );

                writer.newLine();
            }

            System.out.println("Donation records saved successfully.");

        } catch (IOException e) {

            System.out.println(
                    "Error saving donation records: " + e.getMessage()
            );
        }
    }

    // =========================================================
    // DONATION - LOAD
    // =========================================================

    public static ArrayList<Donation> loadDonations() {

        ArrayList<Donation> donationList = new ArrayList<>();

        File file = new File(DONATION_FILE);

        // If file does not exist, return an empty list
        if (!file.exists()) {
            System.out.println(
                    "Donation file not found. Starting with empty records."
            );

            return donationList;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(DONATION_FILE))) {

            String line;

            // Skip CSV header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                // Check that the record contains all required fields
                if (data.length != 6) {
                    System.out.println(
                            "Invalid donation record skipped: " + line
                    );

                    continue;
                }

                try {

                    String donationID = data[0];
                    String donorName = data[1];
                    String category = data[2];
                    double amount = Double.parseDouble(data[3]);
                    int quantity = Integer.parseInt(data[4]);
                    String date = data[5];

                    Donation donation = new Donation(
                            donationID,
                            donorName,
                            category,
                            amount,
                            quantity,
                            date
                    );

                    donationList.add(donation);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid number format in donation record: "
                                    + line
                    );
                }
            }

            System.out.println(
                    "Donation records loaded successfully."
            );

        } catch (FileNotFoundException e) {

            System.out.println(
                    "Donation file was not found."
            );

        } catch (IOException e) {

            System.out.println(
                    "Error loading donation records: "
                            + e.getMessage()
            );
        }

        return donationList;
    }

    // =========================================================
    // REQUEST - SAVE
    // =========================================================

    public static void saveRequests(ArrayList<Request> requestList) {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(REQUEST_FILE))) {

            // Write CSV header
            writer.write(
                    "requestID,recipientName,itemNeeded,quantity,status,date"
            );

            writer.newLine();

            // Write request records
            for (Request request : requestList) {

                writer.write(
                        request.getRequestID() + "," +
                        request.getRecipientName() + "," +
                        request.getItemNeeded() + "," +
                        request.getQuantity() + "," +
                        request.getStatus() + "," +
                        request.getDate()
                );

                writer.newLine();
            }

            System.out.println(
                    "Request records saved successfully."
            );

        } catch (IOException e) {

            System.out.println(
                    "Error saving request records: "
                            + e.getMessage()
            );
        }
    }

    // =========================================================
    // REQUEST - LOAD
    // =========================================================

    public static ArrayList<Request> loadRequests() {

        ArrayList<Request> requestList = new ArrayList<>();

        File file = new File(REQUEST_FILE);

        // If file does not exist, return an empty list
        if (!file.exists()) {

            System.out.println(
                    "Request file not found. Starting with empty records."
            );

            return requestList;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(REQUEST_FILE))) {

            String line;

            // Skip CSV header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                // Check that the record contains all required fields
                if (data.length != 6) {

                    System.out.println(
                            "Invalid request record skipped: " + line
                    );

                    continue;
                }

                try {

                    String requestID = data[0];
                    String recipientName = data[1];
                    String itemNeeded = data[2];
                    int quantity = Integer.parseInt(data[3]);
                    String status = data[4];
                    String date = data[5];

                    Request request = new Request(
                            requestID,
                            recipientName,
                            itemNeeded,
                            quantity,
                            status,
                            date
                    );

                    requestList.add(request);

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Invalid number format in request record: "
                                    + line
                    );
                }
            }

            System.out.println(
                    "Request records loaded successfully."
            );

        } catch (FileNotFoundException e) {

            System.out.println(
                    "Request file was not found."
            );

        } catch (IOException e) {

            System.out.println(
                    "Error loading request records: "
                            + e.getMessage()
            );
        }

        return requestList;
    }

    // =========================================================
    // USER - SAVE   (added by Member A, same style as above)
    // =========================================================

    public static void saveUsers(ArrayList<User> userList) {

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(USER_FILE))) {

            // Write CSV header
            writer.write("userID,username,password,role");
            writer.newLine();

            // Write user records
            for (User user : userList) {

                writer.write(
                        user.getUserID() + "," +
                        user.getUsername() + "," +
                        user.getPassword() + "," +
                        user.getRole()
                );

                writer.newLine();
            }

            System.out.println("User records saved successfully.");

        } catch (IOException e) {

            System.out.println(
                    "Error saving user records: " + e.getMessage()
            );
        }
    }

    // =========================================================
    // USER - LOAD
    // =========================================================

    public static ArrayList<User> loadUsers() {

        ArrayList<User> userList = new ArrayList<>();

        File file = new File(USER_FILE);

        // If file does not exist, return an empty list
        if (!file.exists()) {

            System.out.println(
                    "User file not found. Starting with empty records."
            );

            return userList;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(USER_FILE))) {

            String line;

            // Skip CSV header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",");

                // Check that the record contains all required fields
                if (data.length != 4) {

                    System.out.println(
                            "Invalid user record skipped: " + line
                    );

                    continue;
                }

                String userID = data[0];
                String username = data[1];
                String password = data[2];
                String role = data[3];

                User user = new User(userID, username, password, role);

                userList.add(user);
            }

            System.out.println("User records loaded successfully.");

        } catch (FileNotFoundException e) {

            System.out.println("User file was not found.");

        } catch (IOException e) {

            System.out.println(
                    "Error loading user records: " + e.getMessage()
            );
        }

        return userList;
    }
}