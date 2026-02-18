package client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * ProgressSlider.java
 * Slider de progression style Spotify (ligne fine avec point au hover).
 */
public class ProgressSlider extends JSlider {

    private boolean hovered = false;

    public ProgressSlider(int min, int max, int value) {
        super(min, max, value);
        setOpaque(false);
        setUI(new SpotifySliderUI(this, false));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
        });
    }

    /** SliderUI personnalisé pour ressembler à Spotify */
    private static class SpotifySliderUI extends javax.swing.plaf.basic.BasicSliderUI {

        private final boolean isVolume;

        SpotifySliderUI(JSlider slider, boolean isVolume) {
            super(slider);
            this.isVolume = isVolume;
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Rectangle trackRect = this.trackRect;
            int cy = trackRect.y + trackRect.height / 2;
            int h  = 4;

            // Fond de la track
            g2.setColor(SpotifyColors.PROGRESS_BG);
            g2.fillRoundRect(trackRect.x, cy - h/2, trackRect.width, h, h, h);

            // Partie jouée
            double ratio = (double)(slider.getValue() - slider.getMinimum())
                         / (slider.getMaximum() - slider.getMinimum());
            int filled = (int)(trackRect.width * ratio);

            g2.setColor(SpotifyColors.GREEN);
            if (filled > 0) {
                g2.fillRoundRect(trackRect.x, cy - h/2, filled, h, h, h);
            }

            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Rectangle thumbRect = this.thumbRect;
            int cx = thumbRect.x + thumbRect.width  / 2;
            int cy = thumbRect.y + thumbRect.height / 2;
            int r  = 6;

            // Cercle blanc = thumb
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - r, cy - r, r*2, r*2);

            g2.dispose();
        }

        @Override public Dimension getThumbSize() { return new Dimension(14, 14); }
    }
}
