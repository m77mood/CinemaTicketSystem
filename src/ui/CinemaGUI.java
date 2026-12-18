package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PrinterException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Admin;
import model.Booking;
import model.BookingStatus;
import model.Customer;
import model.Hall;
import model.Movie;
import model.Seat;
import model.Show;
import model.Ticket;
import model.User;
import persistence.FileManager;
import service.CinemaSystem;

public class CinemaGUI extends JFrame {

    private final CinemaSystem system;

    private final Color BACK = new Color(5, 5, 5);
    private final Color SIDE = new Color(16, 12, 10);
    private final Color CARD = new Color(22, 22, 22);
    private final Color GOLD = new Color(222, 178, 55);
    private final Color GOLD_HOVER = new Color(245, 205, 88);
    private final Color BROWN_NAV = new Color(78, 46, 26);
    private final Color BROWN_NAV_HOVER = new Color(102, 62, 36);
    private final Color BROWN_NAV_ACTIVE = new Color(118, 72, 42);
    private final Color WHITE = new Color(255, 255, 255);
    private final Color MUTED = new Color(215, 215, 215);
    private final Color FIELD = new Color(30, 30, 30);
    private final Color AVAILABLE_SEAT = new Color(28, 145, 82);
    private final Color VIP_SEAT = new Color(34, 118, 92);
    private final Color BOOKED_SEAT = new Color(190, 48, 48);
    private final Color SELECTED_SEAT = new Color(222, 178, 55);

    private static final String UI_FONT = resolveFont(new String[]{"Segoe UI", "Inter", "SF Pro Text", "Roboto", "SansSerif"});
    private static final String DISPLAY_FONT = resolveFont(new String[]{"Segoe UI Semibold", "Montserrat", "Inter", "SF Pro Display", "SansSerif"});

    private static String resolveFont(String[] candidates) {
        Set<String> available = new HashSet<>(
                Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
        );
        for (String c : candidates) {
            if (available.contains(c)) {
                return c;
            }
        }
        return Font.SANS_SERIF;
    }

    private JButton activeNavButton;
    private VectorIconButton loginFsBtn;
    private VectorIconButton workspaceFsBtn;
    private JLabel sidebarUserLabel;

    private User currentUser;
    private JPanel root;
    private JPanel mainArea;
    private JLabel pageTitle;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final Map<String, RoundedButton> navButtons = new LinkedHashMap<>();
    private final Map<String, Runnable> pageRefreshers = new LinkedHashMap<>();
    private Point dragOffset;

    private static class RoundedPanel extends JPanel {

        private final int radius;
        private final Color borderColor;
        private final int borderThickness;

