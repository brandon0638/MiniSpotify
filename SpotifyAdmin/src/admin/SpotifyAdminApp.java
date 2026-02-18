package admin;

import admin.ui.AdminColors;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SpotifyAdminApp.java
 * Interface admin pour gérer les musiques du serveur Mini Spotify.
 *
 * Fonctionnalités :
 *  - Voir la liste de toutes les musiques
 *  - Uploader un fichier MP3 depuis son PC (drag & drop ou bouton)
 *  - Supprimer une musique
 *  - Console de logs en temps réel
 *  - Indicateur de connexion
 */
public class SpotifyAdminApp extends JFrame {

    private AdminConnection connection;
    private ExecutorService executor;

    // Composants UI
    private JList<String>    musicList;
    private DefaultListModel<String> listModel;
    private JTextArea        logArea;
    private JProgressBar     progressBar;
    private JLabel           statusLabel;
    private JLabel           countLabel;
    private JButton          btnUpload;
    private JButton          btnRemove;
    private JButton          btnRefresh;

    public SpotifyAdminApp(AdminConnection connection) {
        this.connection = connection;
        this.executor   = Executors.newCachedThreadPool();
        buildFrame();
        refreshMusicList();
    }

    private void buildFrame() {
        setTitle("Mini Spotify — Interface Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);

        try {
            Image icon = createAdminIcon();
            setIconImage(icon);
        } catch (Exception ignored) {}

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AdminColors.BG_MAIN);

        // TopBar
        root.add(buildTopBar(), BorderLayout.NORTH);

        // Contenu principal
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                              buildLeftPanel(),
                                              buildRightPanel());
        splitPane.setDividerLocation(420);
        splitPane.setDividerSize(4);
        splitPane.setBackground(AdminColors.BG_MAIN);
        splitPane.setBorder(null);
        root.add(splitPane, BorderLayout.CENTER);

