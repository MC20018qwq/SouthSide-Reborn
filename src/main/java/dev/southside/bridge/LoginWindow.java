package dev.southside.bridge;

import dev.southside.auth.LoginService;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** AWT/Swing from the JDK only; local styling never changes the game's global look and feel. */
public final class LoginWindow {
    private static final Color BACKGROUND = new Color(0x202226);
    private static final Color INPUT = new Color(0x181A1E);
    private static final Color LINE = new Color(0x3B3E45);
    private static final Color TEXT = new Color(0xE1E3E7);
    private static final Color MUTED = new Color(0x969CA6);
    private static final Color ERROR = new Color(0xE5A3A0);
    private static final Font FONT = chineseFont();
    private final LoginService service;
    private final Runnable accepted, cancelled;
    private final JFrame frame = new JFrame("Southside · 登录");
    private final CardLayout pages = new CardLayout();
    private final JPanel forms = panel(pages);
    private final JButton loginTab = button("登录", false);
    private final JButton registerTab = button("注册", false);
    private final JTextField loginName = input();
    private final JPasswordField loginPassword = password();
    private final JCheckBox remember = rememberBox();
    private final JTextField registerName = input();
    private final JPasswordField registerPassword = password();
    private final JTextField registerCode = input();
    private final JTextArea message = messageArea();
    private JDialog cardDialog;
    private JTextField cardCode;
    private JTextArea cardMessage;
    private JButton redeemButton;
    private boolean busy, disposed, needsCard;
    private String page = "login";
    private String notice = "";
    private boolean error;

