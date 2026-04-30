public class Donor {
    public int id;
    public String name;
    public int age;
    public String blood;
    public String contact;
    public String city;
    public int units;
    public String date;

    public Donor(int id, String name, int age, String blood, String contact, String city, int units, String date) {
        this.id      = id;
        this.name    = name;
        this.age     = age;
        this.blood   = blood;
        this.contact = contact;
        this.city    = city;
        this.units   = units;
        this.date    = date;
    }

    // Legacy constructor for file-based compat
    public Donor(String name, String blood, String city) {
        this(0, name, 0, blood, "", city, 1, java.time.LocalDate.now().toString());
    }

    @Override
    public String toString() {
        return name + "," + blood + "," + city;
    }
}