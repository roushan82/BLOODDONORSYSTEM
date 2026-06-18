import java.sql.*;
import java.util.*;

public class DonorService {

    public static final Map<String, List<String>> COMPAT_MAP = new LinkedHashMap<>();
    public static final String[] GROUPS = {"A+","A-","B+","B-","AB+","AB-","O+","O-"};

    static {
        COMPAT_MAP.put("A+",  Arrays.asList("A+","A-","O+","O-"));
        COMPAT_MAP.put("A-",  Arrays.asList("A-","O-"));
        COMPAT_MAP.put("B+",  Arrays.asList("B+","B-","O+","O-"));
        COMPAT_MAP.put("B-",  Arrays.asList("B-","O-"));
        COMPAT_MAP.put("AB+", Arrays.asList("A+","A-","B+","B-","AB+","AB-","O+","O-"));
        COMPAT_MAP.put("AB-", Arrays.asList("A-","B-","AB-","O-"));
        COMPAT_MAP.put("O+",  Arrays.asList("O+","O-"));
        COMPAT_MAP.put("O-",  Arrays.asList("O-"));
    }

    private Map<String, List<Donor>> hashMap = new HashMap<>();
    private List<Donor> allDonors = new ArrayList<>();

    public DonorService() {
        for (String g : GROUPS) hashMap.put(g, new ArrayList<>());
        loadFromDB();
    }

    private void loadFromDB() {
        allDonors.clear();
        for (String g : GROUPS) hashMap.get(g).clear();

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM donors ORDER BY id")) {

            while (rs.next()) {
                Donor d = new Donor(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("blood"),
                    rs.getString("contact"),
                    rs.getString("city"),
                    rs.getInt("units"),
                    rs.getString("date")
                );
                allDonors.add(d);
                if (hashMap.containsKey(d.blood)) hashMap.get(d.blood).add(d);
            }
        } catch (Exception e) {
            System.err.println("Load from DB failed: " + e.getMessage());
        }
    }

    public boolean donorExists(String contact) {
        try(Connection con = DBConnection.getConnection();
        PreparedStatement ps =
            con.prepareStatement(
                "SELECT COUNT(*) FROM donors WHERE contact=?")) {

            ps.setString(1, contact);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean addDonor(Donor d) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                "INSERT INTO donors(name,age,blood,contact,city,units,date) VALUES(?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, d.name);
            ps.setInt(2, d.age);
            ps.setString(3, d.blood);
            ps.setString(4, d.contact);
            ps.setString(5, d.city);
            ps.setInt(6, d.units);
            ps.setString(7, d.date);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) d.id = keys.getInt(1);

            allDonors.add(d);
            hashMap.get(d.blood).add(d);
            return true;

        } catch (Exception e) {
            System.err.println("Add donor failed: " + e.getMessage()); e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDonor(int id) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM donors WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            allDonors.removeIf(d -> d.id == id);
            for (List<Donor> list : hashMap.values()) list.removeIf(d -> d.id == id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Donor> getAll() { return allDonors; }

    public List<Donor> getByBlood(String blood) {
        return hashMap.getOrDefault(blood, Collections.emptyList());
    }

    public List<Donor> getCompatible(String recipientGroup) {
        List<String> donors = COMPAT_MAP.get(recipientGroup);
        if (donors == null) return Collections.emptyList();
        List<Donor> result = new ArrayList<>();
        for (String g : donors) result.addAll(hashMap.getOrDefault(g, Collections.emptyList()));
        return result;
    }

    public List<Donor> search(String query) {
        query = query.toLowerCase();
        List<Donor> result = new ArrayList<>();
        for (Donor d : allDonors) {
            if (d.name.toLowerCase().contains(query)
             || d.city.toLowerCase().contains(query)
             || d.blood.toLowerCase().contains(query)) {
                result.add(d);
            }
        }
        return result;
    }

    public int count() { return allDonors.size(); }
    public int countByBlood(String b) { return hashMap.getOrDefault(b, Collections.emptyList()).size(); }

    public String getSearchResult(String blood) {
        StringBuilder sb = new StringBuilder();
        for (Donor d : getByBlood(blood)) {
            sb.append(d.name).append(" - ").append(d.blood).append(" - ").append(d.city).append("\n");
        }
        return sb.length() == 0 ? "No donors found" : sb.toString();
    }

    public void refresh() { loadFromDB(); }
}