        public RoundedPanel(int radius, Color bgColor, Color borderColor, int borderThickness) {
            this.radius = radius;
            this.borderColor = borderColor;
            this.borderThickness = borderThickness;
            setBackground(bgColor);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
            if (borderColor != null && borderThickness > 0) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(borderThickness));
                g2.draw(new RoundRectangle2D.Double(
                        borderThickness / 2.0,
                        borderThickness / 2.0,
                        w - borderThickness,
                        h - borderThickness,
                        radius,
                        radius
                ));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedBorder extends AbstractBorder {

        private final int radius;
        private final Color color;
        private final int thickness;
        private final Insets padding;

        public RoundedBorder(int radius, Color color, int thickness, Insets padding) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Double(
                    x + thickness / 2.0,
                    y + thickness / 2.0,
                    width - thickness,
                    height - thickness,
                    radius,
                    radius
            ));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return padding;
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = padding.left;
            insets.right = padding.right;
            insets.top = padding.top;
            insets.bottom = padding.bottom;
            return insets;
        }
    }

    private static class RoundedTextField extends JTextField {

        private final int radius;
        private final Color borderColor;

        public RoundedTextField(int radius, Color bg, Color fg, Color caret, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setOpaque(false);
            setBackground(bg);
            setForeground(fg);
            setCaretColor(caret);
            setBorder(new EmptyBorder(8, 12, 8, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, radius, radius));
            g2.dispose();
        }
    }

    private static class RoundedPasswordField extends JPasswordField {

        private final int radius;
        private final Color borderColor;

        public RoundedPasswordField(int radius, Color bg, Color fg, Color caret, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setOpaque(false);
            setBackground(bg);
            setForeground(fg);
            setCaretColor(caret);
            setBorder(new EmptyBorder(8, 12, 8, 12));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0.75, 0.75, getWidth() - 1.5, getHeight() - 1.5, radius, radius));
            g2.dispose();
        }
    }

    private class SeatToggleButton extends JToggleButton {

        private Color fillColor;
        private Color outlineColor;
        private int outlineWidth;

        public SeatToggleButton(String text, Color initialFill, Color initialOutline, int outlineWidth) {
            super(text);
            this.fillColor = initialFill;
            this.outlineColor = initialOutline;
            this.outlineWidth = outlineWidth;
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setFont(new Font(UI_FONT, Font.BOLD, 12));
            setForeground(Color.WHITE);
        }

        public void setSeatColors(Color fill, Color textColor, Color outline, int width) {
            this.fillColor = fill;
            this.outlineColor = outline;
            this.outlineWidth = width;
            setForeground(textColor);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, 12, 12));
            g2.setColor(outlineColor);
            g2.setStroke(new BasicStroke(outlineWidth));
            g2.draw(new RoundRectangle2D.Double(
                    outlineWidth / 2.0,
                    outlineWidth / 2.0,
                    w - outlineWidth,
                    h - outlineWidth,
                    12,
                    12
            ));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {

        private final int radius;
        private Color borderColor;
        private int borderThickness;

        public RoundedButton(String text, int radius, Color bg, Color fg, Color borderColor, int borderThickness) {
            super(text);
            this.radius = radius;
            this.borderColor = borderColor;
            this.borderThickness = borderThickness;
            setBackground(bg);
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        public void setBorderStyle(Color borderColor, int borderThickness) {
            this.borderColor = borderColor;
            this.borderThickness = borderThickness;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, radius, radius));
            if (borderColor != null && borderThickness > 0) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(borderThickness));
                g2.draw(new RoundRectangle2D.Double(
                        borderThickness / 2.0,
                        borderThickness / 2.0,
                        w - borderThickness,
                        h - borderThickness,
                        radius,
                        radius
                ));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class VectorIconButton extends RoundedButton {

        public enum IconType { CLOSE, FULLSCREEN, RESTORE, LOGOUT, PROFILE }

        private IconType iconType;

        public VectorIconButton(IconType iconType, String labelText, int radius, Color bg, Color fg, Color borderColor, int borderThickness) {
            super(labelText == null ? "" : labelText, radius, bg, fg, borderColor, borderThickness);
            this.iconType = iconType;
        }

        public void setIconType(IconType type) {
            this.iconType = type;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(getForeground());
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int w = getWidth();
            int h = getHeight();

            if (iconType == IconType.CLOSE) {
                int s = 6;
                int cx = w / 2;
                int cy = h / 2;
                g2.drawLine(cx - s, cy - s, cx + s, cy + s);
                g2.drawLine(cx + s, cy - s, cx - s, cy + s);
            } else if (iconType == IconType.FULLSCREEN) {
                int s = 7;
                int len = 4;
                int cx = w / 2;
                int cy = h / 2;
                g2.drawLine(cx - s, cy - s, cx - s + len, cy - s);
                g2.drawLine(cx - s, cy - s, cx - s, cy - s + len);
                g2.drawLine(cx + s, cy - s, cx + s - len, cy - s);
                g2.drawLine(cx + s, cy - s, cx + s, cy - s + len);
                g2.drawLine(cx - s, cy + s, cx - s + len, cy + s);
                g2.drawLine(cx - s, cy + s, cx - s, cy + s - len);
                g2.drawLine(cx + s, cy + s, cx + s - len, cy + s);
                g2.drawLine(cx + s, cy + s, cx + s, cy + s - len);
            } else if (iconType == IconType.RESTORE) {
                int cx = w / 2;
                int cy = h / 2;
                g2.drawRect(cx - 5, cy - 3, 8, 8);
                g2.drawLine(cx - 2, cy - 6, cx + 6, cy - 6);
                g2.drawLine(cx + 6, cy - 6, cx + 6, cy + 2);
            } else if (iconType == IconType.LOGOUT) {
                int ix = 16;
                int cy = h / 2;
                g2.drawLine(ix, cy - 6, ix + 5, cy - 6);
                g2.drawLine(ix, cy - 6, ix, cy + 6);
                g2.drawLine(ix, cy + 6, ix + 5, cy + 6);
                g2.drawLine(ix + 4, cy, ix + 13, cy);
                g2.drawLine(ix + 10, cy - 3, ix + 13, cy);
                g2.drawLine(ix + 10, cy + 3, ix + 13, cy);
            } else if (iconType == IconType.PROFILE) {
                int ix = 22;
                int cy = h / 2;
                g2.drawOval(ix - 4, cy - 7, 8, 8);
                g2.drawArc(ix - 7, cy + 2, 14, 9, 0, 180);
            }
            g2.dispose();
        }
    }

    public CinemaGUI() {
        this(new FileManager().loadData());
    }

    public CinemaGUI(CinemaSystem system) {
        this.system = (system == null) ? new FileManager().loadData() : system;
        setTitle("CineVerse | Cinema Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACK);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                applyWindowCornerShape();
            }
        });
        showLogin();
    }

    private void enableWindowDrag(JPanel dragBar) {
        dragBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset = e.getPoint();
            }
        });
        dragBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                boolean isMax = (getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
                if (!isMax && dragOffset != null) {
                    Point curr = e.getLocationOnScreen();
                    setLocation(curr.x - dragOffset.x, curr.y - dragOffset.y);
                }
            }
        });
    }

    private void applyWindowCornerShape() {
        if (isUndecorated() && getWidth() > 0 && getHeight() > 0) {
            boolean isMaximized = (getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
            if (isMaximized) {
                setShape(null);
            } else {
                setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 32, 32));
            }
        }
    }

    private void toggleFullScreen() {
        boolean isMax = (getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
        if (isMax) {
            setExtendedState(JFrame.NORMAL);
            setSize(1180, 780);
            setLocationRelativeTo(null);
            if (loginFsBtn != null) {
                loginFsBtn.setIconType(VectorIconButton.IconType.FULLSCREEN);
            }
            if (workspaceFsBtn != null) {
                workspaceFsBtn.setIconType(VectorIconButton.IconType.FULLSCREEN);
            }
        } else {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            if (loginFsBtn != null) {
                loginFsBtn.setIconType(VectorIconButton.IconType.RESTORE);
            }
            if (workspaceFsBtn != null) {
                workspaceFsBtn.setIconType(VectorIconButton.IconType.RESTORE);
            }
        }
        applyWindowCornerShape();
    }

    private void showLogin() {
        if (!isUndecorated() && !isDisplayable()) {
            setUndecorated(true);
        }

        RoundedPanel outer = new RoundedPanel(32, BACK, new Color(130, 96, 34), 2);
        outer.setLayout(new BorderLayout());

        JPanel topWindowBar = new JPanel(new BorderLayout());
        topWindowBar.setOpaque(false);
        topWindowBar.setBorder(new EmptyBorder(14, 22, 0, 18));
        enableWindowDrag(topWindowBar);

        JLabel winTag = new JLabel("CINEVERSE PORTAL");
        winTag.setForeground(new Color(175, 142, 68));
        winTag.setFont(new Font(UI_FONT, Font.BOLD, 12));

        boolean currentlyMax = (getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
        loginFsBtn = new VectorIconButton(
                currentlyMax ? VectorIconButton.IconType.RESTORE : VectorIconButton.IconType.FULLSCREEN,
                "", 16, new Color(56, 36, 22), GOLD_HOVER, new Color(130, 96, 34), 1
        );
        loginFsBtn.setPreferredSize(new Dimension(38, 32));
        loginFsBtn.setToolTipText("Toggle Full Screen");
        loginFsBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginFsBtn.setBackground(BROWN_NAV_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                loginFsBtn.setBackground(new Color(56, 36, 22));
            }
        });
        loginFsBtn.addActionListener(e -> toggleFullScreen());

        VectorIconButton closeBtn = new VectorIconButton(
                VectorIconButton.IconType.CLOSE, "", 16, new Color(45, 22, 20), GOLD_HOVER, new Color(130, 96, 34), 1
        );
        closeBtn.setPreferredSize(new Dimension(38, 32));
        closeBtn.setToolTipText("Exit Application");
        closeBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeBtn.setBackground(new Color(155, 35, 35));
                closeBtn.setForeground(WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                closeBtn.setBackground(new Color(45, 22, 20));
                closeBtn.setForeground(GOLD_HOVER);
            }
        });
        closeBtn.addActionListener(e -> System.exit(0));

        JPanel loginTopRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        loginTopRight.setOpaque(false);
        loginTopRight.add(loginFsBtn);
        loginTopRight.add(closeBtn);

        topWindowBar.add(winTag, BorderLayout.WEST);
        topWindowBar.add(loginTopRight, BorderLayout.EAST);
        outer.add(topWindowBar, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);

        RoundedPanel card = new RoundedPanel(34, CARD, new Color(150, 115, 35), 2);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 42, 30, 42));
        card.setPreferredSize(new Dimension(460, 610));

        JLabel brand = new JLabel("CINEVERSE", SwingConstants.CENTER);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.setForeground(GOLD);
        brand.setFont(new Font(DISPLAY_FONT, Font.BOLD, 36));

        JLabel subtitle = new JLabel("CINEMA MANAGEMENT SYSTEM", SwingConstants.CENTER);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font(UI_FONT, Font.BOLD, 13));

        JPanel modeSwitch = new JPanel(new GridLayout(1, 2, 10, 0));
        modeSwitch.setOpaque(false);
        modeSwitch.setMaximumSize(new Dimension(370, 40));
        modeSwitch.setAlignmentX(Component.CENTER_ALIGNMENT);

        RoundedButton tabSignIn = new RoundedButton("SIGN IN", 16, GOLD, Color.BLACK, GOLD_HOVER, 1);
        tabSignIn.setFont(new Font(UI_FONT, Font.BOLD, 13));

        RoundedButton tabRegister = new RoundedButton("CREATE ACCOUNT", 16, new Color(34, 28, 20), GOLD_HOVER, new Color(130, 96, 34), 1);
        tabRegister.setFont(new Font(UI_FONT, Font.BOLD, 13));

        modeSwitch.add(tabSignIn);
        modeSwitch.add(tabRegister);

        CardLayout authCards = new CardLayout();
        JPanel authContainer = new JPanel(authCards);
        authContainer.setOpaque(false);
        authContainer.setMaximumSize(new Dimension(370, 345));
        authContainer.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel signInBox = new JPanel();
        signInBox.setOpaque(false);
        signInBox.setLayout(new BoxLayout(signInBox, BoxLayout.Y_AXIS));

        JLabel userLbl = fieldLabel("USERNAME");
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedTextField username = new RoundedTextField(18, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        username.setFont(new Font(UI_FONT, Font.PLAIN, 16));
        username.setSelectionColor(new Color(110, 82, 24));
        username.setSelectedTextColor(Color.WHITE);
        username.setAlignmentX(Component.LEFT_ALIGNMENT);
        username.setPreferredSize(new Dimension(370, 46));
        username.setMaximumSize(new Dimension(370, 46));

        JLabel passLbl = fieldLabel("PASSWORD");
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPasswordField password = new RoundedPasswordField(18, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        password.setFont(new Font(UI_FONT, Font.PLAIN, 16));
        password.setSelectionColor(new Color(110, 82, 24));
        password.setSelectedTextColor(Color.WHITE);
        password.setAlignmentX(Component.LEFT_ALIGNMENT);
        password.setPreferredSize(new Dimension(370, 46));
        password.setMaximumSize(new Dimension(370, 46));

        RoundedButton signInBtn = new RoundedButton("SIGN IN", 20, GOLD, Color.BLACK, GOLD_HOVER, 1);
        signInBtn.setFont(new Font(UI_FONT, Font.BOLD, 15));
        signInBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInBtn.setPreferredSize(new Dimension(370, 46));
        signInBtn.setMaximumSize(new Dimension(370, 46));
        signInBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                signInBtn.setBackground(GOLD_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                signInBtn.setBackground(GOLD);
            }
        });

        signInBox.add(Box.createVerticalStrut(12));
        signInBox.add(userLbl);
        signInBox.add(Box.createVerticalStrut(8));
        signInBox.add(username);
        signInBox.add(Box.createVerticalStrut(18));
        signInBox.add(passLbl);
        signInBox.add(Box.createVerticalStrut(8));
        signInBox.add(password);
        signInBox.add(Box.createVerticalStrut(26));
        signInBox.add(signInBtn);

        JPanel registerBox = new JPanel();
        registerBox.setOpaque(false);
        registerBox.setLayout(new BoxLayout(registerBox, BoxLayout.Y_AXIS));

        JLabel regUserLbl = fieldLabel("USERNAME");
        regUserLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField regUsername = new RoundedTextField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        regUsername.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        regUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        regUsername.setPreferredSize(new Dimension(370, 38));
        regUsername.setMaximumSize(new Dimension(370, 38));

        JLabel regEmailLbl = fieldLabel("EMAIL");
        regEmailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedTextField regEmail = new RoundedTextField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        regEmail.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        regEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        regEmail.setPreferredSize(new Dimension(370, 38));
        regEmail.setMaximumSize(new Dimension(370, 38));

        JLabel regPassLbl = fieldLabel("PASSWORD (MIN 4 CHARS)");
        regPassLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField regPassword = new RoundedPasswordField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        regPassword.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        regPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        regPassword.setPreferredSize(new Dimension(370, 38));
        regPassword.setMaximumSize(new Dimension(370, 38));

        JLabel regConfirmLbl = fieldLabel("CONFIRM PASSWORD");
        regConfirmLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        RoundedPasswordField regConfirm = new RoundedPasswordField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        regConfirm.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        regConfirm.setAlignmentX(Component.LEFT_ALIGNMENT);
        regConfirm.setPreferredSize(new Dimension(370, 38));
        regConfirm.setMaximumSize(new Dimension(370, 38));

        RoundedButton registerBtn = new RoundedButton("CREATE CUSTOMER ACCOUNT", 18, GOLD, Color.BLACK, GOLD_HOVER, 1);
        registerBtn.setFont(new Font(UI_FONT, Font.BOLD, 14));
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerBtn.setPreferredSize(new Dimension(370, 42));
        registerBtn.setMaximumSize(new Dimension(370, 42));
        registerBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                registerBtn.setBackground(GOLD_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                registerBtn.setBackground(GOLD);
            }
        });

        registerBox.add(Box.createVerticalStrut(4));
        registerBox.add(regUserLbl);
        registerBox.add(Box.createVerticalStrut(4));
        registerBox.add(regUsername);
        registerBox.add(Box.createVerticalStrut(8));
        registerBox.add(regEmailLbl);
        registerBox.add(Box.createVerticalStrut(4));
        registerBox.add(regEmail);
        registerBox.add(Box.createVerticalStrut(8));
        registerBox.add(regPassLbl);
        registerBox.add(Box.createVerticalStrut(4));
        registerBox.add(regPassword);
        registerBox.add(Box.createVerticalStrut(8));
        registerBox.add(regConfirmLbl);
        registerBox.add(Box.createVerticalStrut(4));
        registerBox.add(regConfirm);
        registerBox.add(Box.createVerticalStrut(14));
        registerBox.add(registerBtn);

        authContainer.add(signInBox, "signin");
        authContainer.add(registerBox, "register");
        authCards.show(authContainer, "signin");

        tabSignIn.addActionListener(e -> {
            tabSignIn.setBackground(GOLD);
            tabSignIn.setForeground(Color.BLACK);
            tabRegister.setBackground(new Color(34, 28, 20));
            tabRegister.setForeground(GOLD_HOVER);
            authCards.show(authContainer, "signin");
        });

        tabRegister.addActionListener(e -> {
            tabRegister.setBackground(GOLD);
            tabRegister.setForeground(Color.BLACK);
            tabSignIn.setBackground(new Color(34, 28, 20));
            tabSignIn.setForeground(GOLD_HOVER);
            authCards.show(authContainer, "register");
        });

        card.add(brand);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));
        card.add(modeSwitch);
        card.add(Box.createVerticalStrut(10));
        card.add(authContainer);
        card.add(Box.createVerticalStrut(14));

        RoundedPanel demoBox = new RoundedPanel(18, new Color(30, 24, 18), new Color(110, 82, 32), 1);
        demoBox.setLayout(new BorderLayout());
        demoBox.setBorder(new EmptyBorder(10, 16, 10, 16));
        demoBox.setMaximumSize(new Dimension(370, 58));
        demoBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel demo = new JLabel("<html><center><font color='#F5CD58'><b>DEMO ACCOUNTS</b></font><br>admin / admin123 &nbsp;&nbsp; | &nbsp;&nbsp; user / 1234</center></html>", SwingConstants.CENTER);
        demo.setForeground(WHITE);
        demo.setFont(new Font(UI_FONT, Font.PLAIN, 13));
        demoBox.add(demo, BorderLayout.CENTER);
        card.add(demoBox);

        signInBtn.addActionListener(e -> {
            String name = username.getText().trim();
            String pass = new String(password.getPassword());
            if (name.isEmpty() || pass.isEmpty()) {
                warn("Please enter both username and password.");
                return;
            }
            User found = null;
            for (User u : system.getUsers()) {
                if (u != null && u.getUsername().equalsIgnoreCase(name)) {
                    found = system.login(u.getUsername(), pass);
                    break;
                }
            }
            if (found == null) {
                warn("Incorrect username or password.");
                return;
            }
            currentUser = found;
            showWorkspace();
        });
        username.addActionListener(e -> signInBtn.doClick());
        password.addActionListener(e -> signInBtn.doClick());

        registerBtn.addActionListener(e -> {
            String rUser = regUsername.getText().trim();
            String rMail = regEmail.getText().trim();
            String rPass = new String(regPassword.getPassword());
            String rConf = new String(regConfirm.getPassword());

            if (rUser.isEmpty() || rMail.isEmpty() || rPass.isEmpty() || rConf.isEmpty()) {
                warn("Please fill in all registration fields.");
                return;
            }
            if (!User.isValidEmail(rMail)) {
                warn("Please enter a valid email address.");
                return;
            }
            if (rPass.length() < 4) {
                warn("Password must be at least 4 characters.");
                return;
            }
            if (!rPass.equals(rConf)) {
                warn("Passwords do not match.");
                return;
            }
            for (User u : system.getUsers()) {
                if (u != null && u.getUsername().equalsIgnoreCase(rUser)) {
                    warn("Username is already taken.");
                    return;
                }
            }
            system.registerCustomer(rUser, rPass, rMail);
            JOptionPane.showMessageDialog(this, "Account created successfully! You can now sign in.", "CineVerse", JOptionPane.INFORMATION_MESSAGE);
            username.setText(rUser);
            password.setText("");
            regUsername.setText("");
            regEmail.setText("");
            regPassword.setText("");
            regConfirm.setText("");
            tabSignIn.doClick();
        });

        centerWrap.add(card);
        outer.add(centerWrap, BorderLayout.CENTER);
        setContentPane(outer);
        applyWindowCornerShape();
        revalidate();
        repaint();
    }

    private void showWorkspace() {
        pages.removeAll();
        navButtons.clear();
        pageRefreshers.clear();

        root = new RoundedPanel(30, BACK, new Color(120, 90, 32), 2);
        root.setLayout(new BorderLayout());

        RoundedPanel sidebar = new RoundedPanel(26, SIDE, new Color(95, 62, 34), 1);
        sidebar.setPreferredSize(new Dimension(242, 0));
        sidebar.setBorder(new EmptyBorder(25, 16, 20, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("CINEVERSE");
        logo.setForeground(GOLD);
        logo.setFont(new Font(DISPLAY_FONT, Font.BOLD, 26));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel sub = new JLabel("CINEMA SYSTEM");
        sub.setForeground(MUTED);
        sub.setFont(new Font(UI_FONT, Font.BOLD, 13));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(30));

        activeNavButton = null;
        if (currentUser instanceof Admin) {
            addNav(sidebar, "Overview", "overview");
            addNav(sidebar, "Manage Movies", "movies");
            addNav(sidebar, "Manage Halls", "halls");
            addNav(sidebar, "Manage Shows", "shows");
            addNav(sidebar, "Reports & Check-In", "reports");
        } else {
            addNav(sidebar, "Browse & Book", "browse");
            addNav(sidebar, "My Bookings", "bookings");
        }

        sidebar.add(Box.createVerticalGlue());

        RoundedPanel userCard = new RoundedPanel(18, new Color(34, 23, 16), new Color(110, 74, 42), 1);
        userCard.setLayout(new BorderLayout());
        userCard.setBorder(new EmptyBorder(10, 14, 10, 14));
        userCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        userCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarUserLabel = new JLabel("<html><b>" + currentUser.getUsername() + "</b><br><font color='#F5CD58'>" + currentUser.getRole() + "</font></html>");
        sidebarUserLabel.setForeground(WHITE);
        sidebarUserLabel.setFont(new Font(UI_FONT, Font.PLAIN, 13));
        userCard.add(sidebarUserLabel, BorderLayout.CENTER);
        sidebar.add(userCard);
        sidebar.add(Box.createVerticalStrut(10));

        VectorIconButton profileBtn = new VectorIconButton(
                VectorIconButton.IconType.PROFILE, "       Profile", 18, new Color(46, 36, 20), GOLD_HOVER, new Color(145, 110, 42), 1
        );
        profileBtn.setHorizontalAlignment(SwingConstants.LEFT);
        profileBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        profileBtn.setFont(new Font(UI_FONT, Font.BOLD, 14));
        profileBtn.setBorder(new EmptyBorder(10, 14, 10, 10));
        profileBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                profileBtn.setBackground(new Color(68, 52, 26));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                profileBtn.setBackground(new Color(46, 36, 20));
            }
        });
        profileBtn.addActionListener(e -> showProfileDialog());
        sidebar.add(profileBtn);
        sidebar.add(Box.createVerticalStrut(10));

        VectorIconButton logout = new VectorIconButton(
                VectorIconButton.IconType.LOGOUT, "       Log out", 18, BROWN_NAV, GOLD, new Color(145, 96, 52), 1
        );
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        logout.setFont(new Font(UI_FONT, Font.BOLD, 15));
        logout.setBorder(new EmptyBorder(11, 14, 11, 10));
        logout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                logout.setBackground(BROWN_NAV_HOVER);
                logout.setForeground(GOLD_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                logout.setBackground(BROWN_NAV);
                logout.setForeground(GOLD);
            }
        });
        logout.addActionListener(e -> {
            currentUser.logout();
            currentUser = null;
            showLogin();
        });
        sidebar.add(logout);

        JPanel sidebarWrap = new JPanel(new BorderLayout());
        sidebarWrap.setOpaque(false);
        sidebarWrap.setBorder(new EmptyBorder(12, 12, 12, 0));
        sidebarWrap.add(sidebar, BorderLayout.CENTER);

        mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(BACK);
        mainArea.setOpaque(false);
        mainArea.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        enableWindowDrag(header);

        pageTitle = new JLabel(currentUser instanceof Admin ? "Overview" : "Browse & Book");
        pageTitle.setForeground(WHITE);
        pageTitle.setFont(new Font(DISPLAY_FONT, Font.BOLD, 28));

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        RoundedPanel roleBadge = new RoundedPanel(18, CARD, new Color(130, 96, 34), 1);
        roleBadge.setLayout(new BorderLayout());
        roleBadge.setBorder(new EmptyBorder(8, 14, 8, 14));
        JLabel role = new JLabel(currentUser.getRole().toUpperCase() + " PORTAL");
        role.setForeground(GOLD);
        role.setFont(new Font(UI_FONT, Font.BOLD, 13));
        roleBadge.add(role, BorderLayout.CENTER);

        VectorIconButton winClose = new VectorIconButton(
                VectorIconButton.IconType.CLOSE, "", 16, new Color(45, 22, 20), GOLD_HOVER, new Color(130, 96, 34), 1
        );
        winClose.setPreferredSize(new Dimension(38, 34));
        winClose.setToolTipText("Exit Application");
        winClose.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                winClose.setBackground(new Color(155, 35, 35));
                winClose.setForeground(WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                winClose.setBackground(new Color(45, 22, 20));
                winClose.setForeground(GOLD_HOVER);
            }
        });
        winClose.addActionListener(e -> System.exit(0));

        boolean wsMax = (getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
        workspaceFsBtn = new VectorIconButton(
                wsMax ? VectorIconButton.IconType.RESTORE : VectorIconButton.IconType.FULLSCREEN,
                "", 16, new Color(56, 36, 22), GOLD_HOVER, new Color(130, 96, 34), 1
        );
        workspaceFsBtn.setPreferredSize(new Dimension(38, 34));
        workspaceFsBtn.setToolTipText("Toggle Full Screen");
        workspaceFsBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                workspaceFsBtn.setBackground(BROWN_NAV_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                workspaceFsBtn.setBackground(new Color(56, 36, 22));
            }
        });
        workspaceFsBtn.addActionListener(e -> toggleFullScreen());

        headerRight.add(roleBadge);
        headerRight.add(workspaceFsBtn);
        headerRight.add(winClose);

        header.add(pageTitle, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);
        mainArea.add(header, BorderLayout.NORTH);

        pages.setBackground(BACK);
        pages.setOpaque(false);
        if (currentUser instanceof Admin) {
            pages.add(adminOverview(), "overview");
            pages.add(adminMovies(), "movies");
            pages.add(adminHalls(), "halls");
            pages.add(adminShows(), "shows");
            pages.add(adminReports(), "reports");
            navigateTo("overview", "Overview");
        } else {
            pages.add(customerBrowse(), "browse");
            pages.add(customerBookings(), "bookings");
            navigateTo("browse", "Browse & Book");
        }
        mainArea.add(pages, BorderLayout.CENTER);
        root.add(sidebarWrap, BorderLayout.WEST);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
        applyWindowCornerShape();
        revalidate();
        repaint();
    }

    private void addNav(JPanel sidebar, String text, String pageKey) {
        RoundedButton b = (RoundedButton) navButton("  " + text);
        navButtons.put(pageKey, b);
        if (activeNavButton == null) {
            activeNavButton = b;
            b.setBackground(BROWN_NAV_ACTIVE);
            b.setForeground(GOLD_HOVER);
            b.setBorderStyle(GOLD, 2);
        }
        b.addActionListener(e -> navigateTo(pageKey, text));
        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(10));
    }

    private void navigateTo(String pageKey, String titleText) {
        RoundedButton target = navButtons.get(pageKey);
        if (target != null) {
            if (activeNavButton != null) {
                activeNavButton.setBackground(BROWN_NAV);
                activeNavButton.setForeground(GOLD);
                if (activeNavButton instanceof RoundedButton) {
                    ((RoundedButton) activeNavButton).setBorderStyle(new Color(145, 96, 52), 1);
                }
            }
            activeNavButton = target;
            target.setBackground(BROWN_NAV_ACTIVE);
            target.setForeground(GOLD_HOVER);
            target.setBorderStyle(GOLD, 2);
        }
        pageTitle.setText(titleText);
        Runnable refresher = pageRefreshers.get(pageKey);
        if (refresher != null) {
            refresher.run();
        }
        pageLayout.show(pages, pageKey);
    }

    private JPanel adminOverview() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(0, 14));

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 14));
        cards.setOpaque(false);

        JLabel moviesVal = new JLabel("0");
        moviesVal.setForeground(GOLD);
        moviesVal.setFont(new Font(DISPLAY_FONT, Font.BOLD, 38));

        JLabel showsVal = new JLabel("0");
        showsVal.setForeground(GOLD);
        showsVal.setFont(new Font(DISPLAY_FONT, Font.BOLD, 38));

        JLabel bookingsVal = new JLabel("0");
        bookingsVal.setForeground(GOLD);
        bookingsVal.setFont(new Font(DISPLAY_FONT, Font.BOLD, 32));

        JLabel revenueNote = new JLabel("0.00 EGP");
        revenueNote.setForeground(MUTED);
        revenueNote.setFont(new Font(UI_FONT, Font.BOLD, 14));

        cards.add(dynamicStatCard("MOVIES", moviesVal, new JLabel("Catalog titles")));
        cards.add(dynamicStatCard("SHOWS", showsVal, new JLabel("Scheduled screenings")));
        cards.add(dynamicStatCard("BOOKINGS & REVENUE", bookingsVal, revenueNote));
        p.add(cards, BorderLayout.NORTH);

        DefaultTableModel showModel = new DefaultTableModel(
                new Object[]{"Show ID", "Movie", "Hall", "Date & Time", "Price", "Booked Seats"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable showTable = styledTable(showModel);
        p.add(sectionPanel("SCHEDULED SHOWS", styledScrollPane(showTable)), BorderLayout.CENTER);

        Runnable refreshOverview = () -> {
            int bookedSeats = 0;
            showModel.setRowCount(0);
            for (Show s : system.getShows()) {
                int cap = s.getSeats().size();
                int taken = s.getBookedSeatsCount();
                bookedSeats += taken;
                showModel.addRow(new Object[]{
                    s.getShowId(),
                    s.getMovie().getTitle(),
                    s.getHall().getHallName(),
                    s.getFormattedShowTime(),
                    String.format("%.2f EGP", s.getTicketPrice()),
                    taken + " / " + cap
                });
            }
            long activeBookings = 0;
            for (Booking b : system.getBookings()) {
                if (b.getStatus() != BookingStatus.CANCELLED) {
                    activeBookings++;
                }
            }
            double revenue = system.getReportManager().getTotalRevenue(system.getPayments());
            moviesVal.setText(String.valueOf(system.getMovies().size()));
            showsVal.setText(String.valueOf(system.getShows().size()));
            bookingsVal.setText(activeBookings + " (" + bookedSeats + " seats)");
            revenueNote.setText(String.format("Confirmed Revenue: %.2f EGP", revenue));
        };
        pageRefreshers.put("overview", refreshOverview);
        refreshOverview.run();

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        JButton toMovies = primaryButton("Manage Movies");
        JButton toHalls = secondaryButton("Manage Halls");
        JButton toShows = secondaryButton("Manage Shows");
        JButton toReports = secondaryButton("Reports & Check-In");
        toMovies.addActionListener(e -> navigateTo("movies", "Manage Movies"));
        toHalls.addActionListener(e -> navigateTo("halls", "Manage Halls"));
        toShows.addActionListener(e -> navigateTo("shows", "Manage Shows"));
        toReports.addActionListener(e -> navigateTo("reports", "Reports & Check-In"));
        bottom.add(toMovies);
        bottom.add(toHalls);
        bottom.add(toShows);
        bottom.add(toReports);
        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    private JPanel adminMovies() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(14, 14));

        JPanel searchCard = panel();
        searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));
        searchCard.add(fieldLabel("SEARCH MOVIES:"));
        JTextField searchField = field();
        searchField.setPreferredSize(new Dimension(260, 40));
        JButton btnSearch = primaryButton("Search");
        JButton btnAll = secondaryButton("Show All");
        searchCard.add(searchField);
        searchCard.add(btnSearch);
        searchCard.add(btnAll);

        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Movie Title", "Genre", "Duration", "Rating", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = styledTable(model);

        Runnable loadAll = () -> refreshMovies(model, system.getMovies());
        pageRefreshers.put("movies", loadAll);
        loadAll.run();

        btnSearch.addActionListener(e -> refreshMovies(model, system.searchMovies(searchField.getText())));
        btnAll.addActionListener(e -> {
            searchField.setText("");
            loadAll.run();
        });

        p.add(searchCard, BorderLayout.NORTH);
        p.add(sectionPanel("MOVIE LIBRARY", styledScrollPane(table)), BorderLayout.CENTER);

        JPanel form = panel();
        form.setLayout(new GridLayout(2, 5, 10, 8));
        JTextField title = field();
        JTextField genre = field();
        JTextField duration = field();
        JTextField rating = field();
        JTextField description = field();

        form.add(fieldLabel("MOVIE TITLE"));
        form.add(fieldLabel("GENRE"));
        form.add(fieldLabel("DURATION (MIN)"));
        form.add(fieldLabel("RATING (0-10)"));
        form.add(fieldLabel("DESCRIPTION"));
        form.add(title);
        form.add(genre);
        form.add(duration);
        form.add(rating);
        form.add(description);

        JButton add = primaryButton("+  Add Movie");
        JButton update = secondaryButton("Update Selected");
        JButton delete = dangerButton("Delete Selected");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        p.add(bottom, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Movie m = findMovieById(Integer.parseInt(model.getValueAt(row, 0).toString()));
                if (m != null) {
                    title.setText(m.getTitle());
                    genre.setText(m.getGenre());
                    duration.setText(String.valueOf(m.getDurationMinutes()));
                    rating.setText(String.valueOf(m.getRating()));
                    description.setText(m.getDescription());
                }
            }
        });

        add.addActionListener(e -> {
            try {
                String t = title.getText().trim();
                String g = genre.getText().trim();
                int d = Integer.parseInt(duration.getText().trim());
                double r = rating.getText().trim().isEmpty() ? 8.0 : Double.parseDouble(rating.getText().trim());
                if (t.isEmpty() || g.isEmpty() || d <= 0 || r < 0.0 || r > 10.0) {
                    throw new IllegalArgumentException();
                }
                if (!system.addMovie(t, g, d, r, description.getText().trim())) {
                    warn("Movie already exists or has invalid details.");
                    return;
                }
                loadAll.run();
                clear(title, genre, duration, rating, description);
            } catch (Exception ex) {
                warn("Enter a valid title, genre, positive duration, and rating (0-10).");
            }
        });

        update.addActionListener(e -> {
            Movie m = selectedMovie(table, model);
            if (m == null) {
                warn("Select a movie from the table first.");
                return;
            }
            try {
                String t = title.getText().trim();
                String g = genre.getText().trim();
                int d = Integer.parseInt(duration.getText().trim());
                double r = rating.getText().trim().isEmpty() ? m.getRating() : Double.parseDouble(rating.getText().trim());
                if (t.isEmpty() || g.isEmpty() || d <= 0 || r < 0.0 || r > 10.0) {
                    throw new IllegalArgumentException();
                }
                system.updateMovie(m.getMovieId(), t, g, d, r, description.getText().trim());
                loadAll.run();
            } catch (Exception ex) {
                warn("Check the movie details and try again.");
            }
        });

        delete.addActionListener(e -> {
            Movie m = selectedMovie(table, model);
            if (m == null) {
                warn("Select a movie first.");
                return;
            }
            for (Show s : system.getShows()) {
                if (s.getMovie() != null && s.getMovie().getMovieId() == m.getMovieId()) {
                    warn("This movie has scheduled shows. Remove those shows first.");
                    return;
                }
            }
            if (JOptionPane.showConfirmDialog(this, "Delete " + m.getTitle() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                system.deleteMovie(m.getMovieId());
                loadAll.run();
                clear(title, genre, duration, rating, description);
            }
        });

        return p;
    }

    private JPanel adminHalls() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(14, 14));

        JPanel leftSide = new JPanel(new BorderLayout(0, 12));
        leftSide.setOpaque(false);

        DefaultTableModel hallsModel = new DefaultTableModel(new Object[]{"ID", "Hall Name", "Rows", "Seats/Row", "Capacity"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable hallsTable = styledTable(hallsModel);

        JPanel addHallForm = panel();
        addHallForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtHallName = field();
        JTextField txtRows = field();
        JTextField txtCols = field();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        addHallForm.add(fieldLabel("HALL NAME"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addHallForm.add(txtHallName, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        addHallForm.add(fieldLabel("ROWS (1-8)"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addHallForm.add(txtRows, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        addHallForm.add(fieldLabel("SEATS / ROW (1-10)"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        addHallForm.add(txtCols, gbc);

        JButton btnAddHall = primaryButton("+  Add Hall & Generate Seats");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 6, 4, 6);
        addHallForm.add(btnAddHall, gbc);

        leftSide.add(sectionPanel("CINEMA HALLS", styledScrollPane(hallsTable)), BorderLayout.CENTER);
        leftSide.add(addHallForm, BorderLayout.SOUTH);

        JPanel rightSide = panel();
        rightSide.setLayout(new BorderLayout(0, 12));

        RoundedPanel screenBanner = new RoundedPanel(16, new Color(45, 45, 45), new Color(130, 96, 34), 1);
        screenBanner.setLayout(new BorderLayout());
        screenBanner.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel screen = new JLabel("HALL SEAT GRID PREVIEW", SwingConstants.CENTER);
        screen.setForeground(GOLD_HOVER);
        screen.setFont(new Font(UI_FONT, Font.BOLD, 14));
        screenBanner.add(screen, BorderLayout.CENTER);

        JPanel gridPreview = new JPanel(new GridLayout(5, 8, 8, 8));
        gridPreview.setOpaque(false);

        JPanel gridWrap = new JPanel(new GridBagLayout());
        gridWrap.setOpaque(false);
        gridWrap.add(gridPreview);

        JLabel seatInfoLabel = new JLabel("Select a hall on the left and click any seat to inspect details.", SwingConstants.CENTER);
        seatInfoLabel.setForeground(GOLD_HOVER);
        seatInfoLabel.setFont(new Font(UI_FONT, Font.BOLD, 13));

        JPanel hallLegend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        hallLegend.setOpaque(false);
        hallLegend.add(legendItem(AVAILABLE_SEAT, "Standard Seat"));
        hallLegend.add(legendItem(VIP_SEAT, "VIP Seat (Last Row)"));

        JPanel previewFooter = new JPanel(new BorderLayout(0, 6));
        previewFooter.setOpaque(false);
        previewFooter.add(hallLegend, BorderLayout.NORTH);
        previewFooter.add(seatInfoLabel, BorderLayout.SOUTH);

        rightSide.add(screenBanner, BorderLayout.NORTH);
        rightSide.add(gridWrap, BorderLayout.CENTER);
        rightSide.add(previewFooter, BorderLayout.SOUTH);

        Runnable renderGrid = () -> {
            int row = hallsTable.getSelectedRow();
            if (row < 0) {
                return;
            }
            int hallId = Integer.parseInt(hallsModel.getValueAt(row, 0).toString());
            Hall selected = null;
            for (Hall h : system.getHalls()) {
                if (h.getHallId() == hallId) {
                    selected = h;
                    break;
                }
            }
            if (selected == null) {
                return;
            }
            gridPreview.removeAll();
            gridPreview.setLayout(new GridLayout(selected.getRows(), selected.getSeatsPerRow(), 8, 8));
            for (Seat s : selected.getSeats()) {
                boolean isVip = "VIP".equalsIgnoreCase(s.getSeatType());
                SeatToggleButton btn = new SeatToggleButton(
                        s.getSeatLabel(),
                        isVip ? VIP_SEAT : AVAILABLE_SEAT,
                        isVip ? GOLD_HOVER : new Color(105, 220, 150),
                        isVip ? 2 : 1
                );
                btn.setPreferredSize(new Dimension(50, 44));
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                btn.addActionListener(e -> {
                    btn.setSelected(false);
                    seatInfoLabel.setText(s.getSeatDetails());
                });
                gridPreview.add(btn);
            }
            seatInfoLabel.setText(selected.getHallName() + "  |  Total Capacity: " + selected.getCapacity() + " seats");
            gridPreview.revalidate();
            gridPreview.repaint();
        };

        hallsTable.getSelectionModel().addListSelectionListener(e -> renderGrid.run());

        Runnable refreshHalls = () -> {
            hallsModel.setRowCount(0);
            for (Hall h : system.getHalls()) {
                hallsModel.addRow(new Object[]{
                    h.getHallId(),
                    h.getHallName(),
                    h.getRows(),
                    h.getSeatsPerRow(),
                    h.getCapacity()
                });
            }
            if (!system.getHalls().isEmpty() && hallsTable.getSelectedRow() < 0) {
                hallsTable.setRowSelectionInterval(0, 0);
            }
            renderGrid.run();
        };
        pageRefreshers.put("halls", refreshHalls);
        refreshHalls.run();

        btnAddHall.addActionListener(e -> {
            try {
                String name = txtHallName.getText().trim();
                int r = Integer.parseInt(txtRows.getText().trim());
                int c = Integer.parseInt(txtCols.getText().trim());
                if (name.isEmpty() || r < 1 || r > 8 || c < 1 || c > 10) {
                    warn("Enter a valid hall name, rows (1-8), and seats per row (1-10).");
                    return;
                }
                Hall created = system.addHall(name, r, c);
                if (created == null) {
                    warn("A hall with that name already exists.");
                    return;
                }
                clear(txtHallName, txtRows, txtCols);
                refreshHalls.run();
                hallsTable.setRowSelectionInterval(hallsModel.getRowCount() - 1, hallsModel.getRowCount() - 1);
            } catch (NumberFormatException ex) {
                warn("Rows and Seats/Row must be valid whole numbers.");
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftSide, rightSide);
        split.setResizeWeight(0.45);
        split.setDividerSize(12);
        split.setBorder(null);
        split.setOpaque(false);

        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private JPanel adminShows() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(14, 14));

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Show ID", "Movie", "Hall", "Date & Time", "Price (EGP)", "Available Seats"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = styledTable(model);

        JPanel form = panel();
        form.setLayout(new GridLayout(2, 4, 10, 8));

        JComboBox<Movie> movieCombo = new JComboBox<>();
        styleCombo(movieCombo);
        movieCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Movie m = (Movie) value;
                l.setText(m == null ? "" : m.getTitle());
                l.setForeground(WHITE);
                l.setBackground(isSelected ? new Color(92, 67, 20) : CARD);
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                return l;
            }
        });

        JComboBox<Hall> hallCombo = new JComboBox<>();
        styleCombo(hallCombo);
        hallCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Hall h = (Hall) value;
                l.setText(h == null ? "" : h.toString());
                l.setForeground(WHITE);
                l.setBackground(isSelected ? new Color(92, 67, 20) : CARD);
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                return l;
            }
        });

        JTextField dateField = field();
        dateField.setText(LocalDateTime.now().plusDays(1).withHour(21).withMinute(0)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));

        JTextField priceField = field();
        priceField.setText("150");

        form.add(fieldLabel("SELECT MOVIE"));
        form.add(fieldLabel("SELECT HALL"));
        form.add(fieldLabel("DATE & TIME (yyyy-MM-dd HH:mm)"));
        form.add(fieldLabel("TICKET PRICE (EGP)"));
        form.add(movieCombo);
        form.add(hallCombo);
        form.add(dateField);
        form.add(priceField);

        Runnable refreshShowsData = () -> {
            movieCombo.removeAllItems();
            for (Movie m : system.getMovies()) {
                movieCombo.addItem(m);
            }
            hallCombo.removeAllItems();
            for (Hall h : system.getHalls()) {
                hallCombo.addItem(h);
            }
            refreshShows(model);
        };
        pageRefreshers.put("shows", refreshShowsData);
        refreshShowsData.run();

        p.add(sectionPanel("SHOW SCHEDULE", styledScrollPane(table)), BorderLayout.CENTER);

        JButton schedule = primaryButton("+  Schedule Show");
        JButton remove = dangerButton("Delete Selected Show");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        buttons.setOpaque(false);
        buttons.add(schedule);
        buttons.add(remove);

        JPanel bottom = new JPanel(new BorderLayout(0, 12));
        bottom.setOpaque(false);
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        p.add(bottom, BorderLayout.SOUTH);

        schedule.addActionListener(e -> {
            try {
                Movie selectedMovie = (Movie) movieCombo.getSelectedItem();
                Hall selectedHall = (Hall) hallCombo.getSelectedItem();
                if (selectedMovie == null || selectedHall == null) {
                    warn("Both a movie and a hall are required.");
                    return;
                }
                LocalDateTime dt = LocalDateTime.parse(dateField.getText().trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                double amount = Double.parseDouble(priceField.getText().trim());
                if (amount <= 0) {
                    throw new IllegalArgumentException();
                }
                system.scheduleShow(selectedMovie, selectedHall, dt, amount);
                refreshShows(model);
            } catch (DateTimeParseException ex) {
                warn("Use format yyyy-MM-dd HH:mm (for example: 2026-12-20 20:30).");
            } catch (Exception ex) {
                warn("Enter a valid date/time and positive ticket price.");
            }
        });

        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                warn("Select a show first.");
                return;
            }
            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            Show s = findShowById(id);
            if (s == null) {
                return;
            }
            for (Booking b : system.getBookings()) {
                if (b.getShowId() == id && b.getStatus() != BookingStatus.CANCELLED) {
                    warn("This show has active bookings and cannot be deleted.");
                    return;
                }
            }
            system.manageShows("DELETE", s);
            refreshShows(model);
        });

        return p;
    }

    private JPanel adminReports() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(12, 12));

        JPanel topCard = panel();
        topCard.setLayout(new GridLayout(2, 1, 0, 10));

        JPanel checkInRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        checkInRow.setOpaque(false);
        checkInRow.add(fieldLabel("TICKET CHECK-IN:"));
        JTextField txtCode = field();
        txtCode.setPreferredSize(new Dimension(230, 40));
        txtCode.setToolTipText("Enter Ticket Code (e.g. TKT-09001-XXXXX) or Booking ID");
        JButton btnCheckIn = primaryButton("Confirm Attendance (USED)");
        JLabel lblCheckStatus = new JLabel(" ");
        lblCheckStatus.setFont(new Font(UI_FONT, Font.BOLD, 13));
        lblCheckStatus.setForeground(GOLD_HOVER);

        checkInRow.add(txtCode);
        checkInRow.add(btnCheckIn);
        checkInRow.add(lblCheckStatus);

        JPanel reportBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        reportBtns.setOpaque(false);
        JButton btnFull = primaryButton("Full System Report");
        JButton btnRev = secondaryButton("1. Revenue");
        JButton btnMovies = secondaryButton("2. Most Booked Movies");
        JButton btnOcc = secondaryButton("3. Hall Occupancy");
        JButton btnTickets = secondaryButton("4. Tickets & Attendance");

        reportBtns.add(btnFull);
        reportBtns.add(btnRev);
        reportBtns.add(btnMovies);
        reportBtns.add(btnOcc);
        reportBtns.add(btnTickets);

        topCard.add(checkInRow);
        topCard.add(reportBtns);

        JTextArea report = new JTextArea();
        report.setEditable(false);
        report.setBackground(CARD);
        report.setForeground(WHITE);
        report.setFont(new Font("Consolas", Font.PLAIN, 14));
        report.setCaretColor(WHITE);
        report.setBorder(new EmptyBorder(16, 16, 16, 16));

        Runnable showFullReport = () -> {
            String header = "CINEVERSE  |  EXECUTIVE MANAGEMENT REPORT\n"
                    + "============================================================\n\n";
            String body = system.getReportManager().generateFullReport(
                    system.getBookings(),
                    system.getPayments(),
                    system.getShows(),
                    system.getTickets()
            );
            report.setText(header + body);
            report.setCaretPosition(0);
        };
        pageRefreshers.put("reports", showFullReport);
        showFullReport.run();

        btnFull.addActionListener(e -> showFullReport.run());
        btnRev.addActionListener(e -> {
            report.setText(system.getReportManager().generateRevenueReport(system.getBookings(), system.getPayments()));
            report.setCaretPosition(0);
        });
        btnMovies.addActionListener(e -> {
            report.setText(system.getReportManager().generateMostBookedMoviesReport(system.getBookings()));
            report.setCaretPosition(0);
        });
        btnOcc.addActionListener(e -> {
            report.setText(system.getReportManager().generateOccupancyReport(system.getShows()));
            report.setCaretPosition(0);
        });
        btnTickets.addActionListener(e -> {
            report.setText(system.getReportManager().generateTicketsAttendanceReport(system.getTickets()));
            report.setCaretPosition(0);
        });

        btnCheckIn.addActionListener(e -> {
            String code = txtCode.getText().trim();
            if (system.markTicketAsUsed(code)) {
                txtCode.setText("");
                lblCheckStatus.setForeground(new Color(52, 211, 153));
                lblCheckStatus.setText("Ticket verified and marked as USED.");
                showFullReport.run();
            } else {
                lblCheckStatus.setForeground(new Color(255, 107, 107));
                lblCheckStatus.setText("Invalid, unpaid, cancelled, or already used ticket.");
            }
        });

        p.add(topCard, BorderLayout.NORTH);
        p.add(sectionPanel("BUSINESS & ANALYTICS REPORT", styledScrollPane(report)), BorderLayout.CENTER);
        return p;
    }

    private JPanel customerBrowse() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(14, 14));

        JPanel selection = panel();
        selection.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0;
        selection.add(fieldLabel("SEARCH SHOW:"), c);

        JTextField searchShowField = field();
        searchShowField.setPreferredSize(new Dimension(200, 42));
        c.gridx = 1;
        c.weightx = 0.4;
        selection.add(searchShowField, c);

        JPanel filterBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterBtns.setOpaque(false);
        JButton btnFilter = primaryButton("Filter");
        JButton btnShowAll = secondaryButton("Show All");
        filterBtns.add(btnFilter);
        filterBtns.add(btnShowAll);
        c.gridx = 2;
        c.weightx = 0;
        selection.add(filterBtns, c);

        JLabel total = new JLabel("0 seats selected  |  Total: 0.00 EGP", SwingConstants.RIGHT);
        total.setForeground(GOLD);
        total.setFont(new Font(UI_FONT, Font.BOLD, 15));
        c.gridx = 3;
        c.weightx = 0.6;
        selection.add(total, c);

        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0;
        selection.add(fieldLabel("AVAILABLE SHOW:"), c);

        JComboBox<Show> shows = new JComboBox<>();
        styleCombo(shows);
        shows.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                Show s = (Show) value;
                if (s == null) {
                    l.setText("No matching shows available");
                } else {
                    l.setText(s.getMovie().getTitle() + "  [" + s.getMovie().getGenre() + "]  |  "
                            + s.getHall().getHallName() + "  |  " + s.getFormattedShowTime()
                            + "  |  " + String.format("%.2f EGP", s.getTicketPrice())
                            + "  (" + s.getAvailableSeats().size() + " free)");
                }
                l.setForeground(WHITE);
                l.setBackground(isSelected ? new Color(92, 67, 20) : CARD);
                l.setBorder(new EmptyBorder(8, 10, 8, 10));
                return l;
            }
        });
        c.gridx = 1;
        c.gridwidth = 3;
        c.weightx = 1.0;
        selection.add(shows, c);

        JPanel seatsPanel = panel();
        seatsPanel.setLayout(new BorderLayout(0, 12));

        RoundedPanel screenBanner = new RoundedPanel(16, new Color(45, 45, 45), new Color(130, 96, 34), 1);
        screenBanner.setLayout(new BorderLayout());
        screenBanner.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel screen = new JLabel("CINEMA SCREEN", SwingConstants.CENTER);
        screen.setForeground(GOLD_HOVER);
        screen.setFont(new Font(UI_FONT, Font.BOLD, 14));
        screenBanner.add(screen, BorderLayout.CENTER);
        seatsPanel.add(screenBanner, BorderLayout.NORTH);

        JPanel seatGrid = new JPanel(new GridLayout(5, 8, 8, 8));
        seatGrid.setOpaque(false);

        JPanel seatContainer = new JPanel(new GridBagLayout());
        seatContainer.setBackground(CARD);
        seatContainer.add(seatGrid);

        JScrollPane seatScroll = new JScrollPane(seatContainer);
        seatScroll.setBorder(BorderFactory.createEmptyBorder());
        seatScroll.getViewport().setBackground(CARD);
        seatScroll.getVerticalScrollBar().setUnitIncrement(18);
        seatsPanel.add(seatScroll, BorderLayout.CENTER);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 5));
        legend.setOpaque(false);
        legend.add(legendItem(AVAILABLE_SEAT, "Standard Available"));
        legend.add(legendItem(VIP_SEAT, "VIP Available"));
        legend.add(legendItem(SELECTED_SEAT, "Selected"));
        legend.add(legendItem(BOOKED_SEAT, "Booked / Unavailable"));
        seatsPanel.add(legend, BorderLayout.SOUTH);

        final List<SeatToggleButton> toggles = new ArrayList<>();
        final List<Seat> mappedSeats = new ArrayList<>();

        Runnable[] refreshSeats = new Runnable[1];
        refreshSeats[0] = () -> {
            seatGrid.removeAll();
            toggles.clear();
            mappedSeats.clear();
            Show s = (Show) shows.getSelectedItem();
            if (s != null && s.getHall() != null) {
                int rows = Math.max(1, s.getHall().getRows());
                int cols = Math.max(1, s.getHall().getSeatsPerRow());
                seatGrid.setLayout(new GridLayout(rows, cols, 8, 8));
                for (Seat seat : s.getSeats()) {
                    boolean free = !seat.isBooked();
                    boolean isVip = "VIP".equalsIgnoreCase(seat.getSeatType());
                    Color baseFill = !free ? BOOKED_SEAT : (isVip ? VIP_SEAT : AVAILABLE_SEAT);
                    Color baseOutline = !free ? new Color(245, 125, 125) : (isVip ? GOLD_HOVER : new Color(105, 220, 150));

                    SeatToggleButton b = new SeatToggleButton(seat.getSeatNumber(), baseFill, baseOutline, isVip && free ? 2 : 1);
                    b.setPreferredSize(new Dimension(52, 46));
                    b.setMinimumSize(new Dimension(52, 46));
                    b.setMaximumSize(new Dimension(52, 46));
                    b.setEnabled(free);
                    b.setCursor(Cursor.getPredefinedCursor(free ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    b.setToolTipText(seat.getSeatNumber() + " (" + seat.getSeatType() + ") - " + (free ? "Available" : "Booked"));
                    b.addActionListener(ev -> {
                        if (b.isSelected()) {
                            b.setSeatColors(SELECTED_SEAT, Color.BLACK, new Color(255, 235, 160), 2);
                        } else {
                            b.setSeatColors(baseFill, Color.WHITE, baseOutline, isVip ? 2 : 1);
                        }
                        updateSelectedTotal(total, toggles, s);
                    });
                    toggles.add(b);
                    mappedSeats.add(seat);
                    seatGrid.add(b);
                }
            }
            updateSelectedTotal(total, toggles, s);
            seatGrid.revalidate();
            seatGrid.repaint();
        };

        Runnable populateShowsCombo = () -> {
            Show previous = (Show) shows.getSelectedItem();
            String q = searchShowField.getText().trim().toLowerCase();
            shows.removeAllItems();
            for (Show s : system.getShows()) {
                String title = s.getMovie().getTitle().toLowerCase();
                String genre = s.getMovie().getGenre().toLowerCase();
                if (q.isEmpty() || title.contains(q) || genre.contains(q)) {
                    shows.addItem(s);
                }
            }
            if (previous != null) {
                for (int i = 0; i < shows.getItemCount(); i++) {
                    if (shows.getItemAt(i).getShowId() == previous.getShowId()) {
                        shows.setSelectedIndex(i);
                        break;
                    }
                }
            }
            refreshSeats[0].run();
        };
        pageRefreshers.put("browse", populateShowsCombo);
        populateShowsCombo.run();

        shows.addActionListener(e -> refreshSeats[0].run());
        btnFilter.addActionListener(e -> populateShowsCombo.run());
        btnShowAll.addActionListener(e -> {
            searchShowField.setText("");
            populateShowsCombo.run();
        });

        JButton refresh = secondaryButton("Refresh Seats");
        refresh.addActionListener(e -> populateShowsCombo.run());

        JButton book = primaryButton("Confirm Booking & Pay");
        book.addActionListener(e -> {
            Show s = (Show) shows.getSelectedItem();
            if (s == null) {
                warn("There are no shows available.");
                return;
            }
            List<Seat> chosen = new ArrayList<>();
            for (int i = 0; i < toggles.size(); i++) {
                if (toggles.get(i).isSelected()) {
                    chosen.add(mappedSeats.get(i));
                }
            }
            if (chosen.isEmpty()) {
                warn("Select at least one available seat.");
                return;
            }
            Booking booking = system.manageBookings((Customer) currentUser, s, chosen);
            if (booking == null) {
                warn("Booking could not be completed. One or more seats are unavailable.");
                populateShowsCombo.run();
                return;
            }
            populateShowsCombo.run();
            showPaymentTicketDialog(booking);
            populateShowsCombo.run();
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(refresh);
        bottom.add(book);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(selection, BorderLayout.NORTH);
        center.add(seatsPanel, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel customerBookings() {
        JPanel p = pagePanel();
        p.setLayout(new BorderLayout(12, 12));

        DefaultTableModel model = new DefaultTableModel(new Object[]{"Booking ID", "Movie", "Show Time", "Seats", "Total (EGP)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = styledTable(model);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (Booking b : system.getBookingsForCustomer(currentUser.getUserId())) {
                model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getMovieTitle(),
                    b.getShowTimeText(),
                    b.getSeatLabelsSummary(),
                    String.format("%.2f", b.getTotalAmount()),
                    b.getStatus()
                });
            }
        };
        pageRefreshers.put("bookings", refresh);
        refresh.run();

        p.add(sectionPanel("YOUR BOOKINGS & ELECTRONIC TICKETS", styledScrollPane(table)), BorderLayout.CENTER);

        JButton reload = secondaryButton("Refresh Bookings");
        reload.addActionListener(e -> refresh.run());

        JButton payOrTicket = primaryButton("Pay / View E-Ticket");
        payOrTicket.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                warn("Select a booking from the table first.");
                return;
            }
            int bookingId = Integer.parseInt(model.getValueAt(row, 0).toString());
            Booking target = findBookingById(bookingId);
            if (target != null) {
                showPaymentTicketDialog(target);
                refresh.run();
            }
        });

        JButton cancelBooking = dangerButton("Cancel Selected Booking");
        cancelBooking.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                warn("Select a booking from the table first.");
                return;
            }
            int bookingId = Integer.parseInt(model.getValueAt(row, 0).toString());
            if (JOptionPane.showConfirmDialog(this, "Cancel Booking #" + bookingId + " and release seats?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            if (!system.cancelBooking(bookingId)) {
                warn("Cannot cancel this booking (already CANCELLED or USED).");
                return;
            }
            refresh.run();
            JOptionPane.showMessageDialog(this, "Booking #" + bookingId + " cancelled, seats released, and eligible payment refunded.", "CineVerse", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.add(reload);
        bottom.add(payOrTicket);
        bottom.add(cancelBooking);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void showPaymentTicketDialog(Booking booking) {
        if (booking == null) {
            return;
        }
        JDialog dialog = new JDialog(this, "CineVerse | Checkout & Electronic Ticket", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.getContentPane().setBackground(BACK);
        dialog.setLayout(new BorderLayout());

        JPanel wrapper = new JPanel(new BorderLayout(12, 12));
        wrapper.setBackground(BACK);
        wrapper.setBorder(new EmptyBorder(16, 18, 16, 18));

        RoundedPanel payCard = new RoundedPanel(24, CARD, new Color(130, 96, 34), 1);
        payCard.setLayout(new GridBagLayout());
        payCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("CHECKOUT & ELECTRONIC TICKET");
        title.setForeground(GOLD);
        title.setFont(new Font(DISPLAY_FONT, Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        payCard.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        payCard.add(fieldLabel("BOOKING:"), gbc);
        JLabel lblSummary = new JLabel("#" + booking.getBookingId() + "  |  " + booking.getMovieTitle() + " (" + booking.getSeatLabelsSummary() + ")");
        lblSummary.setForeground(WHITE);
        lblSummary.setFont(new Font(UI_FONT, Font.BOLD, 14));
        gbc.gridx = 1;
        payCard.add(lblSummary, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        payCard.add(fieldLabel("AMOUNT DUE:"), gbc);
        JLabel lblAmount = new JLabel(String.format("%.2f EGP", booking.getTotalAmount()));
        lblAmount.setForeground(GOLD_HOVER);
        lblAmount.setFont(new Font(DISPLAY_FONT, Font.BOLD, 16));
        gbc.gridx = 1;
        payCard.add(lblAmount, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        payCard.add(fieldLabel("PAYMENT METHOD:"), gbc);

        JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"Credit Card", "Vodafone Cash", "InstaPay", "Cash"});
        styleCombo(cmbMethod);
        cmbMethod.setPreferredSize(new Dimension(250, 40));
        cmbMethod.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setForeground(WHITE);
                l.setBackground(isSelected ? new Color(92, 67, 20) : CARD);
                l.setBorder(new EmptyBorder(6, 10, 6, 10));
                return l;
            }
        });
        gbc.gridx = 1;
        payCard.add(cmbMethod, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        payCard.add(fieldLabel("CARD / WALLET REF:"), gbc);

        RoundedTextField txtRef = new RoundedTextField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        txtRef.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        txtRef.setPreferredSize(new Dimension(250, 40));
        txtRef.setText("4532-8810-9921-1024");
        gbc.gridx = 1;
        payCard.add(txtRef, gbc);

        cmbMethod.addActionListener(e -> {
            String m = (String) cmbMethod.getSelectedItem();
            if ("Credit Card".equals(m)) {
                txtRef.setText("4532-8810-9921-1024");
            } else if ("Vodafone Cash".equals(m)) {
                txtRef.setText("01012345678");
            } else if ("InstaPay".equals(m)) {
                txtRef.setText("customer@instapay");
            } else {
                txtRef.setText("CASH-COUNTER");
            }
        });

        JLabel lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font(UI_FONT, Font.BOLD, 13));
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        payCard.add(lblStatus, gbc);

        JButton btnPay = primaryButton("Pay & Generate Ticket");
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        payCard.add(btnPay, gbc);

        JTextArea ticketArea = new JTextArea(13, 46);
        ticketArea.setEditable(false);
        ticketArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        ticketArea.setBackground(CARD);
        ticketArea.setForeground(WHITE);
        ticketArea.setBorder(new EmptyBorder(12, 14, 12, 14));

        JButton btnPrint = secondaryButton("Print Ticket");
        JButton btnClose = dangerButton("Close");
        btnClose.addActionListener(e -> dialog.dispose());

        Ticket existing = system.findTicketForBooking(booking.getBookingId());
        if (booking.getStatus() == BookingStatus.PAID || booking.getStatus() == BookingStatus.USED) {
            btnPay.setEnabled(false);
            cmbMethod.setEnabled(false);
            txtRef.setEnabled(false);
            btnPrint.setEnabled(existing != null);
            ticketArea.setText(existing != null ? existing.printTicket() : "Payment recorded.");
        } else if (booking.getStatus() == BookingStatus.CANCELLED) {
            btnPay.setEnabled(false);
            cmbMethod.setEnabled(false);
            txtRef.setEnabled(false);
            btnPrint.setEnabled(false);
            ticketArea.setText("This booking has been cancelled.");
        } else {
            btnPrint.setEnabled(false);
            ticketArea.setText("Complete payment above to issue your Electronic Ticket.");
        }

        btnPay.addActionListener(e -> {
            String method = (String) cmbMethod.getSelectedItem();
            String ref = txtRef.getText().trim();
            Ticket ticket = system.managePayments(booking, method, ref);
            if (ticket == null) {
                lblStatus.setForeground(new Color(255, 107, 107));
                lblStatus.setText("Payment failed. Check card (12-16 digits), wallet (01xxxxxxxxx), or InstaPay ref.");
                return;
            }
            lblStatus.setForeground(new Color(52, 211, 153));
            lblStatus.setText("Payment confirmed! Electronic Ticket issued.");
            btnPay.setEnabled(false);
            cmbMethod.setEnabled(false);
            txtRef.setEnabled(false);
            btnPrint.setEnabled(true);
            ticketArea.setText(ticket.printTicket());
        });

        btnPrint.addActionListener(e -> {
            try {
                ticketArea.print();
            } catch (PrinterException ex) {
                lblStatus.setForeground(new Color(255, 107, 107));
                lblStatus.setText("Unable to open printer dialog.");
            }
        });

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        bottomBar.setOpaque(false);
        bottomBar.add(btnPrint);
        bottomBar.add(btnClose);

        wrapper.add(payCard, BorderLayout.NORTH);
        wrapper.add(styledScrollPane(ticketArea), BorderLayout.CENTER);
        wrapper.add(bottomBar, BorderLayout.SOUTH);

        dialog.add(wrapper, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showProfileDialog() {
        if (currentUser == null) {
            return;
        }
        JDialog dialog = new JDialog(this, "CineVerse | Profile Settings", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.getContentPane().setBackground(BACK);
        dialog.setLayout(new BorderLayout());

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACK);
        wrapper.setBorder(new EmptyBorder(16, 18, 16, 18));

        RoundedPanel card = new RoundedPanel(24, CARD, new Color(130, 96, 34), 1);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(22, 26, 22, 26));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("ACCOUNT PROFILE");
        title.setForeground(GOLD);
        title.setFont(new Font(DISPLAY_FONT, Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        card.add(fieldLabel("USER ID & ROLE:"), gbc);
        JLabel infoVal = new JLabel("#" + currentUser.getUserId() + "  |  " + currentUser.getRole().toUpperCase());
        infoVal.setForeground(WHITE);
        infoVal.setFont(new Font(UI_FONT, Font.BOLD, 14));
        gbc.gridx = 1;
        card.add(infoVal, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(fieldLabel("USERNAME:"), gbc);
        RoundedTextField txtUser = new RoundedTextField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        txtUser.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        txtUser.setPreferredSize(new Dimension(240, 40));
        txtUser.setText(currentUser.getUsername());
        gbc.gridx = 1;
        card.add(txtUser, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        card.add(fieldLabel("EMAIL:"), gbc);
        RoundedTextField txtMail = new RoundedTextField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        txtMail.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        txtMail.setPreferredSize(new Dimension(240, 40));
        txtMail.setText(currentUser.getEmail());
        gbc.gridx = 1;
        card.add(txtMail, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        card.add(fieldLabel("NEW PASSWORD:"), gbc);
        RoundedPasswordField txtPass = new RoundedPasswordField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        txtPass.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        txtPass.setPreferredSize(new Dimension(240, 40));
        gbc.gridx = 1;
        card.add(txtPass, gbc);

        JLabel msg = new JLabel(" ", SwingConstants.CENTER);
        msg.setFont(new Font(UI_FONT, Font.BOLD, 12));
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        card.add(msg, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setOpaque(false);
        JButton btnSave = primaryButton("Save Changes");
        JButton btnClose = secondaryButton("Close");
        btnRow.add(btnSave);
        btnRow.add(btnClose);

        gbc.gridy = 6;
        card.add(btnRow, gbc);

        btnSave.addActionListener(e -> {
            String newUser = txtUser.getText().trim();
            String newEmail = txtMail.getText().trim();
            String newPass = new String(txtPass.getPassword());

            for (User u : system.getUsers()) {
                if (u != null && u != currentUser && u.getUsername().equalsIgnoreCase(newUser)) {
                    msg.setForeground(new Color(255, 107, 107));
                    msg.setText("Username is already taken.");
                    return;
                }
            }
            String finalPass = newPass.isEmpty() ? currentUser.getPassword() : newPass;
            try {
                currentUser.updateProfile(newUser, finalPass, newEmail);
                system.saveData();
                txtPass.setText("");
                if (sidebarUserLabel != null) {
                    sidebarUserLabel.setText("<html><b>" + currentUser.getUsername() + "</b><br><font color='#F5CD58'>" + currentUser.getRole() + "</font></html>");
                }
                msg.setForeground(new Color(52, 211, 153));
                msg.setText("Profile updated successfully!");
            } catch (IllegalArgumentException ex) {
                msg.setForeground(new Color(255, 107, 107));
                msg.setText(ex.getMessage());
            }
        });

        btnClose.addActionListener(e -> dialog.dispose());

        wrapper.add(card, BorderLayout.CENTER);
        dialog.add(wrapper, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JScrollPane styledScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(new RoundedBorder(16, new Color(105, 82, 31), 1, new Insets(2, 2, 2, 2)));
        sp.getViewport().setBackground(CARD);
        sp.setOpaque(false);
        return sp;
    }

    private JPanel pagePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 0, 0, 0));
        return p;
    }

    private JPanel panel() {
        RoundedPanel p = new RoundedPanel(24, CARD, new Color(105, 82, 31), 1);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        return p;
    }

    private JPanel sectionPanel(String title, Component content) {
        JPanel p = panel();
        p.setLayout(new BorderLayout(0, 12));
        JLabel l = fieldLabel(title);
        p.add(l, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private JPanel dynamicStatCard(String title, JLabel valueLabel, JLabel noteLabel) {
        JPanel p = panel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = fieldLabel(title);
        noteLabel.setForeground(MUTED);
        noteLabel.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        p.add(t);
        p.add(Box.createVerticalStrut(14));
        p.add(valueLabel);
        p.add(Box.createVerticalStrut(6));
        p.add(noteLabel);
        return p;
    }

    private JLabel fieldLabel(String s) {
        JLabel l = new JLabel(s);
        l.setForeground(GOLD_HOVER);
        l.setFont(new Font(UI_FONT, Font.BOLD, 13));
        return l;
    }

    private JTextField field() {
        RoundedTextField f = new RoundedTextField(16, FIELD, WHITE, GOLD, new Color(150, 115, 35));
        f.setFont(new Font(UI_FONT, Font.PLAIN, 15));
        f.setPreferredSize(new Dimension(140, 42));
        f.setSelectionColor(new Color(110, 82, 24));
        f.setSelectedTextColor(Color.WHITE);
        return f;
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        combo.setBackground(FIELD);
        combo.setForeground(WHITE);
        combo.setBorder(new RoundedBorder(16, new Color(150, 115, 35), 1, new Insets(4, 8, 4, 8)));
        combo.setPreferredSize(new Dimension(180, 42));
    }

    private JButton primaryButton(String text) {
        RoundedButton b = new RoundedButton(text, 18, GOLD, Color.BLACK, GOLD_HOVER, 1);
        b.setFont(new Font(UI_FONT, Font.BOLD, 14));
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(GOLD_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(GOLD);
            }
        });
        return b;
    }

    private JButton secondaryButton(String text) {
        RoundedButton b = new RoundedButton(text, 18, new Color(28, 28, 28), GOLD_HOVER, GOLD, 2);
        b.setFont(new Font(UI_FONT, Font.BOLD, 14));
        b.setBorder(new EmptyBorder(9, 17, 9, 17));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(65, 52, 20));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(new Color(28, 28, 28));
            }
        });
        return b;
    }

    private JButton dangerButton(String text) {
        RoundedButton b = new RoundedButton(text, 18, new Color(145, 35, 35), WHITE, new Color(210, 75, 75), 1);
        b.setFont(new Font(UI_FONT, Font.BOLD, 14));
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(new Color(185, 45, 45));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(new Color(145, 35, 35));
            }
        });
        return b;
    }

    private JButton navButton(String text) {
        RoundedButton b = new RoundedButton(text, 18, BROWN_NAV, GOLD, new Color(145, 96, 52), 1);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setFont(new Font(UI_FONT, Font.BOLD, 15));
        b.setBorder(new EmptyBorder(11, 14, 11, 10));
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b != activeNavButton) {
                    b.setBackground(BROWN_NAV_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (b != activeNavButton) {
                    b.setBackground(BROWN_NAV);
                }
            }
        });
        return b;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(36);
        t.setBackground(CARD);
        t.setForeground(WHITE);
        t.setGridColor(new Color(90, 90, 90));
        t.setSelectionBackground(new Color(112, 83, 22));
        t.setSelectionForeground(WHITE);
        t.setFont(new Font(UI_FONT, Font.PLAIN, 14));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = t.getTableHeader();
        header.setBackground(BROWN_NAV);
        header.setForeground(GOLD_HOVER);
        header.setFont(new Font(UI_FONT, Font.BOLD, 14));
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(BROWN_NAV);
                lbl.setForeground(GOLD_HOVER);
                lbl.setFont(new Font(UI_FONT, Font.BOLD, 14));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, GOLD),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        });
        t.setFillsViewportHeight(true);
        return t;
    }

    private JPanel legendItem(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        RoundedPanel swatch = new RoundedPanel(8, color, null, 0);
        swatch.setPreferredSize(new Dimension(16, 16));
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setFont(new Font(UI_FONT, Font.PLAIN, 13));
        p.add(swatch);
        p.add(l);
        return p;
    }

    private void updateSelectedTotal(JLabel label, List<SeatToggleButton> buttons, Show show) {
        int count = 0;
        for (JToggleButton b : buttons) {
            if (b.isSelected()) {
                count++;
            }
        }
        double totalPrice = (show == null) ? 0.0 : count * show.getTicketPrice();
        label.setText(String.format("%d seats selected  |  Total: %.2f EGP", count, totalPrice));
    }

    private Movie selectedMovie(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return findMovieById(Integer.parseInt(model.getValueAt(row, 0).toString()));
    }

    private Movie findMovieById(int id) {
        for (Movie m : system.getMovies()) {
            if (m.getMovieId() == id) {
                return m;
            }
        }
        return null;
    }

    private Show findShowById(int id) {
        for (Show s : system.getShows()) {
            if (s.getShowId() == id) {
                return s;
            }
        }
        return null;
    }

    private Booking findBookingById(int id) {
        for (Booking b : system.getBookings()) {
            if (b.getBookingId() == id) {
                return b;
            }
        }
        return null;
    }

    private void refreshMovies(DefaultTableModel model, List<Movie> list) {
        model.setRowCount(0);
        for (Movie m : list) {
            model.addRow(new Object[]{
                m.getMovieId(),
                m.getTitle(),
                m.getGenre(),
                m.getDurationMinutes() + " min",
                m.getRating(),
                m.getDescription()
            });
        }
    }

    private void refreshShows(DefaultTableModel model) {
        model.setRowCount(0);
        for (Show s : system.getShows()) {
            model.addRow(new Object[]{
                s.getShowId(),
                s.getMovie().getTitle(),
                s.getHall().getHallName(),
                s.getFormattedShowTime(),
                String.format("%.2f", s.getTicketPrice()),
                s.getAvailableSeats().size() + " / " + s.getSeats().size()
            });
        }
    }

    private void clear(JTextField... fields) {
        for (JTextField f : fields) {
            f.setText("");
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "CineVerse", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CinemaGUI().setVisible(true));
    }
}