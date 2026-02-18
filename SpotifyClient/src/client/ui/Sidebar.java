package client.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Sidebar.java
 * Barre latérale gauche style Spotify.
 * Navigation : Home, Recherche, Bibliothèque, Titres likés
 */
public class Sidebar extends JPanel {

    public enum Section { HOME, SEARCH, LIBRARY, LIKED }

    private Section currentSection = Section.HOME;
    private Consumer<Section> onSectionChange;
    private List<SidebarItem> items = new ArrayList<>();

    public Sidebar() {
        setBackground(SpotifyColors.BG_SIDEBAR);
        setPreferredSize(new Dimension(SpotifyColors.SIDEBAR_WIDTH, 0));
        setLayout(new BorderLayout());

        buildContent();
    }

    private void buildContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));

        // Logo Mini Spotify
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        logoPanel.setOpaque(false);
        logoPanel.setMaximumSize(new Dimension(SpotifyColors.SIDEBAR_WIDTH, 50));

        JLabel logo = new JLabel("🎵 MiniSpotify");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(SpotifyColors.TEXT_PRIMARY);
        logoPanel.add(logo);
        content.add(logoPanel);
        content.add(Box.createVerticalStrut(24));

        // Séparateur "Navigation"
        content.add(createSectionLabel("NAVIGATION"));
        content.add(Box.createVerticalStrut(4));

        // Items navigation
        addItem(content, "  🏠  Accueil",        Section.HOME,    true);
        addItem(content, "  🔍  Rechercher",      Section.SEARCH,  false);
        addItem(content, "  📚  Bibliothèque",    Section.LIBRARY, false);

        content.add(Box.createVerticalStrut(24));

        // Séparateur "Ma bibliothèque"
        content.add(createSectionLabel("MA BIBLIOTHÈQUE"));
        content.add(Box.createVerticalStrut(4));

        addItem(content, "  ♥  Titres likés",    Section.LIKED,   false);

        content.add(Box.createVerticalGlue());

        // Info version en bas
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 8));
        bottomPanel.setOpaque(false);
        JLabel version = new JLabel("Mini Spotify v1.0");
        version.setFont(SpotifyColors.FONT_SMALL);
        version.setForeground(SpotifyColors.TEXT_MUTED);
        bottomPanel.add(version);

        add(content, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(SpotifyColors.TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(SpotifyColors.SIDEBAR_WIDTH, 20));
        wrapper.add(lbl);
        // Retour direct du label dans un panel interne
        return lbl;
    }

    private void addItem(JPanel parent, String text, Section section, boolean active) {
        SidebarItem item = new SidebarItem(text, section, section == currentSection);
        item.setOnClick(s -> {
            currentSection = s;
            // Mettre à jour l'apparence de tous les items
            items.forEach(i -> i.setActive(i.getSection() == currentSection));
            if (onSectionChange != null) onSectionChange.accept(s);
        });
        items.add(item);
        parent.add(item);
    }

    public void setOnSectionChange(Consumer<Section> c) { this.onSectionChange = c; }
    public Section getCurrentSection() { return currentSection; }

    /** Item de navigation dans la sidebar */
    private static class SidebarItem extends JPanel {

        private final String text;
        private final Section section;
        private boolean active;
        private boolean hovered = false;
        private Consumer<Section> onClick;

        SidebarItem(String text, Section section, boolean active) {
            this.text    = text;
            this.section = section;
            this.active  = active;

            setOpaque(false);
            setMaximumSize(new Dimension(SpotifyColors.SIDEBAR_WIDTH, 44));
            setPreferredSize(new Dimension(SpotifyColors.SIDEBAR_WIDTH, 44));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    if (onClick != null) onClick.accept(section);
                }
            });
        }

        void setActive(boolean a)           { active = a; repaint(); }
        void setOnClick(Consumer<Section> c) { onClick = c; }
        Section getSection()                { return section; }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // Fond hover
            if (hovered && !active) {
                g2.setColor(new Color(255,255,255,12));
                g2.fillRect(0, 0, w, h);
            }

            // Indicateur actif : barre verte à gauche
            if (active) {
                g2.setColor(SpotifyColors.GREEN);
                g2.fillRect(0, (h-24)/2, 4, 24);
            }

            // Texte
            g2.setFont(active ? SpotifyColors.FONT_SUBHEAD : SpotifyColors.FONT_BODY);
            g2.setColor(active ? SpotifyColors.TEXT_PRIMARY : SpotifyColors.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 16, (h + fm.getAscent() - fm.getDescent()) / 2);

            g2.dispose();
        }
    }
}