        // Barre de status en bas
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        setContentPane(root);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                connection.disconnect();
                executor.shutdownNow();
            }
        });
    }

    /** Barre du haut */
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(AdminColors.BG_TOPBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, AdminColors.BORDER),
            BorderFactory.createEmptyBorder(0, 24, 0, 24)
        ));
        bar.setPreferredSize(new Dimension(0, 64));

        // Titre
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);

        JLabel icon = new JLabel("🎵");
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        left.add(icon);
        left.add(Box.createHorizontalStrut(8));

        JLabel title = new JLabel("Mini Spotify — Admin");
        title.setFont(AdminColors.FONT_TITLE);
        title.setForeground(AdminColors.TEXT_PRIMARY);
        left.add(title);

        JLabel badge = new JLabel(" ADMIN ");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(Color.BLACK);
        badge.setBackground(AdminColors.GREEN);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        left.add(Box.createHorizontalStrut(12));
        left.add(badge);

        bar.add(left, BorderLayout.WEST);

        // Indicateur de connexion
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JLabel connDot = new JLabel("●");
        connDot.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        connDot.setForeground(AdminColors.GREEN);

        JLabel connLabel = new JLabel("Connecté");
        connLabel.setFont(AdminColors.FONT_BODY);
        connLabel.setForeground(AdminColors.TEXT_SECONDARY);

        right.add(connDot);
        right.add(connLabel);
        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    /** Panneau gauche : liste + boutons */
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AdminColors.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 8));

        // En-tête liste
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        JLabel listTitle = new JLabel("Bibliothèque musicale");
        listTitle.setFont(AdminColors.FONT_HEAD);
        listTitle.setForeground(AdminColors.TEXT_PRIMARY);
        header.add(listTitle, BorderLayout.WEST);

        countLabel = new JLabel("0 musique(s)");
        countLabel.setFont(AdminColors.FONT_SMALL);
        countLabel.setForeground(AdminColors.TEXT_MUTED);
        header.add(countLabel, BorderLayout.EAST);

        p.add(header, BorderLayout.NORTH);

        // Liste des musiques
        listModel = new DefaultListModel<>();
        musicList = new JList<>(listModel);
        musicList.setBackground(AdminColors.BG_CARD);
        musicList.setForeground(AdminColors.TEXT_PRIMARY);
        musicList.setFont(AdminColors.FONT_BODY);
        musicList.setSelectionBackground(new Color(50, 50, 80));
        musicList.setSelectionForeground(AdminColors.TEXT_PRIMARY);
        musicList.setCellRenderer(new MusicListCellRenderer());
        musicList.setFixedCellHeight(48);

        JScrollPane scrollList = new JScrollPane(musicList);
        scrollList.setBorder(BorderFactory.createLineBorder(AdminColors.BORDER));
        scrollList.getViewport().setBackground(AdminColors.BG_CARD);
        p.add(scrollList, BorderLayout.CENTER);

        // Boutons d'action
        JPanel actions = new JPanel(new GridLayout(3, 1, 0, 8));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        btnUpload = createActionButton("📁  Uploader un MP3", AdminColors.GREEN, Color.BLACK);
        btnUpload.addActionListener(e -> uploadMusic());
        actions.add(btnUpload);

        btnRemove = createActionButton("🗑️  Supprimer la sélection", AdminColors.RED, AdminColors.TEXT_PRIMARY);
        btnRemove.addActionListener(e -> removeSelectedMusic());
        actions.add(btnRemove);

        btnRefresh = createActionButton("↻  Actualiser la liste", AdminColors.BG_HOVER, AdminColors.TEXT_PRIMARY);
        btnRefresh.addActionListener(e -> refreshMusicList());
        actions.add(btnRefresh);

        p.add(actions, BorderLayout.SOUTH);

        return p;
    }

    /** Panneau droit : drag&drop + logs */
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AdminColors.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));

        // Zone drag & drop
        JPanel dropZone = buildDropZone();
        dropZone.setPreferredSize(new Dimension(0, 150));
        p.add(dropZone, BorderLayout.NORTH);

        // Console de logs
        JPanel logsPanel = new JPanel(new BorderLayout());
        logsPanel.setOpaque(false);
        logsPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel logsTitle = new JLabel("Console");
        logsTitle.setFont(AdminColors.FONT_HEAD);
        logsTitle.setForeground(AdminColors.TEXT_PRIMARY);
        logsTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        logsPanel.add(logsTitle, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setBackground(new Color(10, 10, 10));
        logArea.setForeground(new Color(0, 255, 100));  // Vert terminal
        logArea.setFont(AdminColors.FONT_MONO);
        logArea.setEditable(false);
        logArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        logArea.setText("=== Mini Spotify Admin Console ===\n");

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(AdminColors.BORDER));
        logsPanel.add(logScroll, BorderLayout.CENTER);

        // Bouton effacer logs
        JButton clearBtn = new JButton("Effacer");
        clearBtn.setFont(AdminColors.FONT_SMALL);
        clearBtn.setForeground(AdminColors.TEXT_MUTED);
        clearBtn.setBackground(AdminColors.BG_CARD);
        clearBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        clearBtn.addActionListener(e -> logArea.setText(""));
        JPanel clearPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        clearPanel.setOpaque(false);
        clearPanel.add(clearBtn);
        logsPanel.add(clearPanel, BorderLayout.SOUTH);

        p.add(logsPanel, BorderLayout.CENTER);

        return p;
    }

    /** Zone de drag & drop pour les fichiers MP3 */
    private JPanel buildDropZone() {
        JPanel zone = new JPanel(new BorderLayout()) {
            private boolean dragOver = false;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = dragOver ? new Color(30, 215, 96, 30) : AdminColors.BG_CARD;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // Bordure pointillée
                float[] dash = {8f, 4f};
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, dash, 0));
                g2.setColor(dragOver ? AdminColors.GREEN : AdminColors.BORDER);
                g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }

            { // initialisation du drop
                setTransferHandler(new javax.swing.TransferHandler() {
                    @Override
                    public boolean canImport(TransferSupport support) {
                        if (support.isDataFlavorSupported(java.awt.datatransfer.DataFlavor.javaFileListFlavor)) {
                            dragOver = true; repaint(); return true;
                        }
                        return false;
                    }
                    @Override
                    public boolean importData(TransferSupport support) {
                        dragOver = false; repaint();
                        try {
                            @SuppressWarnings("unchecked")
                            java.util.List<File> files = (java.util.List<File>)
                                support.getTransferable().getTransferData(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
                            for (File f : files) {
                                if (f.getName().toLowerCase().endsWith(".mp3")) {
                                    uploadFile(f);
                                }
                            }
                            return true;
                        } catch (Exception e) { return false; }
                    }
                });

                addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) { uploadMusic(); }
                });
            }
        };
        zone.setOpaque(false);
        zone.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel icon = new JLabel("📁");
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 36));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(icon);
        inner.add(Box.createVerticalStrut(8));

        JLabel title = new JLabel("Glissez un fichier MP3 ici");
        title.setFont(AdminColors.FONT_HEAD);
        title.setForeground(AdminColors.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(title);

        JLabel sub = new JLabel("ou cliquez pour choisir un fichier");
        sub.setFont(AdminColors.FONT_SMALL);
        sub.setForeground(AdminColors.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        inner.add(sub);

        zone.add(inner, BorderLayout.CENTER);
        return zone;
    }

    /** Barre de statut en bas */
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(AdminColors.BG_TOPBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, AdminColors.BORDER),
            BorderFactory.createEmptyBorder(4, 16, 4, 16)
        ));
        bar.setPreferredSize(new Dimension(0, 36));

        statusLabel = new JLabel("Prêt");
        statusLabel.setFont(AdminColors.FONT_SMALL);
        statusLabel.setForeground(AdminColors.TEXT_SECONDARY);
        bar.add(statusLabel, BorderLayout.WEST);

        progressBar = new JProgressBar(0, 100);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(200, 16));
        progressBar.setBackground(AdminColors.BG_CARD);
        progressBar.setForeground(AdminColors.GREEN);
        progressBar.setBorderPainted(false);
        bar.add(progressBar, BorderLayout.EAST);

        return bar;
    }

    /** Rafraîchit la liste des musiques */
    private void refreshMusicList() {
        setStatus("Chargement de la liste...");
        executor.submit(() -> {
            try {
                List<String> musics = connection.getMusicList();
                SwingUtilities.invokeLater(() -> {
                    listModel.clear();
                    for (String m : musics) listModel.addElement(m);
                    countLabel.setText(musics.size() + " musique(s)");
                    setStatus("Liste actualisée — " + musics.size() + " musique(s)");
                    log("✅ Liste actualisée : " + musics.size() + " musique(s)");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setStatus("Erreur : " + e.getMessage());
                    log("❌ Erreur chargement : " + e.getMessage());
                });
            }
        });
    }

    /** Ouvre un sélecteur de fichier pour uploader un MP3 */
    private void uploadMusic() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Fichiers MP3", "mp3"));
        chooser.setDialogTitle("Choisir un fichier MP3 à uploader");
        chooser.setMultiSelectionEnabled(true);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            for (File file : chooser.getSelectedFiles()) {
                uploadFile(file);
            }
        }
    }

    /** Upload un fichier vers le serveur */
    private void uploadFile(File file) {
        if (!file.getName().toLowerCase().endsWith(".mp3")) {
            log("⚠️ Ignoré (pas un MP3) : " + file.getName());
            return;
        }

        log("📤 Upload en cours : " + file.getName() + " (" + formatSize(file.length()) + ")");
        setStatus("Upload : " + file.getName());
        progressBar.setVisible(true);
        progressBar.setValue(0);
        btnUpload.setEnabled(false);

        executor.submit(() -> {
            try {
                String result = connection.uploadMusic(file, file.getName(), progress ->
                    SwingUtilities.invokeLater(() -> progressBar.setValue(progress))
                );
                SwingUtilities.invokeLater(() -> {
                    progressBar.setVisible(false);
                    btnUpload.setEnabled(true);
                    if (result != null && result.startsWith("OK")) {
                        log("✅ " + result);
                        setStatus("Upload terminé : " + file.getName());
                        refreshMusicList();
                    } else {
                        log("❌ Erreur upload : " + result);
                        setStatus("Erreur upload");
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    progressBar.setVisible(false);
                    btnUpload.setEnabled(true);
                    log("❌ Exception upload : " + e.getMessage());
                    setStatus("Erreur : " + e.getMessage());
                });
            }
        });
    }

    /** Supprime la musique sélectionnée */
    private void removeSelectedMusic() {
        String selected = musicList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une musique à supprimer.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Supprimer « " + selected + " » ?\nCette action est irréversible.",
            "Confirmer la suppression",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        log("🗑️ Suppression : " + selected);
        setStatus("Suppression : " + selected);
        btnRemove.setEnabled(false);

        executor.submit(() -> {
            try {
                String result = connection.removeMusic(selected);
                SwingUtilities.invokeLater(() -> {
                    btnRemove.setEnabled(true);
                    if (result != null && result.startsWith("OK")) {
                        log("✅ " + result);
                        setStatus("Musique supprimée");
                        refreshMusicList();
                    } else {
                        log("❌ " + result);
                        setStatus("Erreur suppression");
                    }
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    btnRemove.setEnabled(true);
                    log("❌ Exception : " + e.getMessage());
                    setStatus("Erreur : " + e.getMessage());
                });
            }
        });
    }

    /** Ajoute un message dans la console */
    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    /** Met à jour le label de statut */
    private void setStatus(String msg) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(msg));
    }

    /** Formate la taille d'un fichier */
    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024*1024) return String.format("%.1f KB", bytes/1024.0);
        return String.format("%.1f MB", bytes/(1024.0*1024));
    }

    /** Crée un bouton d'action stylisé */
    private JButton createActionButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? bg : AdminColors.BG_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(AdminColors.FONT_BODY);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return btn;
    }

    /** Cell renderer pour la liste de musiques */
    private static class MusicListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                       boolean isSelected, boolean cellHasFocus) {
            JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            String name = value.toString().replace(".mp3", "").replace("_", " ");
            lbl.setText("  🎵  " + name);
            lbl.setFont(AdminColors.FONT_BODY);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            if (!isSelected) {
                lbl.setBackground(index % 2 == 0 ? AdminColors.BG_CARD : new Color(32, 32, 32));
                lbl.setForeground(AdminColors.TEXT_PRIMARY);
            }
            return lbl;
        }
    }

    /** Crée une icône pour la fenêtre admin */
    private Image createAdminIcon() {
        int size = 32;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(AdminColors.GREEN);
        g2.fillOval(0, 0, size, size);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.drawString("A", 10, 22);
        g2.dispose();
        return img;
    }

    /** Point d'entrée admin */
    public static void main(String[] args) {
        try {
            Class<?> flatDark = Class.forName("com.formdev.flatlaf.FlatDarkLaf");
            UIManager.setLookAndFeel((javax.swing.LookAndFeel) flatDark.getDeclaredConstructor().newInstance());
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        SwingUtilities.invokeLater(() -> {
            // Dialogue de connexion
            JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
            panel.setBackground(AdminColors.BG_CARD);
            panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

            panel.add(new JLabel("IP du serveur :"));
            JTextField ipField   = new JTextField("localhost");
            panel.add(ipField);

            panel.add(new JLabel("Port admin :"));
            JTextField portField = new JTextField("5001");
            panel.add(portField);

            UIManager.put("OptionPane.background",    AdminColors.BG_CARD);
            UIManager.put("Panel.background",          AdminColors.BG_CARD);
            UIManager.put("OptionPane.messageForeground", AdminColors.TEXT_PRIMARY);

            int res = JOptionPane.showConfirmDialog(null, panel,
                "Connexion Admin — Mini Spotify",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (res != JOptionPane.OK_OPTION) { System.exit(0); return; }

            String ip   = ipField.getText().trim();
            int    port;
            try { port = Integer.parseInt(portField.getText().trim()); }
            catch (NumberFormatException e) { JOptionPane.showMessageDialog(null, "Port invalide"); System.exit(1); return; }

            AdminConnection conn = new AdminConnection(ip, port);
            if (!conn.connect()) {
                JOptionPane.showMessageDialog(null, "Impossible de se connecter à " + ip + ":" + port, "Erreur", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }

            SpotifyAdminApp app = new SpotifyAdminApp(conn);
            app.setVisible(true);
        });
    }
}
