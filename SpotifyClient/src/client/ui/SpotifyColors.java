package client.ui;

import java.awt.*;

/**
 * SpotifyColors.java
 * Palette de couleurs et constantes visuelles du thème Spotify Dark 2026.
 */
public class SpotifyColors {

    // Couleurs principales
    public static final Color BG_DARK        = new Color(12, 12, 12);     // Fond principal très sombre
    public static final Color BG_SIDEBAR     = new Color(18, 18, 18);     // Sidebar
    public static final Color BG_CARD        = new Color(24, 24, 24);     // Cartes musique
    public static final Color BG_CARD_HOVER  = new Color(40, 40, 40);     // Hover cartes
    public static final Color BG_PLAYER      = new Color(16, 16, 16);     // Barre player
    public static final Color BG_TOPBAR      = new Color(20, 20, 20);     // Topbar

    public static final Color GREEN          = new Color(30, 215, 96);    // Vert Spotify iconique
    public static final Color GREEN_HOVER    = new Color(29, 185, 84);    // Vert hover
    public static final Color GREEN_DARK     = new Color(20, 150, 60);    // Vert foncé

    public static final Color TEXT_PRIMARY   = new Color(255, 255, 255);  // Blanc
    public static final Color TEXT_SECONDARY = new Color(179, 179, 179);  // Gris clair
    public static final Color TEXT_MUTED     = new Color(107, 107, 107);  // Gris sombre

    public static final Color ACCENT_PURPLE  = new Color(130, 92, 198);   // Accent violet
    public static final Color ACCENT_BLUE    = new Color(33, 150, 243);   // Accent bleu
    public static final Color ACCENT_PINK    = new Color(232, 62, 140);   // Accent rose (liked)

    public static final Color PROGRESS_BG    = new Color(60, 60, 60);     // Fond barre progression
    public static final Color PROGRESS_FG    = new Color(255, 255, 255);  // Barre progression active
    public static final Color PROGRESS_HOVER = new Color(30, 215, 96);    // Progression hover

    public static final Color BORDER         = new Color(35, 35, 35);     // Bordures subtiles
    public static final Color SEPARATOR      = new Color(40, 40, 40);     // Séparateurs

    // Fonts
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEAD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_ICON    = new Font("Segoe UI", Font.BOLD, 18);

    // Dimensions
    public static final int SIDEBAR_WIDTH  = 240;
    public static final int PLAYER_HEIGHT  = 90;
    public static final int TOPBAR_HEIGHT  = 64;
    public static final int CARD_SIZE      = 180;
    public static final int CARD_GAP       = 16;
    public static final int TRACK_HEIGHT   = 56;
}
