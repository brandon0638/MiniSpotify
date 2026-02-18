package client.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * MainPanel.java
 * Panneau de contenu principal (zone centrale).
 * Affiche les musiques en grille de cartes style Spotify.
 * Sections : Accueil, Recherche, Bibliothèque, Titres likés.
 */
public class MainPanel extends JPanel {

    private List<String> allMusics     = new ArrayList<>();
    private Set<String>  likedMusics   = new HashSet<>();
    private String       currentTrack  = null;
    private String       searchQuery   = "";

    private Consumer<String> onPlay;
    private Consumer<String> onLike;

    private JPanel cardsPanel;
    private JTextField searchField;
    private JPanel     searchBar;
    private JLabel     headerLabel;
    private JLabel     subHeaderLabel;
    private JPanel     contentWrapper;
    private CardLayout sections;

    public MainPanel() {
        setBackground(SpotifyColors.BG_DARK);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // Barre du haut avec titre + recherche
        JPanel topBar = buildTopBar();
        add(topBar, BorderLayout.NORTH);

        // Zone de contenu scrollable
        contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);

        cardsPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, SpotifyColors.CARD_GAP, SpotifyColors.CARD_GAP));
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(8, 24, 100, 24));

        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setOpaque(false);
        styleScrollBar(scroll);

        contentWrapper.add(scroll, BorderLayout.CENTER);
        add(contentWrapper, BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(0, 0));
        bar.setBackground(SpotifyColors.BG_TOPBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, SpotifyColors.BORDER),
            BorderFactory.createEmptyBorder(0, 24, 0, 24)
        ));
        bar.setPreferredSize(new Dimension(0, SpotifyColors.TOPBAR_HEIGHT));

        // Gauche : titre de section
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        headerLabel = new JLabel("Accueil");
        headerLabel.setFont(SpotifyColors.FONT_TITLE);
        headerLabel.setForeground(SpotifyColors.TEXT_PRIMARY);
        leftPanel.add(headerLabel);
        bar.add(leftPanel, BorderLayout.WEST);

        // Centre : barre de recherche
        searchBar = buildSearchBar();
        searchBar.setVisible(false);
        bar.add(searchBar, BorderLayout.CENTER);

        // Droite : bouton refresh + info
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        RoundedButton btnRefresh = new RoundedButton("↻ Actualiser", RoundedButton.Style.SECONDARY);
        btnRefresh.setFont(SpotifyColors.FONT_SMALL);
        btnRefresh.addActionListener(e -> { if (onPlay != null) refreshRequest(); });
        rightPanel.add(btnRefresh);

        bar.add(rightPanel, BorderLayout.EAST);

        return bar;
    }

    private JPanel buildSearchBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setOpaque(false);

        // Fond arrondi pour la recherche
        JPanel searchContainer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(45, 45, 45));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.dispose();
            }
        };
        searchContainer.setOpaque(false);
        searchContainer.setPreferredSize(new Dimension(340, 40));
        searchContainer.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));

        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchContainer.add(searchIcon, BorderLayout.WEST);

        searchField = new JTextField("Rechercher des musiques...") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        searchField.setOpaque(false);
        searchField.setBorder(null);
        searchField.setFont(SpotifyColors.FONT_BODY);
        searchField.setForeground(SpotifyColors.TEXT_PRIMARY);
        searchField.setCaretColor(SpotifyColors.TEXT_PRIMARY);

        // Placeholder
        searchField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Rechercher des musiques...")) {
                    searchField.setText(""); searchField.setForeground(SpotifyColors.TEXT_PRIMARY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Rechercher des musiques...");
                    searchField.setForeground(SpotifyColors.TEXT_SECONDARY);
                }
            }
        });
        searchField.setForeground(SpotifyColors.TEXT_SECONDARY);
        searchField.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                searchQuery = searchField.getText();
                if (!searchQuery.equals("Rechercher des musiques...")) {
                    filterCards(searchQuery);
                }
            }
        });

        searchContainer.add(searchField, BorderLayout.CENTER);
        p.add(searchContainer);
        return p;
    }

    /** Met à jour la liste des musiques et recrée les cartes */
    public void updateMusicList(List<String> musics) {
        this.allMusics = new ArrayList<>(musics);
        refreshCards();
    }

    /** Rafraîchit l'affichage des cartes */
    private void refreshCards() {
        cardsPanel.removeAll();

        // En-tête de section
        if (!allMusics.isEmpty()) {
            addSectionTitle("🎵 Toutes les musiques (" + allMusics.size() + ")");
        } else {
            JLabel empty = new JLabel("Aucune musique disponible");
            empty.setFont(SpotifyColors.FONT_HEADING);
            empty.setForeground(SpotifyColors.TEXT_SECONDARY);
            cardsPanel.add(empty);
        }

        for (String music : allMusics) {
            MusicCard card = new MusicCard(music, this.onPlay, this.onLike);
            if (music.equals(currentTrack)) card.setPlaying(true);
            if (likedMusics.contains(music))  card.setLiked(true);
            cardsPanel.add(card);
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void addSectionTitle(String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(SpotifyColors.FONT_HEADING);
        lbl.setForeground(SpotifyColors.TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(16, 0, 8, 0));
        // Forcer la largeur maximale pour que le label prenne toute la largeur
        lbl.setPreferredSize(new Dimension(cardsPanel.getWidth() - 48, 40));
        cardsPanel.add(lbl);
    }

    /** Filtre les cartes selon la recherche */
    private void filterCards(String query) {
        cardsPanel.removeAll();
        String q = query.toLowerCase();

        for (String music : allMusics) {
            if (music.toLowerCase().contains(q)) {
                MusicCard card = new MusicCard(music, onPlay, onLike);
                if (music.equals(currentTrack)) card.setPlaying(true);
                if (likedMusics.contains(music)) card.setLiked(true);
                cardsPanel.add(card);
            }
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    /** Met à jour la section affichée */
    public void showSection(Sidebar.Section section) {
        cardsPanel.removeAll();

        switch (section) {
            case HOME:
                headerLabel.setText("Accueil");
                searchBar.setVisible(false);
                List<String> home = new ArrayList<>(allMusics);
                if (!home.isEmpty()) addSectionTitle("🎵 Toutes les musiques (" + home.size() + ")");
                for (String m : home) addCard(m);
                break;

            case SEARCH:
                headerLabel.setText("Rechercher");
                searchBar.setVisible(true);
                for (String m : allMusics) addCard(m);
                break;

            case LIBRARY:
                headerLabel.setText("Bibliothèque");
                searchBar.setVisible(false);
                if (!allMusics.isEmpty()) addSectionTitle("📚 Toutes les musiques (" + allMusics.size() + ")");
                for (String m : allMusics) addCard(m);
                break;

            case LIKED:
                headerLabel.setText("Titres likés");
                searchBar.setVisible(false);
                List<String> liked = new ArrayList<>(likedMusics);
                if (liked.isEmpty()) {
                    JLabel empty = new JLabel("❤️ Likez des musiques pour les retrouver ici !");
                    empty.setFont(SpotifyColors.FONT_BODY);
                    empty.setForeground(SpotifyColors.TEXT_SECONDARY);
                    cardsPanel.add(empty);
                } else {
                    addSectionTitle("♥ Titres likés (" + liked.size() + ")");
                    for (String m : liked) addCard(m);
                }
                break;
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void addCard(String music) {
        MusicCard card = new MusicCard(music, onPlay, onLike);
        if (music.equals(currentTrack)) card.setPlaying(true);
        if (likedMusics.contains(music)) card.setLiked(true);
        cardsPanel.add(card);
    }

    /** Marque la piste en cours */
    public void setCurrentTrack(String track) {
        this.currentTrack = track;
        // Mettre à jour l'état "playing" de toutes les cartes
        for (Component c : cardsPanel.getComponents()) {
            if (c instanceof MusicCard) {
                MusicCard card = (MusicCard) c;
                card.setPlaying(card.getFileName().equals(track));
            }
        }
    }

    /** Toggle le like d'une musique */
    public void toggleLike(String music) {
        if (likedMusics.contains(music)) likedMusics.remove(music);
        else likedMusics.add(music);
        // Refresh visuel
        for (Component c : cardsPanel.getComponents()) {
            if (c instanceof MusicCard) {
                MusicCard card = (MusicCard) c;
                if (card.getFileName().equals(music)) {
                    card.setLiked(likedMusics.contains(music));
                }
            }
        }
    }

    public boolean isLiked(String music)           { return likedMusics.contains(music); }
    public void setOnPlay(Consumer<String> c)      { this.onPlay = c; }
    public void setOnLike(Consumer<String> c)      { this.onLike = c; }

    // Callback pour demander un refresh au contrôleur
    private Runnable onRefreshRequest;
    public void setOnRefreshRequest(Runnable r)    { this.onRefreshRequest = r; }
    private void refreshRequest() { if (onRefreshRequest != null) onRefreshRequest.run(); }

    /** Stylise la scrollbar */
    private void styleScrollBar(JScrollPane scroll) {
        JScrollBar vsb = scroll.getVerticalScrollBar();
        vsb.setBackground(SpotifyColors.BG_DARK);
        vsb.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(80, 80, 80);
                trackColor = SpotifyColors.BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
            private JButton createZeroButton() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
        });
    }
}
