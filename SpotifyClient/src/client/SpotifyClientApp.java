package client;

import client.ui.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SpotifyClientApp.java
 * Fenêtre principale du client Mini Spotify.
 * Orchestre l'UI, la connexion serveur et le lecteur audio.
 *
 * Architecture :
 *  ┌──────────────────────────────────────────────────┐
 *  │  TopBar (titre + boutons navigation)             │
 *  ├─────────────┬────────────────────────────────────┤
 *  │  Sidebar    │  MainPanel (grille de musiques)    │
 *  │  (nav)      │                                    │
 *  ├─────────────┴────────────────────────────────────┤
 *  │  PlayerBar (lecture, progression, volume)        │
 *  └──────────────────────────────────────────────────┘
 */
public class SpotifyClientApp extends JFrame {

    private ServerConnection server;
    private AudioPlayer      audioPlayer;
    private ExecutorService  executor;

    // Composants UI
    private Sidebar   sidebar;
    private MainPanel mainPanel;
    private PlayerBar playerBar;

    // État
    private String  currentTrack = null;
    private boolean isLoading    = false;
    private List<String> playlist;

    public SpotifyClientApp(ServerConnection server) {
        this.server      = server;
        this.audioPlayer = new AudioPlayer();
        this.executor    = Executors.newCachedThreadPool();

        setupAudioCallbacks();
        buildFrame();
        loadMusicList();
    }

    /** Configure les callbacks du lecteur audio */
    private void setupAudioCallbacks() {
        audioPlayer.setOnFinished(() -> SwingUtilities.invokeLater(() -> {
            // Quand une musique se termine, passer à la suivante
            playNext();
        }));
        audioPlayer.setOnStarted(() -> SwingUtilities.invokeLater(() -> {
            playerBar.setPlaying(true);
        }));
    }