    public LoginWindow(LoginService service, Runnable accepted, Runnable cancelled) {
        this.service = service;
        this.accepted = accepted;
        this.cancelled = cancelled;
        frame.setUndecorated(true);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.setFont(FONT);
        frame.setBackground(BACKGROUND);
        frame.setResizable(false);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { cancel(); }
        });

        JPanel content = panel(new GridBagLayout());
        JPanel tabs = panel(new GridLayout(1, 2, 8, 0));
        tabs.add(loginTab);
        tabs.add(registerTab);
        loginTab.addActionListener(event -> select("login"));
        registerTab.addActionListener(event -> select("register"));
        content.add(tabs, constraints(0, 0, new Insets(8, 28, 24, 28)));
        forms.add(loginForm(), "login");
        forms.add(registerForm(), "register");
        content.add(forms, constraints(0, 1, new Insets(0, 28, 0, 28)));
        content.add(message, constraints(0, 2, new Insets(18, 28, 18, 28)));
        frame.setContentPane(windowBody(frame, "Southside", content));
        frame.pack();
        frame.setSize(420, frame.getHeight());
        frame.setLocationRelativeTo(null);
        needsCard = service.getSession().isPresent() && !service.subscribed();
        if (!needsCard) notice = service.message();
        updateControls();
    }

    private static Font chineseFont() {
        // Resolve a real CJK font for every component; AWT's inherited Dialog font can show boxes.
        for (String family : new String[]{"Microsoft YaHei UI", "Microsoft YaHei", "SimSun", "DengXian"}) {
            Font font = new Font(family, Font.PLAIN, 14);
            if (!font.getFamily(Locale.ROOT).equalsIgnoreCase("Dialog") && font.canDisplayUpTo("登录注册账号密码卡密退出游戏") == -1) return font;
        }
        String windows = System.getenv("SystemRoot");
        if (windows != null) {
            for (String name : new String[]{"msyh.ttc", "simsun.ttc"}) {
                try {
                    for (Font font : Font.createFonts(new File(windows, "Fonts/" + name))) {
                        if (font.canDisplayUpTo("登录注册账号密码卡密退出游戏") == -1) return font.deriveFont(14f);
                    }
                } catch (Exception ignored) { }
            }
        }
        for (Font font : GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts()) {
            if (font.canDisplayUpTo("登录注册账号密码卡密退出游戏") == -1) return font.deriveFont(14f);
        }
        return new Font(Font.DIALOG, Font.PLAIN, 14);
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BACKGROUND);
        panel.setFont(FONT);
        return panel;
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT.deriveFont(13f));
        label.setForeground(TEXT);
        return label;
    }

    private static JTextField input() {
        JTextField field = new JTextField();
        field.setUI(new BasicTextFieldUI());
        styleInput(field);
        return field;
    }

    private static JPasswordField password() {
        JPasswordField field = new JPasswordField();
        field.setUI(new BasicPasswordFieldUI());
        field.setEchoChar('•');
        styleInput(field);
        return field;
    }

    private static Border inputBorder(Color color) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color),
            BorderFactory.createEmptyBorder(8, 11, 8, 11));
    }

    private static void styleInput(JTextField field) {
        field.setFont(FONT);
        field.setBackground(INPUT);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setDisabledTextColor(MUTED);
        field.setSelectionColor(new Color(0x445167));
        field.setSelectedTextColor(TEXT);
        field.setBorder(inputBorder(LINE));
        field.setPreferredSize(new Dimension(320, 40));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent event) { field.setBorder(inputBorder(new Color(0x8897AF))); }
            @Override public void focusLost(FocusEvent event) { field.setBorder(inputBorder(LINE)); }
        });
    }

    private static String readPassword(JPasswordField field) {
        char[] value = field.getPassword();
        try { return new String(value); }
        finally { Arrays.fill(value, '\0'); }
    }

    private static JButton button(String title, boolean primary) {
        JButton button = new JButton(title) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                Color fill = primary ? new Color(0xCFD5DF) : active ? new Color(0x343841) : new Color(0x292C32);
                if (!isEnabled()) fill = primary ? new Color(0x717780) : new Color(0x272A2F);
                else if (getModel().isPressed()) fill = fill.darker();
                else if (getModel().isRollover()) fill = primary ? new Color(0xE0E5EC) : new Color(0x393E47);
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);
                if (isFocusOwner()) {
                    g.setColor(new Color(0x8897AF));
                    g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 6, 6);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setUI(new BasicButtonUI());
        button.setFont(FONT);
        button.setForeground(primary ? new Color(0x20242A) : TEXT);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        button.setPreferredSize(new Dimension(100, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JCheckBox rememberBox() {
        JCheckBox checkbox = new JCheckBox("记住登录");
        checkbox.setUI(new BasicCheckBoxUI());
        checkbox.setFont(FONT.deriveFont(13f));
        checkbox.setForeground(MUTED);
        checkbox.setOpaque(false);
        checkbox.setFocusPainted(false);
        checkbox.setIconTextGap(8);
        checkbox.setIcon(new Icon() {
            public int getIconWidth() { return 16; }
            public int getIconHeight() { return 16; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(INPUT); g.fillRect(x, y, 15, 15);
                g.setColor(checkbox.hasFocus() ? TEXT : MUTED); g.drawRect(x, y, 14, 14);
                if (checkbox.isSelected()) {
                    g.setColor(TEXT); g.drawLine(x + 3, y + 7, x + 6, y + 10); g.drawLine(x + 6, y + 10, x + 11, y + 4);
                }
            }
        });
        return checkbox;
    }

    private static JTextArea messageArea() {
        JTextArea area = new JTextArea(2, 0);
        area.setUI(new BasicTextAreaUI());
        area.setFont(FONT.deriveFont(12f));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setBackground(BACKGROUND);
        area.setForeground(MUTED);
        area.setPreferredSize(new Dimension(320, 38));
        return area;
    }

    private JPanel windowBody(Window window, String title, JPanel content) {
        JPanel body = panel(new BorderLayout());
        body.setBorder(BorderFactory.createLineBorder(LINE));
        JPanel header = panel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 12));
        JLabel heading = label(title);
        heading.setFont(FONT.deriveFont(Font.BOLD, 15f));
        header.add(heading, BorderLayout.WEST);
        JButton close = button("×", false);
        close.setFont(FONT.deriveFont(18f));
        close.setBorder(BorderFactory.createEmptyBorder());
        close.setPreferredSize(new Dimension(28, 28));
        close.getAccessibleContext().setAccessibleName("退出游戏");
        close.addActionListener(event -> cancel());
        header.add(close, BorderLayout.EAST);
        MouseAdapter drag = new MouseAdapter() {
            private Point start;
            @Override public void mousePressed(MouseEvent event) {
                start = new Point(event.getXOnScreen() - window.getX(), event.getYOnScreen() - window.getY());
            }
            @Override public void mouseDragged(MouseEvent event) {
                if (start != null) window.setLocation(event.getXOnScreen() - start.x, event.getYOnScreen() - start.y);
            }
        };
        header.addMouseListener(drag);
        header.addMouseMotionListener(drag);
        heading.addMouseListener(drag);
        heading.addMouseMotionListener(drag);
        body.add(header, BorderLayout.NORTH);
        body.add(content, BorderLayout.CENTER);
        return body;
    }

    private static GridBagConstraints constraints(int column, int row, Insets insets) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = insets;
        return c;
    }

    private static void field(JPanel form, int row, String text, JTextField input) {
        JLabel caption = label(text);
        caption.setLabelFor(input);
        form.add(caption, constraints(0, row * 2, new Insets(0, 0, 7, 0)));
        form.add(input, constraints(0, row * 2 + 1, new Insets(0, 0, 17, 0)));
    }

    private JPanel loginForm() {
        JPanel form = panel(new GridBagLayout());
        field(form, 0, "账号", loginName);
        field(form, 1, "密码", loginPassword);
        form.add(remember, constraints(0, 4, new Insets(0, 0, 14, 0)));
        JButton button = button("登录", true);
        button.addActionListener(event -> login());
        loginPassword.addActionListener(event -> login());
        form.add(button, constraints(0, 5, new Insets(0, 0, 0, 0)));
        return form;
    }

    private JPanel registerForm() {
        JPanel form = panel(new GridBagLayout());
        field(form, 0, "账号", registerName);
        field(form, 1, "密码", registerPassword);
        field(form, 2, "卡密", registerCode);
        JButton button = button("注册", true);
        button.addActionListener(event -> register());
        registerCode.addActionListener(event -> register());
        form.add(button, constraints(0, 6, new Insets(0, 0, 0, 0)));
        return form;
    }

    private void select(String name) {
        if (busy || needsCard || disposed) return;
        page = name;
        notice = "";
        error = false;
        updateControls();
        (page.equals("login") ? loginName : registerName).requestFocusInWindow();
    }

    private void login() {
        if (busy || needsCard || disposed) return;
        String name = loginName.getText().strip();
        String password = readPassword(loginPassword);
        if (name.isEmpty() || password.isEmpty()) { failure("请输入账号和密码。"); return; }
        if (password.length() > 128) { failure("密码长度需为 1–128 位。"); return; }
        boolean save = remember.isSelected();
        loginPassword.setText("");
        run(() -> service.login(name, password, save), "login", name);
    }

    private void register() {
        if (busy || needsCard || disposed) return;
        String name = registerName.getText().strip();
        String password = readPassword(registerPassword);
        if (!name.matches("[\\p{L}\\p{N}_-]{3,32}")) {
            failure("账号需为 3–32 位文字、数字、下划线或连字符。"); return;
        }
        if (password.isEmpty() || password.length() > 128) {
            failure("密码长度需为 1–128 位。"); return;
        }
        String code = registerCode.getText().strip();
        if (code.isEmpty()) { failure("请输入卡密。"); return; }
        registerPassword.setText("");
        run(() -> service.register(name, password, code), "register", name);
    }

    public void restore() {
        if (busy || disposed) return;
        busy = true;
        notice = "正在恢复已保存的登录…";
        updateControls();
        service.restore().whenComplete((ready, failure) -> EventQueue.invokeLater(() -> {
            if (disposed) return;
            busy = false;
            if (failure == null && Boolean.TRUE.equals(ready) && service.ready()) {
                accepted.run(); return;
            }
            error = failure != null;
            notice = failure == null ? "" : LoginService.explain(failure);
            needsCard = service.getSession().isPresent() && !service.subscribed();
            updateControls();
            if (!needsCard) loginName.requestFocusInWindow();
        }));
    }

    public void show() {
        if (disposed) return;
        frame.setVisible(true);
        frame.setState(Frame.NORMAL);
        frame.toFront();
        updateControls();
    }

    private void run(Supplier<CompletableFuture<?>> operation, String action, String name) {
        LoginService.Session previousSession = service.getSession().orElse(null);
        busy = true;
        error = false;
        notice = switch (action) {
            case "register" -> "正在注册并登录…";
            case "redeem" -> "正在兑换…";
            default -> "正在登录…";
        };
        updateControls();
        CompletableFuture<?> task;
        try { task = operation.get(); }
        catch (Exception failure) {
            busy = false;
            failure(LoginService.explain(failure));
            return;
        }
        task.whenComplete((value, failure) -> EventQueue.invokeLater(() -> {
            if (disposed) return;
            busy = false;
            if (failure == null && service.ready()) {
                accepted.run(); return;
            }
            needsCard = service.getSession().isPresent() && !service.subscribed();
            error = failure != null;
            if (failure != null) {
                notice = LoginService.explain(failure);
                if (action.equals("redeem") && service.subscribed()) {
                    notice = "卡密已兑换，但启动数据获取失败，请重新登录。";
                }
                if (!needsCard) page = action.equals("register") ? "register" : "login";
                if (action.equals("register") && service.getSession()
                        .map(session -> session != previousSession && session.username().equals(name.toLowerCase(Locale.ROOT))).orElse(false)) {
                    notice = "账号已注册。" + LoginService.explain(failure) + "，可直接登录重试。";
                    loginName.setText(name);
                    registerCode.setText("");
                    page = "login";
                }
            } else {
                notice = needsCard ? "" : "登录未完成，请重新登录。";
                page = "login";
            }
            updateControls();
            if (!needsCard && page.equals("login")) loginPassword.requestFocusInWindow();
            else if (cardCode != null) cardCode.requestFocusInWindow();
        }));
    }

    private void failure(String text) {
        notice = text;
        error = true;
        updateControls();
    }

    private void updateControls() {
        if (disposed) return;
        pages.show(forms, page);
        enable(forms, !busy && !needsCard);
        loginTab.setEnabled(!busy && !needsCard);
        registerTab.setEnabled(!busy && !needsCard);
        loginTab.putClientProperty("active", page.equals("login"));
        registerTab.putClientProperty("active", page.equals("register"));
        loginTab.repaint();
        registerTab.repaint();
        message.setText(needsCard ? "" : notice);
        message.setForeground(error ? ERROR : MUTED);
        if (needsCard) {
            if (cardDialog == null) createCardDialog();
            cardCode.setEnabled(!busy);
            redeemButton.setEnabled(!busy);
            cardMessage.setText(notice);
            cardMessage.setForeground(error ? ERROR : MUTED);
            JDialog pending = cardDialog;
            // Modal AWT dialogs pump events; display after the current callback has finished.
            EventQueue.invokeLater(() -> {
                if (!disposed && needsCard && cardDialog == pending && frame.isVisible() && !pending.isVisible()) {
                    pending.setLocationRelativeTo(frame);
                    pending.setVisible(true);
                }
            });
        } else if (cardDialog != null) {
            cardDialog.dispose();
            cardDialog = null;
            cardCode = null;
            cardMessage = null;
            redeemButton = null;
        }
    }

    private static void enable(Container container, boolean enabled) {
        for (Component component : container.getComponents()) {
            component.setEnabled(enabled);
            if (component instanceof Container child) enable(child, enabled);
        }
    }

    private void createCardDialog() {
        cardDialog = new JDialog(frame, "没有可用时间", Dialog.ModalityType.DOCUMENT_MODAL);
        cardDialog.setUndecorated(true);
        cardDialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        cardDialog.setResizable(false);
        cardDialog.setFont(frame.getFont());
        cardDialog.setBackground(BACKGROUND);
        cardDialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { cancel(); }
        });
        JPanel content = panel(new GridBagLayout());
        content.add(label("请输入卡密续费，或退出游戏。"),
            constraints(0, 0, new Insets(6, 24, 18, 24)));
        cardCode = input();
        cardCode.addActionListener(event -> redeem());
        content.add(cardCode, constraints(0, 1, new Insets(0, 24, 12, 24)));
        cardMessage = messageArea();
        content.add(cardMessage, constraints(0, 2, new Insets(0, 24, 14, 24)));
        JPanel buttons = panel(new GridLayout(1, 2, 10, 0));
        redeemButton = button("兑换", true);
        redeemButton.addActionListener(event -> redeem());
        JButton quit = button("退出游戏", false);
        quit.addActionListener(event -> cancel());
        buttons.add(redeemButton);
        buttons.add(quit);
        content.add(buttons, constraints(0, 3, new Insets(0, 24, 24, 24)));
        cardDialog.setContentPane(windowBody(cardDialog, "没有可用时间", content));
        cardDialog.pack();
    }

    private void redeem() {
        if (disposed || busy || !needsCard || cardCode == null) return;
        String code = cardCode.getText().strip();
        if (code.isEmpty()) { failure("请输入卡密。"); return; }
        run(() -> service.redeem(code), "redeem", "");
    }

    private void cancel() {
        if (!disposed) cancelled.run();
    }

    public void dispose() {
        if (disposed) return;
        disposed = true;
        loginPassword.setText("");
        registerPassword.setText("");
        registerCode.setText("");
        if (cardDialog != null) {
            cardCode.setText("");
            cardDialog.dispose();
            cardDialog = null;
        }
        frame.dispose();
    }
}


