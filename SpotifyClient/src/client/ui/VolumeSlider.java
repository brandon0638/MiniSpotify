package client.ui;

import javax.swing.*;
import java.awt.*;

/**
 * VolumeSlider.java - Slider de volume style Spotify (même apparence que ProgressSlider)
 */
public class VolumeSlider extends JSlider {

    public VolumeSlider(int min, int max, int value) {
        super(min, max, value);
        setOpaque(false);

        // Réutilise le même UI que ProgressSlider
        setUI(new javax.swing.plaf.basic.BasicSliderUI(this) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Rectangle tr = this.trackRect;
                int cy = tr.y + tr.height / 2;
                int h  = 4;
                g2.setColor(SpotifyColors.PROGRESS_BG);
                g2.fillRoundRect(tr.x, cy - h/2, tr.width, h, h, h);
                double ratio = (double)(slider.getValue() - slider.getMinimum())
                             / (slider.getMaximum() - slider.getMinimum());
                int filled = (int)(tr.width * ratio);
                g2.setColor(SpotifyColors.TEXT_SECONDARY);
                if (filled > 0) g2.fillRoundRect(tr.x, cy - h/2, filled, h, h, h);
                g2.dispose();
            }

            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Rectangle t = this.thumbRect;
                int cx = t.x + t.width/2, cy = t.y + t.height/2, r = 5;
                g2.setColor(Color.WHITE);
                g2.fillOval(cx-r, cy-r, r*2, r*2);
                g2.dispose();
            }

            @Override public Dimension getThumbSize() { return new Dimension(12, 12); }
        });
    }
}