    /** Construit la fenêtre principale */
    private void buildFrame() {
        setTitle("Mini Spotify");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        // Icône
        try {
            // Utilise une couleur verte si pas d'icône disponible
            Image icon = createGreenIcon();
            setIconImage(icon);
        } catch (Exception ignored) {}

        // Layout principal
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(SpotifyColors.BG_DARK);

        // Sidebar
        sidebar = new Sidebar();
        sidebar.setOnSectionChange(section -> {
            mainPanel.showSection(section);
        });

        // MainPanel
        mainPanel = new MainPanel();
        mainPanel.setOnPlay(this::playMusic);
        mainPanel.setOnLike(this::toggleLike);
        mainPanel.setOnRefreshRequest(this::loadMusicList);

        // PlayerBar
        playerBar = new PlayerBar();
        setupPlayerBarCallbacks();

        // Progress timer (met à jour la barre de progression)
        new Timer(500, e -> updateProgress()).start();

        // Assemblage
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(sidebar,   BorderLayout.WEST);
        center.add(mainPanel, BorderLayout.CENTER);

        root.add(center,    BorderLayout.CENTER);
        root.add(playerBar, BorderLayout.SOUTH);

        setContentPane(root);

        // Fermeture propre
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                audioPlayer.stop();
                server.disconnect();
                executor.shutdownNow();
            }
        });
    }

    /** Configure les callbacks du player bar */
    private void setupPlayerBarCallbacks() {
        playerBar.setOnPlay(   () -> { if (!audioPlayer.isPaused()) return; audioPlayer.togglePause(); playerBar.setPlaying(true);  });
        playerBar.setOnPause(  () -> { audioPlayer.togglePause(); playerBar.setPlaying(audioPlayer.isPlaying()); });
        playerBar.setOnNext(   this::playNext);
        playerBar.setOnPrevious(this::playPrevious);
        playerBar.setOnSeek(   seconds -> { audioPlayer.seek(seconds); });
        playerBar.setOnVolume( vol -> { /* Volume géré par le système - pas de support direct JLayer */ });
        playerBar.setOnLike(   () -> { if (currentTrack != null) toggleLike(currentTrack); });
    }

    /** Charge la liste des musiques depuis le serveur */
    private void loadMusicList() {
        showLoading("Chargement de la bibliothèque...");
        executor.submit(() -> {
            try {
                List<String> musics = server.getMusicList();
                this.playlist = musics;
                SwingUtilities.invokeLater(() -> {
                    hideLoading();
                    mainPanel.updateMusicList(musics);
                    mainPanel.showSection(sidebar.getCurrentSection());
                    setTitle("Mini Spotify — " + musics.size() + " musique(s)");
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    hideLoading();
                    showError("Impossible de charger la liste : " + e.getMessage());
                });
            }
        });
    }

    /**
     * Lance la lecture d'une musique.
     * Télécharge les données depuis le serveur puis joue en local.
     */
    private void playMusic(String fileName) {
        if (isLoading) return;
        showLoading("Chargement de « " + fileName.replace(".mp3","") + " »...");

        executor.submit(() -> {
            try {
                byte[] data = server.streamMusic(fileName);
                SwingUtilities.invokeLater(() -> {
                    hideLoading();
                    currentTrack = fileName;
                    audioPlayer.play(data);
                    playerBar.setCurrentTrack(fileName);
                    playerBar.setPlaying(true);
                    playerBar.setLiked(mainPanel.isLiked(fileName));
                    mainPanel.setCurrentTrack(fileName);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    hideLoading();
                    showError("Erreur lecture : " + e.getMessage());
                });
            }
        });
    }

    /** Musique suivante */
    private void playNext() {
        if (playlist == null || playlist.isEmpty()) return;
        int idx = playlist.indexOf(currentTrack);
        idx = (idx + 1) % playlist.size();
        playMusic(playlist.get(idx));
    }

    /** Musique précédente */
    private void playPrevious() {
        if (playlist == null || playlist.isEmpty()) return;
        int idx = playlist.indexOf(currentTrack);
        idx = (idx - 1 + playlist.size()) % playlist.size();
        playMusic(playlist.get(idx));
    }

    /** Toggle like d'une musique */
    private void toggleLike(String fileName) {
        mainPanel.toggleLike(fileName);
        if (fileName.equals(currentTrack)) {
            playerBar.setLiked(mainPanel.isLiked(fileName));
        }
    }

    /** Met à jour la barre de progression */
    private void updateProgress() {
        if (audioPlayer.isPlaying()) {
            playerBar.setProgress(audioPlayer.getProgressPercent());
        }
    }

    /** Affiche un overlay de chargement */
    private void showLoading(String msg) {
        isLoading = true;
        setTitle("Mini Spotify — " + msg);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    }

    private void hideLoading() {
        isLoading = false;
        setCursor(Cursor.getDefaultCursor());
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    /** Crée une icône verte simple */
    private Image createGreenIcon() {
        int size = 32;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(SpotifyColors.GREEN);
        g2.fillOval(0, 0, size, size);
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g2.drawString("♪", 7, 24);
        g2.dispose();
        return img;
    }

    /** Point d'entrée principal */
    public static void main(String[] args) {
        // Tenter d'appliquer FlatLaf (si disponible)
        try {
            Class<?> flatDark = Class.forName("com.formdev.flatlaf.FlatDarkLaf");
            UIManager.setLookAndFeel((javax.swing.LookAndFeel) flatDark.getDeclaredConstructor().newInstance());
        } catch (Exception e) {
            // FlatLaf non disponible, utilise le L&F par défaut
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        SwingUtilities.invokeLater(() -> {
            JFrame dummy = new JFrame();

            // Afficher le dialogue de connexion
            ConnectDialog dialog = new ConnectDialog(dummy);
            dialog.setVisible(true);

            if (!dialog.isConfirmed()) {
                System.exit(0);
                return;
            }

            String ip   = dialog.getServerIP();
            int    port = dialog.getServerPort();

            // Connexion au serveur
            ServerConnection server = new ServerConnection(ip, port);
            if (!server.connect()) {
                JOptionPane.showMessageDialog(null,
                    "Impossible de se connecter à " + ip + ":" + port,
                    "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }

            // Lancer l'application principale
            SpotifyClientApp app = new SpotifyClientApp(server);
            app.setVisible(true);
        });
    }
}
