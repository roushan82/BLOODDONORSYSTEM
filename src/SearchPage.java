import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SearchPage extends JPanel {

    private DonorService service;
    private JPanel resultsPanel;
    private JTextField searchField;
    private JComboBox<String> compatCombo;
    private String currentFilter = "ALL";

    public SearchPage(DonorService service) {
        this.service = service;
        setBackground(UITheme.CHARCOAL);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.titleLabel("Search Donors", "HASH MAP + BST"), BorderLayout.NORTH);
        add(buildControls(), BorderLayout.CENTER);
    }

    private JPanel buildControls() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setOpaque(false);

        // Search bar
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);

        searchField = UITheme.styledField("Search by name, city, or blood group…");
        JButton searchBtn = UITheme.primaryButton("Search");
        searchBtn.setPreferredSize(new Dimension(100, 36));
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { doSearch(); }
        });
        searchBtn.addActionListener(e -> doSearch());

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);

        // Filter buttons
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);

        JLabel filterLbl = new JLabel("Filter by group:");
        filterLbl.setFont(UITheme.FONT_SMALL);
        filterLbl.setForeground(UITheme.LIGHT_GREY);
        filterRow.add(filterLbl);

        String[] groups = {"All","A+","A-","B+","B-","AB+","AB-","O+","O-"};
        for (String g : groups) {
            JButton fb = filterPill(g);
            filterRow.add(fb);
        }

        // Compatibility row
        JPanel compatRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        compatRow.setOpaque(false);

        JLabel compatLbl = new JLabel("Who can donate to:");
        compatLbl.setFont(UITheme.FONT_SMALL);
        compatLbl.setForeground(UITheme.LIGHT_GREY);

        String[] allGroups = {"-- Select recipient's group --","A+","A-","B+","B-","AB+","AB-","O+","O-"};
        compatCombo = UITheme.styledCombo(allGroups);
        compatCombo.setPreferredSize(new Dimension(220, 32));
        compatCombo.addActionListener(e -> searchCompatible());

        compatRow.add(compatLbl);
        compatRow.add(compatCombo);

        // Results area
        resultsPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        resultsPanel.setOpaque(false);
        resultsPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JScrollPane scroll = UITheme.darkScroll(resultsPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(searchRow, BorderLayout.NORTH);
        top.add(filterRow, BorderLayout.CENTER);
        top.add(compatRow, BorderLayout.SOUTH);

        p.add(top, BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);

        renderResults(service.getAll());
        return p;
    }

    private JButton filterPill(String group) {
        boolean isAll = group.equals("All");
        JButton btn = new JButton(group) {
            boolean active = isAll;
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active || getModel().isRollover() ? UITheme.CRIMSON : UITheme.GREY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(active || getModel().isRollover() ? UITheme.WHITE : UITheme.LIGHT_GREY);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(UITheme.FONT_SMALL);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(group.length() > 2 ? 50 : 42, 28));

        btn.addActionListener(e -> {
            currentFilter = isAll ? "ALL" : group;
            compatCombo.setSelectedIndex(0);
            doSearch();
        });
        return btn;
    }

    private void doSearch() {
        String q = UITheme.getText(searchField).toLowerCase();
        List<Donor> donors = currentFilter.equals("ALL") ? service.getAll() : service.getByBlood(currentFilter);
        if (!q.isEmpty()) {
            donors = donors.stream().filter(d ->
                d.name.toLowerCase().contains(q)
             || d.city.toLowerCase().contains(q)
             || d.blood.toLowerCase().contains(q)
            ).toList();
        }
        renderResults(donors);
    }

    private void searchCompatible() {
        int idx = compatCombo.getSelectedIndex();
        if (idx == 0) { renderResults(service.getAll()); return; }
        String group = (String) compatCombo.getSelectedItem();
        renderResults(service.getCompatible(group));
    }

    public void renderResults(List<Donor> donors) {
        resultsPanel.removeAll();
        if (donors.isEmpty()) {
            JLabel empty = new JLabel("No donors found");
            empty.setForeground(UITheme.MID_GREY);
            empty.setFont(UITheme.FONT_BODY);
            resultsPanel.add(empty);
        } else {
            for (Donor d : donors) resultsPanel.add(DashboardPage.donorCard(d));
        }
        resultsPanel.revalidate();
        resultsPanel.repaint();
    }

    public void refresh() {
        renderResults(service.getAll());
    }
}