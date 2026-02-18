package client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ConnectDialog.java
 * Dialogue de connexion au serveur affiché au démarrage.
 * Style Spotify sombre avec champs IP et port.
 */
public class ConnectDialog extends JDialog {

    private JTextField ipField;
    private JTextField portField;
    private boolean confirmed = false;
    private String  serverIP;
    private int     serverPort;

    public ConnectDialog(JFrame parent) {
        super(parent, "Connexion au serveur", true);
        buildUI();
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void buildUI() {
        JPanel main = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(SpotifyColors.BG_CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        main.setLayout(new BorderLayout());
        main.setBorder(BorderFactory.createEmptyBorder(40, 50, 30, 50));
        main.setPreferredSize(new Dimension(400, 380));

        // === En-tête ===
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel logo = new JLabel("🎵");
        logo.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(logo);
        header.add(Box.createVerticalStrut(8));

        JLabel title = new JLabel("Mini Spotify");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(SpotifyColors.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(title);

        JLabel subtitle = new JLabel("Connectez-vous à votre serveur");
        subtitle.setFont(SpotifyColors.FONT_BODY);
        subtitle.setForeground(SpotifyColors.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(subtitle);

        main.add(header, BorderLayout.NORTH);

        // === Formulaire ===
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(24, 0, 24, 0));

        form.add(createLabel("Adresse IP du serveur"));
        form.add(Box.createVerticalStrut(6));
        ipField = createTextField("localhost");
        form.add(ipField);

        form.add(Box.createVerticalStrut(16));

        form.add(createLabel("Port"));
        form.add(Box.createVerticalStrut(6));
        portField = createTextField("5000");
        form.add(portField);

        main.add(form, BorderLayout.CENTER);

        // === Bouton connexion ===
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        RoundedButton connectBtn = new RoundedButton("Se connecter", RoundedButton.Style.PRIMARY);
        connectBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        connectBtn.setPreferredSize(new Dimension(300, 44));
        connectBtn.setMaximumSize(new Dimension(300, 44));
        connectBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        connectBtn.addActionListener(e -> tryConnect());

        bottom.add(connectBtn);
        bottom.add(Box.createVerticalStrut(12));

        // Touche Entrée = connexion
        getRootPane().setDefaultButton(new JButton());
        main.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "connect");
        main.getActionMap().put("connect", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { tryConnect(); }
        });

        main.add(bottom, BorderLayout.SOUTH);
        getContentPane().setBackground(SpotifyColors.BG_CARD);
        setContentPane(main);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(SpotifyColors.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField createTextField(String placeholder) {
        JTextField field = new JTextField(placeholder) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(40, 40, 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        field.setFont(SpotifyColors.FONT_BODY);
        field.setForeground(SpotifyColors.TEXT_PRIMARY);
        field.setCaretColor(SpotifyColors.GREEN);
        field.setBackground(new Color(40, 40, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SpotifyColors.BORDER, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Sélectionner tout au focus
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.selectAll(); }
        });
        return field;
    }

    private void tryConnect() {
        String ip = ipField.getText().trim();
        String portStr = portField.getText().trim();
        if (ip.isEmpty()) { showError("Veuillez entrer une adresse IP"); return; }
        try {
            int port = Integer.parseInt(portStr);
            serverIP   = ip;
            serverPort = port;
            confirmed  = true;
            dispose();
        } catch (NumberFormatException e) {
            showError("Port invalide (nombre entier requis)");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isConfirmed() { return confirmed; }
    public String  getServerIP() { return serverIP;  }
    public int   getServerPort() { return serverPort; }
}
