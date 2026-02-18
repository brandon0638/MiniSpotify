package client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * RoundedButton.java
 * Bouton personnalisé avec coins arrondis, style Spotify.
 * Supporte plusieurs styles : PRIMARY (vert), SECONDARY (gris), ICON (transparent).
 */
public class RoundedButton extends JButton {

    public enum Style { PRIMARY, SECONDARY, ICON, GHOST }

    private Style style;
    private boolean hovered  = false;
    private boolean pressed  = false;
    private Color customBg   = null;
    private Color customFg   = null;
    private int radius       = 30;
    private float alpha      = 1.0f;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        init();
    }

    public RoundedButton(String text) {
        this(text, Style.PRIMARY);
    }

    private void init() {
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setFont(SpotifyColors.FONT_SUBHEAD);

        // Effets hover et clic
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hovered = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true;  repaint(); }
            @Override public void mouseReleased(MouseEvent e){ pressed = false; repaint(); }
        });
    }

    public void setRadius(int r) { this.radius = r; repaint(); }
    public void setCustomColors(Color bg, Color fg) { customBg = bg; customFg = fg; repaint(); }
    public void setAlpha(float a) { this.alpha = a; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Fond selon le style
        Color bg = getButtonBg();
        Color fg = getButtonFg();

        // Effet pressed : légèrement plus sombre
        if (pressed && !bg.equals(new Color(0,0,0,0))) {
            bg = bg.darker();
        }

        // Alpha global
        if (alpha < 1.0f) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }

        // Dessiner le fond arrondi
        if (bg.getAlpha() > 0) {
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));
        }

        // Effet hover : overlay légèrement plus clair
        if (hovered && style != Style.GHOST && bg.getAlpha() > 0) {
            g2.setColor(new Color(255, 255, 255, 15));
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));
        }

        // Texte centré
        g2.setFont(getFont());
        g2.setColor(fg);
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), tx, ty);

        g2.dispose();
    }

    private Color getButtonBg() {
        if (customBg != null) return customBg;
        switch (style) {
            case PRIMARY:   return hovered ? SpotifyColors.GREEN_HOVER : SpotifyColors.GREEN;
            case SECONDARY: return hovered ? SpotifyColors.BG_CARD_HOVER : SpotifyColors.BG_CARD;
            case ICON:      return hovered ? new Color(255,255,255,30) : new Color(0,0,0,0);
            case GHOST:     return new Color(0,0,0,0);
            default:        return SpotifyColors.GREEN;
        }
    }

    private Color getButtonFg() {
        if (customFg != null) return customFg;
        switch (style) {
            case PRIMARY:   return Color.BLACK;
            case SECONDARY: return SpotifyColors.TEXT_PRIMARY;
            case ICON:      return SpotifyColors.TEXT_SECONDARY;
            case GHOST:     return hovered ? SpotifyColors.TEXT_PRIMARY : SpotifyColors.TEXT_SECONDARY;
            default:        return Color.BLACK;
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 20, d.height + 8);
    }
}
