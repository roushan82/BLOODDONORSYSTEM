import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class DashboardPage extends JPanel {

    private DonorService service;
    private JPanel statsPanel;
    private JPanel donorsPanel;

    // Stat labels to update
    private JLabel lblTotal, lblAPos, lblOPos, lblANeg, lblONeg, lblAB;

    public DashboardPage(DonorService service) {
        this.service = service;
        setBackground(UITheme.CHARCOAL);
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(buildHero(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildHero() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel title1 = new JLabel("BLOOD");
        title1.setFont(new Font("Segoe UI", Font.BOLD, 52));
        title1.setForeground(UITheme.WHITE);

        JLabel title2 = new JLabel("LINK");
        title2.setFont(new Font("Segoe UI", Font.BOLD, 52));
        title2.setForeground(UITheme.CRIMSON_GLOW);

        JLabel sub = new JLabel("Hospital Donor Management  ·  Advanced DSA");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.LIGHT_GREY);

        p.add(title1);
        p.add(title2);
        p.add(Box.createVerticalStrut(6));
        p.add(sub);
        p.add(Box.createVerticalStrut(20));

        return p;
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);

        // Stats row
        statsPanel = new JPanel(new GridLayout(1, 6, 10, 0));
        statsPanel.setOpaque(false);

        lblTotal = addStat("0", "Total Donors");
        lblAPos  = addStat("0", "A+ Donors");
        lblOPos  = addStat("0", "O+ Donors");
        lblANeg  = addStat("0", "A- Donors");
        lblONeg  = addStat("0", "O- Donors");
        lblAB    = addStat("0", "AB Group");

        // Compatibility matrix
        JPanel matCard = UITheme.card();
        matCard.setLayout(new BorderLayout(0, 10));
        matCard.add(UITheme.titleLabel("Blood Compatibility Matrix", "GRAPH EDGES"), BorderLayout.NORTH);
        matCard.add(buildCompatMatrix(), BorderLayout.CENTER);

        // Recent donors
        JLabel recentTitle = UITheme.titleLabel("Recent Donors", "BST IN-ORDER");
        recentTitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        donorsPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        donorsPanel.setOpaque(false);

        JScrollPane scroll = UITheme.darkScroll(donorsPanel);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(recentTitle, BorderLayout.NORTH);
        bottom.add(scroll, BorderLayout.CENTER);

        p.add(statsPanel, BorderLayout.NORTH);
        p.add(matCard, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    private JLabel addStat(String number, String label) {
        JLabel numLbl = new JLabel(number);
        numLbl.setFont(new Font("Segoe UI", Font.BOLD, 30));
        numLbl.setForeground(UITheme.CRIMSON_GLOW);

        JLabel lblLabel = new JLabel(label.toUpperCase());
        lblLabel.setFont(UITheme.FONT_SMALL);
        lblLabel.setForeground(UITheme.LIGHT_GREY);

        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.GREY);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(UITheme.CRIMSON_GLOW);
                g2.fillRect(0, 0, getWidth(), 3);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        card.add(numLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(lblLabel);
        statsPanel.add(card);
        return numLbl;
    }

    private JScrollPane buildCompatMatrix() {
        String[] groups = DonorService.GROUPS;
        String[] cols = new String[groups.length + 1];
        cols[0] = "Donor ↓ / Recipient →";
        for (int i = 0; i < groups.length; i++) cols[i+1] = groups[i];

        String[][] data = new String[groups.length][groups.length + 1];
        for (int r = 0; r < groups.length; r++) {
            data[r][0] = groups[r];
            List<String> donors = DonorService.COMPAT_MAP.get(groups[r]);
            for (int c = 0; c < groups.length; c++) {
                // Can groups[r] donate to groups[c]?
                List<String> canDonate = DonorService.COMPAT_MAP.get(groups[c]);
                data[r][c+1] = (canDonate != null && canDonate.contains(groups[r])) ? "✓" : "·";
            }
        }

        JTable table = new JTable(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int col) {
                Component comp = super.prepareRenderer(renderer, row, col);
                comp.setBackground(col == 0 ? UITheme.CRIMSON_DARK : UITheme.GREY);
                String val = (String) getValueAt(row, col);
                comp.setForeground("✓".equals(val) ? UITheme.GREEN : (col == 0 ? UITheme.WHITE : UITheme.MID_GREY));
                comp.setFont(UITheme.FONT_MONO);
                return comp;
            }
        };
        table.setBackground(UITheme.GREY);
        table.setForeground(UITheme.WHITE);
        table.setGridColor(UITheme.BORDER);
        table.setRowHeight(26);
        table.getTableHeader().setBackground(UITheme.CRIMSON_DARK);
        table.getTableHeader().setForeground(UITheme.WHITE);
        table.getTableHeader().setFont(UITheme.FONT_MONO);

        return UITheme.darkScroll(table);
    }

    public void refresh() {
        lblTotal.setText(String.valueOf(service.count()));
        lblAPos.setText(String.valueOf(service.countByBlood("A+")));
        lblOPos.setText(String.valueOf(service.countByBlood("O+")));
        lblANeg.setText(String.valueOf(service.countByBlood("A-")));
        lblONeg.setText(String.valueOf(service.countByBlood("O-")));
        lblAB.setText(String.valueOf(service.countByBlood("AB+") + service.countByBlood("AB-")));

        donorsPanel.removeAll();
        List<Donor> all = service.getAll();
        List<Donor> recent = all.subList(Math.max(0, all.size()-6), all.size());
        Collections.reverse(new ArrayList<>(recent));

        if (recent.isEmpty()) {
            JLabel empty = new JLabel("No donors yet. Add your first!");
            empty.setForeground(UITheme.MID_GREY);
            empty.setFont(UITheme.FONT_BODY);
            donorsPanel.add(empty);
        } else {
            for (Donor d : recent) donorsPanel.add(donorCard(d));
        }
        donorsPanel.revalidate();
        donorsPanel.repaint();
    }

    public static JPanel donorCard(Donor d) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.GREY);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                // Left crimson bar
                g2.setColor(UITheme.CRIMSON_GLOW);
                g2.fillRoundRect(0, 0, 4, getHeight(), 2, 2);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 12));

        // Top row: name + blood badge
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel name = new JLabel(d.name);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(UITheme.WHITE);

        JLabel badge = new JLabel(d.blood, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(UITheme.CRIMSON);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(UITheme.WHITE);
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        badge.setPreferredSize(new Dimension(46, 22));

        top.add(name, BorderLayout.CENTER);
        top.add(badge, BorderLayout.EAST);

        // Info
        JLabel info = new JLabel("<html><font color='#888'>🏥 " + d.city
            + "<br>📅 " + d.date + "  Age: " + d.age
            + "<br>📞 " + d.contact
            + "<br>🩸 Units: " + d.units + "</font></html>");
        info.setFont(UITheme.FONT_SMALL);

        card.add(top, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }
}