package client.ui;

import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.function.Consumer;

/**
 * PlayerBar.java
 * Barre de lecture en bas de l'écran (style Spotify).
 * Contient : info piste | contrôles | volume
 */
public class PlayerBar extends JPanel {

    // Callbacks vers le contrôleur principal
    private Runnable onPlay;
    private Runnable onPause;
    private Runnable onNext;
    private Runnable onPrevious;
    private Consumer<Integer> onSeek;       // secondes (+ ou -)
    private Consumer<Integer> onVolume;     // 0-100
    private Runnable onLike;

    // État
    private String currentTrack = "Aucune musique";
    private boolean playing     = false;
    private boolean liked       = false;
    private int progress        = 0;  // 0-100
    private int volume          = 80; // 0-100

    // Composants UI
    private JLabel trackLabel;
    private JLabel artistLabel;
    private JLabel likeLabel;
    private ProgressSlider progressBar;
    private VolumeSlider  volumeSlider;
    private RoundedButton btnPlay;
    private RoundedButton btnPrev;
    private RoundedButton btnNext;
    private RoundedButton btnShuffle;
    private RoundedButton btnRepeat;
    private Timer progressTimer;

    public PlayerBar() {
        setBackground(SpotifyColors.BG_PLAYER);
        setPreferredSize(new Dimension(0, SpotifyColors.PLAYER_HEIGHT));
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, SpotifyColors.BORDER));
        buildUI();
        startProgressTimer();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;

        // === GAUCHE : info piste ===
        JPanel left = buildLeftPanel();
        gbc.gridx = 0; gbc.weightx = 1.0;
        add(left, gbc);

        // === CENTRE : contrôles ===
        JPanel center = buildCenterPanel();
        gbc.gridx = 1; gbc.weightx = 1.2;
        add(center, gbc);

        // === DROITE : volume ===
        JPanel right = buildRightPanel();
        gbc.gridx = 2; gbc.weightx = 1.0;
        add(right, gbc);
    }

    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setOpaque(false);

        // Miniature pochette
        JPanel cover = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(50, 50, 80));
                g2.fillRoundRect(0, 0, 56, 56, 8, 8);
                g2.setColor(new Color(255,255,255,60));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 24));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("♪", (56 - fm.stringWidth("♪"))/2, 38);
                g2.dispose();
            }
        };
        cover.setPreferredSize(new Dimension(56, 56));
        cover.setOpaque(false);
        p.add(cover);

        // Textes
        JPanel texts = new JPanel();
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.setOpaque(false);

        trackLabel = new JLabel("Aucune musique");
        trackLabel.setFont(SpotifyColors.FONT_SUBHEAD);
        trackLabel.setForeground(SpotifyColors.TEXT_PRIMARY);
        texts.add(trackLabel);

        artistLabel = new JLabel("—");
        artistLabel.setFont(SpotifyColors.FONT_SMALL);
        artistLabel.setForeground(SpotifyColors.TEXT_SECONDARY);
        texts.add(artistLabel);

        p.add(texts);

        // Bouton like
        likeLabel = new JLabel("♡");
        likeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        likeLabel.setForeground(SpotifyColors.TEXT_SECONDARY);
        likeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        likeLabel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                liked = !liked;
                updateLikeButton();
                if (onLike != null) onLike.run();
            }
        });
        p.add(likeLabel);

        return p;
    }

    private JPanel buildCenterPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);

        // Boutons de contrôle
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        controls.setOpaque(false);

        btnShuffle = new RoundedButton("⇄", RoundedButton.Style.ICON);
        btnShuffle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnShuffle.setPreferredSize(new Dimension(36, 36));
        btnShuffle.setToolTipText("Aléatoire");
        controls.add(btnShuffle);

        btnPrev = new RoundedButton("⏮", RoundedButton.Style.ICON);
        btnPrev.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        btnPrev.setPreferredSize(new Dimension(36, 36));
        btnPrev.setToolTipText("Précédent");
        btnPrev.addActionListener(e -> { if (onPrevious != null) onPrevious.run(); });
        controls.add(btnPrev);

        btnPlay = new RoundedButton("▶", RoundedButton.Style.PRIMARY);
        btnPlay.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnPlay.setPreferredSize(new Dimension(42, 42));
        btnPlay.setRadius(42);
        btnPlay.addActionListener(e -> {
            if (playing) { if (onPause != null) onPause.run(); }
            else         { if (onPlay  != null) onPlay.run();  }
        });
        controls.add(btnPlay);

        btnNext = new RoundedButton("⏭", RoundedButton.Style.ICON);
        btnNext.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        btnNext.setPreferredSize(new Dimension(36, 36));
        btnNext.setToolTipText("Suivant");
        btnNext.addActionListener(e -> { if (onNext != null) onNext.run(); });
        controls.add(btnNext);

        btnRepeat = new RoundedButton("⟳", RoundedButton.Style.ICON);
        btnRepeat.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        btnRepeat.setPreferredSize(new Dimension(36, 36));
        btnRepeat.setToolTipText("Répéter");
        controls.add(btnRepeat);

        p.add(Box.createVerticalGlue());
        p.add(controls);

        // Barre de progression
        JPanel progressPanel = new JPanel(new BorderLayout(8, 0));
        progressPanel.setOpaque(false);
        progressPanel.setBorder(BorderFactory.createEmptyBorder(4, 40, 4, 40));

        JLabel timeCurrent = new JLabel("0:00");
        timeCurrent.setFont(SpotifyColors.FONT_SMALL);
        timeCurrent.setForeground(SpotifyColors.TEXT_SECONDARY);

        JLabel timeTotal = new JLabel("0:00");
        timeTotal.setFont(SpotifyColors.FONT_SMALL);
        timeTotal.setForeground(SpotifyColors.TEXT_SECONDARY);

        progressBar = new ProgressSlider(0, 100, 0);
        progressBar.addChangeListener(e -> {
            if (progressBar.getValueIsAdjusting() && onSeek != null) {
                // seek relatif approximatif
            }
        });

        progressPanel.add(timeCurrent, BorderLayout.WEST);
        progressPanel.add(progressBar, BorderLayout.CENTER);
        progressPanel.add(timeTotal,   BorderLayout.EAST);

        p.add(progressPanel);
        p.add(Box.createVerticalGlue());

        return p;
    }

    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        p.setOpaque(false);

        // Icône volume
        JLabel volIcon = new JLabel("🔊");
        volIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        volIcon.setForeground(SpotifyColors.TEXT_SECONDARY);
        p.add(volIcon);

        // Slider volume
        volumeSlider = new VolumeSlider(0, 100, volume);
        volumeSlider.setPreferredSize(new Dimension(100, 20));
        volumeSlider.addChangeListener(e -> {
            volume = volumeSlider.getValue();
            if (onVolume != null) onVolume.accept(volume);
        });
        p.add(volumeSlider);

        return p;
    }

    /** Met à jour l'affichage pour la piste en cours */
    public void setCurrentTrack(String fileName) {
        this.currentTrack = fileName;
        String display = fileName.replace(".mp3", "").replace("_", " ");
        trackLabel.setText(display.length() > 30 ? display.substring(0, 28) + "…" : display);
        artistLabel.setText("Mini Spotify");
    }

    public void setPlaying(boolean playing) {
        this.playing = playing;
        btnPlay.setText(playing ? "⏸" : "▶");
        repaint();
    }

    public void setProgress(int percent) {
        this.progress = Math.max(0, Math.min(100, percent));
        if (!progressBar.getValueIsAdjusting()) {
            progressBar.setValue(this.progress);
        }
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
        updateLikeButton();
    }

    private void updateLikeButton() {
        likeLabel.setText(liked ? "♥" : "♡");
        likeLabel.setForeground(liked ? SpotifyColors.ACCENT_PINK : SpotifyColors.TEXT_SECONDARY);
    }

    // Callbacks setters
    public void setOnPlay(Runnable r)             { this.onPlay     = r; }
    public void setOnPause(Runnable r)            { this.onPause    = r; }
    public void setOnNext(Runnable r)             { this.onNext     = r; }
    public void setOnPrevious(Runnable r)         { this.onPrevious = r; }
    public void setOnSeek(Consumer<Integer> c)    { this.onSeek     = c; }
    public void setOnVolume(Consumer<Integer> c)  { this.onVolume   = c; }
    public void setOnLike(Runnable r)             { this.onLike     = r; }
    public boolean isLiked()                      { return liked; }

    /** Timer qui anime légèrement la barre de progression */
    private void startProgressTimer() {
        progressTimer = new Timer(1000, e -> {
            // L'AudioPlayer met à jour via setProgress()
        });
        progressTimer.start();
    }
}
