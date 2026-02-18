package client;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class AdminGUI extends JFrame {
    private SpotifyClient client;
    private JTextField tfTitle, tfArtist, tfAlbum, tfGenre, tfDuration;
    private JLabel lblFile;
    private File selectedFile;

    public AdminGUI() {
        setTitle("🎵 Spotify Admin 2026 - Ajouter une chanson");
        setSize(700, 550);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(12, 12, 12, 12);
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        addField(panel, c, row++, "Titre", tfTitle = new JTextField(40));
        addField(panel, c, row++, "Artiste", tfArtist = new JTextField(40));
        addField(panel, c, row++, "Album", tfAlbum = new JTextField(40));
        addField(panel, c, row++, "Genre", tfGenre = new JTextField(40));
        addField(panel, c, row++, "Durée (sec)", tfDuration = new JTextField("180", 10));

        c.gridy = row++; c.gridx = 0;
        panel.add(new JLabel("Fichier audio :"), c);
        c.gridx = 1; c.gridwidth = 2;
        lblFile = new JLabel("Aucun fichier sélectionné");
        panel.add(lblFile, c);
        c.gridx = 3; c.gridwidth = 1;
        JButton btnBrowse = new JButton("Parcourir");
        btnBrowse.addActionListener(e -> chooseFile());
        panel.add(btnBrowse, c);

        JButton btnConnect = new JButton("Connecter au serveur");
        btnConnect.addActionListener(e -> connect());
        JButton btnUpload = new JButton("Uploader la chanson");
        btnUpload.addActionListener(e -> upload());

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnConnect);
        btnPanel.add(btnUpload);

        add(panel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void addField(JPanel p, GridBagConstraints c, int r, String label, JTextField f) {
        c.gridy = r; c.gridx = 0;
        p.add(new JLabel(label + " :"), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(f, c);
    }

    private void chooseFile() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = fc.getSelectedFile();
            lblFile.setText(selectedFile.getName());
        }
    }

    private void connect() {
        String ip = JOptionPane.showInputDialog(this, "IP du serveur :", "127.0.0.1");
        client = new SpotifyClient(ip != null ? ip.trim() : "127.0.0.1", 12345, null);
        JOptionPane.showMessageDialog(this, client.isConnected() ? "✅ Connecté !" : "❌ Échec");
    }

    private void upload() {
        if (client == null || !client.isConnected()) {
            JOptionPane.showMessageDialog(this, "Connecte-toi d'abord");
            return;
        }
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Choisis un fichier");
            return;
        }
        try {
            client.uploadSong(selectedFile, tfTitle.getText().trim(), tfArtist.getText().trim(),
                    tfAlbum.getText().trim(), tfGenre.getText().trim(),
                    Integer.parseInt(tfDuration.getText().trim()));
            JOptionPane.showMessageDialog(this, "Upload terminé !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminGUI::new);
    }
}