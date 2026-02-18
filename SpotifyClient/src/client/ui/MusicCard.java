package client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * MusicCard.java
 * Carte d'une musique style Spotify.
 * Affiche : pochette (couleur générée), titre, artiste, bouton play au hover.
 */
public class MusicCard extends JPanel {

    private String fileName;
    private String displayName; // nom sans extension
    private String artist;
    private boolean hovered = false;
    private boolean liked   = false;
    private boolean playing = false;
    private Color coverColor;

    private Consumer<String> onPlay;
    private Consumer<String> onLike;

    // Couleurs de pochette générées automatiquement
    private static final Color[] COVER_COLORS = {
        new Color(81, 56, 143),   // violet
        new Color(39, 90, 84),    // vert sombre
        new Color(140, 52, 52),   // rouge
        new Color(39, 80, 135),   // bleu
        new Color(140, 100, 30),  // orange
        new Color(80, 100, 40),   // vert olive
        new Color(100, 40, 100),  // rose foncé
        new Color(30, 80, 100),   // turquoise
    };

    public MusicCard(String fileName, Consumer<String> onPlay, Consumer<String> onLike) {
        this.fileName    = fileName;
        this.displayName = fileName.replace(".mp3", "").replace("_", " ");
        this.artist      = "Artiste Inconnu";
        this.onPlay      = onPlay;
        this.onLike      = onLike;

        // Couleur de pochette déterministe selon le nom
        int colorIdx   = Math.abs(fileName.hashCode()) % COVER_COLORS.length;
        this.coverColor = COVER_COLORS[colorIdx];

        setPreferredSize(new Dimension(SpotifyColors.CARD_SIZE, SpotifyColors.CARD_SIZE + 60));
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && onPlay != null) onPlay.accept(fileName);
            }
        });
    }

    public void setPlaying(boolean playing) { this.playing = playing; repaint(); }
    public void setLiked(boolean liked)     { this.liked   = liked;   repaint(); }
    public void setArtist(String artist)    { this.artist  = artist;  repaint(); }
    public String getFileName()             { return fileName; }
    public boolean isLiked()               { return liked; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = SpotifyColors.CARD_SIZE;
        int h = SpotifyColors.CARD_SIZE;
        int arc = 12;

        // Fond de la carte (hover effect)
        Color bg = hovered ? SpotifyColors.BG_CARD_HOVER : SpotifyColors.BG_CARD;
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

        // Pochette carrée avec coins arrondis
        int pad = 16;
        g2.setColor(coverColor);
        g2.fillRoundRect(pad, pad, w - pad*2, h - pad*2, 8, 8);

        // Dégradé sur la pochette
        GradientPaint gp = new GradientPaint(
            pad, pad, coverColor.brighter(),
            pad, h - pad, coverColor.darker()
        );
        g2.setPaint(gp);
        g2.fillRoundRect(pad, pad, w - pad*2, h - pad*2, 8, 8);

        // Note de musique au centre de la pochette
        g2.setColor(new Color(255,255,255,80));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        FontMetrics fm = g2.getFontMetrics();
        String note = "♪";
        int nx = pad + (w - pad*2 - fm.stringWidth(note)) / 2;
        int ny = pad + (h - pad*2) / 2 + fm.getAscent() / 2;
        g2.drawString(note, nx, ny);

        // Indicateur "en cours de lecture" (coins de la pochette brillants)
        if (playing) {
            g2.setColor(SpotifyColors.GREEN);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(pad, pad, w - pad*2, h - pad*2, 8, 8);
        }

        // Bouton play (cercle vert) visible au hover
        if (hovered) {
            int btnSize = 48;
            int btnX    = w - btnSize - pad;
            int btnY    = h - btnSize - 4;

            // Ombre du bouton
            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillOval(btnX + 2, btnY + 4, btnSize, btnSize);

            // Bouton vert
            g2.setColor(SpotifyColors.GREEN);
            g2.fillOval(btnX, btnY, btnSize, btnSize);

            // Triangle play
            g2.setColor(Color.BLACK);
            int[] px = { btnX + 18, btnX + 18, btnX + 34 };
            int[] py = { btnY + 14, btnY + 34, btnY + 24 };
            g2.fillPolygon(px, py, 3);

            // Bouton like (coeur) en haut à droite de la pochette
            int heartX = w - 28 - pad + pad; // position relative
            int heartY = pad + 8;
            g2.setColor(liked ? SpotifyColors.ACCENT_PINK : new Color(255,255,255,120));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            g2.drawString("♥", heartX - 10, heartY + 18);
        }

        // Texte sous la pochette
        int textY = h + 4;

        // Titre
        g2.setFont(SpotifyColors.FONT_SUBHEAD);
        g2.setColor(playing ? SpotifyColors.GREEN : SpotifyColors.TEXT_PRIMARY);
        String title = truncate(displayName, 22);
        g2.drawString(title, pad, textY + 16);

        // Artiste
        g2.setFont(SpotifyColors.FONT_SMALL);
        g2.setColor(SpotifyColors.TEXT_SECONDARY);
        g2.drawString(artist, pad, textY + 32);

        g2.dispose();
    }

    /** Ajoute un click listener sur le bouton like */
    @Override
    protected void processMouseEvent(MouseEvent e) {
        super.processMouseEvent(e);
        if (e.getID() == MouseEvent.MOUSE_CLICKED) {
            // Détection zone coeur (approximative)
            int heartX = SpotifyColors.CARD_SIZE - 28;
            int heartY = 16 + 8;
            if (hovered && e.getX() >= heartX - 10 && e.getX() <= heartX + 20
                        && e.getY() >= heartY && e.getY() <= heartY + 24) {
                liked = !liked;
                if (onLike != null) onLike.accept(fileName);
                repaint();
                return;
            }
            // Click simple : play
            if (onPlay != null) onPlay.accept(fileName);
        }
    }

    private String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
