import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.function.Consumer;

public class AddDonorPage extends JPanel {

    private DonorService service;
    private Consumer<String> logger;
    private Runnable onAdd;

    private JTextField tfName, tfAge, tfContact, tfCity, tfUnits;
    private JComboBox<String> cbBlood;

    public AddDonorPage(DonorService service, Consumer<String> logger, Runnable onAdd) {
        this.service = service;
        this.logger  = logger;
        this.onAdd   = onAdd;

        setBackground(UITheme.CHARCOAL);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.titleLabel("Add New Donor", "BST INSERT + HASH"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildLog(), BorderLayout.SOUTH);
    }

    private JPanel buildForm() {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 16));

        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 12));
        grid.setOpaque(false);

        tfName    = UITheme.styledField("e.g. Arjun Sharma");
        tfAge     = UITheme.styledField("18–65");
        tfContact = UITheme.styledField("10-digit mobile");
        tfCity    = UITheme.styledField("e.g. Delhi");
        tfUnits   = UITheme.styledField("1–5");

        cbBlood = UITheme.styledCombo(new String[]{"--Select--","A+","A-","B+","B-","AB+","AB-","O+","O-"});

        grid.add(fieldGroup("Full Name *", tfName));
        grid.add(fieldGroup("Age *", tfAge));
        grid.add(fieldGroup("Blood Group *", cbBlood));
        grid.add(fieldGroup("Contact Number *", tfContact));
        grid.add(fieldGroup("City / Hospital", tfCity));
        grid.add(fieldGroup("Units Available", tfUnits));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);

        JButton addBtn    = UITheme.primaryButton("➕  Register Donor");
        JButton clearBtn  = UITheme.secondaryButton("Clear");
        JButton sampleBtn = UITheme.outlineButton("Load Sample Data");

        addBtn.setPreferredSize(new Dimension(160, 36));
        sampleBtn.setPreferredSize(new Dimension(160, 36));

        addBtn.addActionListener(e -> addDonor());
        clearBtn.addActionListener(e -> clearForm());
        sampleBtn.addActionListener(e -> loadSample());

        btnRow.add(addBtn);
        btnRow.add(clearBtn);
        btnRow.add(sampleBtn);

        card.add(grid, BorderLayout.CENTER);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel fieldGroup(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(UITheme.label(labelText), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JTextArea logArea;

    private JPanel buildLog() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 160));

        logArea = UITheme.styledTextArea();
        logArea.setText("[" + nowTime() + "] Donor registration log will appear here...\n");

        JScrollPane scroll = UITheme.darkScroll(logArea);
        scroll.setPreferredSize(new Dimension(0, 160));

        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void addDonor() {
        String name    = UITheme.getText(tfName);
        String ageStr  = UITheme.getText(tfAge);
        String blood   = cbBlood.getSelectedIndex() == 0 ? "" : (String) cbBlood.getSelectedItem();
        String contact = UITheme.getText(tfContact);
        String city    = UITheme.getText(tfCity);
        String unitStr = UITheme.getText(tfUnits);

        if (name.isEmpty() || ageStr.isEmpty() || blood.isEmpty() || contact.isEmpty()) {
            log("⚠  Validation failed — missing required fields", "err");
            BloodLinkUI.showToast("Please fill all required fields!", true);
            return;
        }

        int age;
        try { age = Integer.parseInt(ageStr); } catch (Exception e) {
            log("⚠  Age must be a number", "err"); return;
        }
        if (age < 18 || age > 65) {
            log("⚠  Age must be 18–65", "err");
            BloodLinkUI.showToast("Age must be between 18 and 65", true);
            return;
        }
        if (!contact.matches("\\d{10}")) {
            log("⚠  Contact must be 10 digits", "err");
            BloodLinkUI.showToast("Enter a valid 10-digit contact number", true);
            return;
        }

        if (service.donorExists(contact)) {
            log("⚠ Donor already exists with contact: " + contact, "err");
            BloodLinkUI.showToast(
            "Donor already registered with this contact number!",
            true
            );
            return;
        }

        int units = 1;
        try { units = Integer.parseInt(unitStr); } catch (Exception ignored) {}

        Donor d = new Donor(0, name, age, blood, contact,
            city.isEmpty() ? "Unknown" : city, units, LocalDate.now().toString());

        if (service.addDonor(d)) {
            log("✔  BST: Inserted donor #" + d.id + " (" + d.name + ")", "ok");
            log("✔  HashMap: Added to bucket [" + blood + "]", "ok");
            BloodLinkUI.showToast("✅ " + name + " (" + blood + ") registered!");
            clearForm();
            if (onAdd != null) onAdd.run();
        } else {
            log("✖  DB insert failed", "err");
            BloodLinkUI.showToast("Failed to register donor!", true);
        }
    }

    private void clearForm() {
        UITheme.placeholder(tfName, "e.g. Arjun Sharma");
        UITheme.placeholder(tfAge, "18–65");
        UITheme.placeholder(tfContact, "10-digit mobile");
        UITheme.placeholder(tfCity, "e.g. Delhi");
        UITheme.placeholder(tfUnits, "1–5");
        cbBlood.setSelectedIndex(0);
    }

    private void loadSample() {

    if(service.count() > 0){
        BloodLinkUI.showToast("Sample data already loaded!", true);
        return;
    }

        String[][] samples = {
            {"Arjun Sharma","28","O+","9876543210","AIIMS Delhi","2"},
            {"Priya Mehta","34","A+","8765432109","Apollo","1"},
            {"Rahul Verma","22","B-","7654321098","Safdarjung","3"},
            {"Sneha Gupta","45","AB+","6543210987","Max Hospital","1"},
            {"Vikram Singh","31","O-","9988776655","Fortis","2"},
            {"Neha Kapoor","26","A-","8877665544","AIIMS Delhi","1"},
            {"Rohan Joshi","38","B+","7766554433","GTB Hospital","2"},
            {"Anjali Patel","29","AB-","6655443322","RML Hospital","1"},
            {"Manish Tiwari","41","O+","9911223344","Sir Ganga Ram","3"},
            {"Kavya Reddy","24","A+","8800112233","Apollo","2"},
        };
        int added = 0;
        for (String[] s : samples) {
            Donor d = new Donor(0, s[0], Integer.parseInt(s[1]), s[2], s[3], s[4],
                Integer.parseInt(s[5]), LocalDate.now().toString());
            if (service.addDonor(d)) added++;
        }
        log("✔  Sample dataset loaded — " + added + " donors inserted", "ok");
        BloodLinkUI.showToast("✅ " + added + " sample donors loaded!");
        if (onAdd != null) onAdd.run();
    }

    private void log(String msg, String type) {
        String prefix = type.equals("ok") ? "[\u001B[32mOK\u001B[0m] " : type.equals("err") ? "[ERR] " : "[INF] ";
        String line = "[" + nowTime() + "] " + msg + "\n";
        logArea.append(line);
        logArea.setCaretPosition(logArea.getDocument().getLength());
        if (logger != null) logger.accept(msg);
    }

    private String nowTime() {
        return java.time.LocalTime.now().withNano(0).toString();
    }
}