import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class BloodLinkUI extends JFrame {

    private DonorService service;

    // Pages
    private DashboardPage dashPage;
    private AddDonorPage  addPage;
    private SearchPage    searchPage;
    private GraphPage     graphPage;
    private DSAPage       dsaPage;

    private JPanel contentArea;
    private JPanel currentPage;

    // Static toast for global access
    private static JWindow toastWindow;
    private static JLabel  toastLabel;
    private static Timer   toastTimer;

    public BloodLinkUI() {
        // Test DB connection first — show clear error if it fails
        if (!DBConnection.testConnection()) {
            JOptionPane.showMessageDialog(null,
                "Database connection failed!\n\n" +
                "Check karo:\n" +
                "1. MySQL server chal raha hai?\n" +
                "2. DBConnection.java mein password sahi hai?\n" +
                "3. 'bloodlink' database exist karta hai?\n\n" +
                "setup.sql run karo MySQL mein.",
                "DB Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        DBConnection.initSchema();
        service = new DonorService();

        setTitle("BloodLink — Hospital Donor Management System");
        setSize(1200, 760);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initToast();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.CHARCOAL);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);

        setContentPane(root);
        setVisible(true);

        showPage(dashPage);
    }

    // ── Header / Nav bar ─────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.CHARCOAL);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(UITheme.CRIMSON);
                g.fillRect(0, getHeight()-2, getWidth(), 2);
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 62));
        header.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logo.setOpaque(false);

        JLabel drop = new JLabel("🩸");
        drop.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));

        JLabel name = new JLabel("BloodLink");
        name.setFont(new Font("Segoe UI", Font.BOLD, 22));
        name.setForeground(UITheme.CRIMSON_GLOW);

        logo.add(drop);
        logo.add(name);

        // Nav buttons
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 12));
        nav.setOpaque(false);

        // We'll store nav buttons so we can highlight the active one
        JButton[] navBtns = new JButton[5];
        navBtns[0] = navBtn("Dashboard");
        navBtns[1] = navBtn("Add Donor");
        navBtns[2] = navBtn("Search");
        navBtns[3] = navBtn("Graph");
        navBtns[4] = navBtn("DSA Concepts");

        // Init pages
        dashPage   = new DashboardPage(service);
        addPage    = new AddDonorPage(service, null, () -> {
            dashPage.refresh();
            searchPage.refresh();
        });
        searchPage = new SearchPage(service);
        graphPage  = new GraphPage();
        dsaPage    = new DSAPage();

        JPanel[] pages = {dashPage, addPage, searchPage, graphPage, dsaPage};

        for (int i = 0; i < navBtns.length; i++) {
            final int idx = i;
            navBtns[idx].addActionListener(e -> {
                showPage(pages[idx]);
                for (JButton b : navBtns) b.setForeground(UITheme.LIGHT_GREY);
                navBtns[idx].setForeground(UITheme.WHITE);
                if (idx == 2) searchPage.refresh();
                if (idx == 0) dashPage.refresh();
            });
            nav.add(navBtns[idx]);
        }

        navBtns[0].setForeground(UITheme.WHITE); // default active

        header.add(logo, BorderLayout.WEST);
        header.add(nav, BorderLayout.EAST);
        return header;
    }

    private JButton navBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(UITheme.CRIMSON);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                }
                g2.setColor(getForeground());
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(UITheme.LIGHT_GREY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 36));
        return btn;
    }

    // ── Content area ─────────────────────────────────────────────────────────
    private JPanel buildContent() {
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(UITheme.CHARCOAL);
        return contentArea;
    }

    private void showPage(JPanel page) {
        if (currentPage != null) contentArea.remove(currentPage);
        currentPage = page;
        contentArea.add(page, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Toast ─────────────────────────────────────────────────────────────────
    private void initToast() {
        toastWindow = new JWindow(this);
        toastLabel = new JLabel("", SwingConstants.CENTER);
        toastLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        toastLabel.setForeground(Color.WHITE);
        toastLabel.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        toastLabel.setOpaque(true);
        toastLabel.setBackground(UITheme.GREEN);
        toastWindow.add(toastLabel);
        toastTimer = new Timer(2800, e -> toastWindow.setVisible(false));
        toastTimer.setRepeats(false);
    }

    public static void showToast(String msg) { showToast(msg, false); }

    public static void showToast(String msg, boolean error) {
        if (toastWindow == null) return;
        toastLabel.setText(msg);
        toastLabel.setBackground(error ? UITheme.CRIMSON_GLOW : UITheme.GREEN);
        toastWindow.pack();

        // Position bottom-right relative to screen
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        toastWindow.setLocation(screen.width - toastWindow.getWidth() - 30,
                                screen.height - toastWindow.getHeight() - 60);
        toastWindow.setVisible(true);
        toastTimer.restart();
    }
}