import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * BloodLink Design System — Dark Charcoal + Crimson theme
 * Mirrors the HTML/CSS version exactly.
 */
public class UITheme {

    // ── Palette (matches CSS vars) ───────────────────────────────────────────
    public static final Color CHARCOAL      = new Color(0x1A1A1A);
    public static final Color GREY          = new Color(0x2D2D2D);
    public static final Color MID_GREY      = new Color(0x4A4A4A);
    public static final Color LIGHT_GREY    = new Color(0x888888);
    public static final Color CRIMSON       = new Color(0xC0392B);
    public static final Color CRIMSON_DARK  = new Color(0x922B21);
    public static final Color CRIMSON_GLOW  = new Color(0xE74C3C);
    public static final Color WHITE         = new Color(0xF8F4F0);
    public static final Color OFF_WHITE     = new Color(0xEDE8E3);
    public static final Color GREEN         = new Color(0x27AE60);
    public static final Color YELLOW        = new Color(0xF39C12);
    public static final Color BLUE          = new Color(0x2980B9);
    public static final Color ACCENT        = new Color(0xFF6B35);
    public static final Color BORDER        = new Color(0x333333);

    // ── Fonts ────────────────────────────────────────────────────────────────
    public static final Font FONT_DISPLAY = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 10);

    // ── Buttons ──────────────────────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        return styledBtn(text, CRIMSON, CRIMSON_GLOW, WHITE);
    }

    public static JButton secondaryButton(String text) {
        return styledBtn(text, GREY, MID_GREY, WHITE);
    }

    public static JButton outlineButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? CRIMSON : new Color(0, 0, 0, 0));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(CRIMSON_GLOW);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(getModel().isRollover() ? WHITE : CRIMSON_GLOW);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(FONT_BTN);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 34));
        return btn;
    }

    private static JButton styledBtn(String text, Color bg, Color hover, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker()
                           : getModel().isRollover() ? hover : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        btn.setFont(FONT_BTN);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 34));
        return btn;
    }

    // ── Input Fields ─────────────────────────────────────────────────────────
    public static JTextField styledField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(GREY);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(isFocusOwner() ? CRIMSON_GLOW : BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 6, 6);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setFont(FONT_BODY);
        tf.setForeground(WHITE);
        tf.setCaretColor(CRIMSON_GLOW);
        tf.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        tf.setPreferredSize(new Dimension(0, 36));
        placeholder(tf, placeholder);
        return tf;
    }

    public static JPasswordField styledPassword() {
        JPasswordField pf = new JPasswordField();
        pf.setBackground(GREY);
        pf.setForeground(WHITE);
        pf.setCaretColor(CRIMSON_GLOW);
        pf.setFont(FONT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        pf.setPreferredSize(new Dimension(0, 36));
        return pf;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(GREY);
        cb.setForeground(WHITE);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER));
        cb.setPreferredSize(new Dimension(0, 36));
        return cb;
    }

    public static JTextArea styledTextArea() {
        JTextArea ta = new JTextArea();
        ta.setEditable(false);
        ta.setBackground(CHARCOAL);
        ta.setForeground(GREEN);
        ta.setFont(FONT_MONO);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return ta;
    }

    // ── Labels ───────────────────────────────────────────────────────────────
    public static JLabel label(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(FONT_LABEL);
        l.setForeground(LIGHT_GREY);
        return l;
    }

    public static JLabel titleLabel(String text, String tag) {
        JLabel l = new JLabel(text + (tag.isEmpty() ? "" : "   [" + tag + "]"));
        l.setFont(FONT_TITLE);
        l.setForeground(WHITE);
        return l;
    }

    // ── Card Panel ───────────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(GREY);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return p;
    }

    // ── Stat Card ─────────────────────────────────────────────────────────────
    public static JPanel statCard(String number, String label) {
        JPanel p = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(GREY);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                // Crimson top bar
                g2.setColor(CRIMSON_GLOW);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel num = new JLabel(number);
        num.setFont(new Font("Segoe UI", Font.BOLD, 32));
        num.setForeground(CRIMSON_GLOW);

        JLabel lbl = new JLabel(label.toUpperCase());
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(LIGHT_GREY);

        p.add(num, BorderLayout.CENTER);
        p.add(lbl, BorderLayout.SOUTH);
        return p;
    }

    // ── Dark scroll pane ─────────────────────────────────────────────────────
    public static JScrollPane darkScroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBackground(CHARCOAL);
        sp.getViewport().setBackground(CHARCOAL);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getVerticalScrollBar().setBackground(GREY);
        return sp;
    }

    // ── Placeholder ───────────────────────────────────────────────────────────
    public static void placeholder(JTextField tf, String ph) {
        tf.setText(ph);
        tf.setForeground(LIGHT_GREY);
        tf.putClientProperty("ph", ph);
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (tf.getText().equals(ph)) { tf.setText(""); tf.setForeground(WHITE); }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (tf.getText().isEmpty()) { tf.setText(ph); tf.setForeground(LIGHT_GREY); }
            }
        });
    }

    public static String getText(JTextField tf) {
        String ph = (String) tf.getClientProperty("ph");
        String v = tf.getText();
        return (v == null || v.equals(ph)) ? "" : v.trim();
    }
}