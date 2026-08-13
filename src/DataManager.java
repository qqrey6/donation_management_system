import java.util.ArrayList;

/**
 * Shared integration class for the whole group.
 * Every module reads and writes data through these three lists only.
 *
 *   DataManager.userList      - Member A (login / register)
 *   DataManager.donationList  - Member B (donation records)
 *   DataManager.requestList   - Member C (request records)
 *
 * Member D loads/saves these lists with FileHandler.
 */
public class DataManager {

    public static ArrayList<User> userList = new ArrayList<>();
    public static ArrayList<Donation> donationList = new ArrayList<>();
    public static ArrayList<Request> requestList = new ArrayList<>();
}
