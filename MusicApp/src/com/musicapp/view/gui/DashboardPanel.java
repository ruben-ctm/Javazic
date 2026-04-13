package com.musicapp.view.gui;

import com.musicapp.model.entity.*;
import com.musicapp.model.enums.Genre;
import com.musicapp.model.enums.PlaylistVisibility;
import com.musicapp.model.enums.Role;
import com.musicapp.model.service.AudioPlayerService;
import com.musicapp.model.service.AuthService;
import com.musicapp.model.service.CatalogService;
import com.musicapp.model.service.PlaylistService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import javax.swing.plaf.basic.BasicSliderUI;

public class DashboardPanel extends JPanel {
    private MainFrame parent;
    private AuthService authService;
    private CatalogService catalogService;
    private PlaylistService playlistService;
    private AudioPlayerService audioService;

    // Center content
    private JPanel mainContent;
    private JPanel headerPanel;
    private JLabel headerTypeLabel;
    private JLabel headerTitleLabel;
    private JLabel headerSubtitleLabel;

    private DefaultTableModel tableModel;
    private JTable songTable;

    // Top Bar
    private JTextField searchField;

    // Player Bar
    private JLabel currentSongTitleLabel;
    private JLabel currentSongArtistLabel;
    private JLabel headerDescriptionLabel;
    private JButton playPauseBtn;
    private JButton backBtn;
    private JButton playOptionsBtn;
    private JButton shufBtn;
    private JButton loopBtn;
    private JButton likeBtn;
    private JSlider progressSlider;
    private JSlider volSlider;
    private JLabel currentTimeLbl;
    private JLabel totalTimeLbl;
    private JButton bigPlayBtn;
    // Sidebar
    private DefaultListModel<Playlist> myPlaylistsModel;
    private DefaultListModel<Playlist> adminPlaylistsModel;
    private JList<Playlist> myPlaylistsList;
    private JList<Playlist> adminPlaylistsList;
    private JPanel sidebar;
    private JPanel adminDropHintArea;
    private JPanel officialPlaylistsShelf;
    private JPanel artistAlbumsShelf;

    // State
    private Playlist currentlyViewingPlaylist = null;
    private Artist currentlyViewingArtist = null;
    private int hoveredArtistRow = -1;
    private int hoveredArtistIndex = -1;
    private boolean isShuffle = false;
    private boolean isLoop = false;
    private boolean isHeartActive = false;
    private List<Song> currentDisplayedSongs = new ArrayList<>();
    private boolean isSidebarExpanded = true;

    // Extensions
    private JPanel queueSidebar;
    private JList<Song> queueList;
    private DefaultListModel<Song> queueModel;
    private Song currentSong;
    private JPopupMenu menu;

    public DashboardPanel(MainFrame parent, AuthService authService, CatalogService catalogService,
            PlaylistService playlistService, AudioPlayerService audioService) {
        this.parent = parent;
        this.authService = authService;
        this.catalogService = catalogService;
        this.playlistService = playlistService;
        this.audioService = audioService;

        setLayout(new BorderLayout());
        setBackground(new Color(0, 0, 0));

        // --- TOP BAR (NORTH) ---
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(0, 0, 0));
        topBar.setPreferredSize(new Dimension(0, 64));
        JPanel topLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        topLeft.setOpaque(false);

        try {
            ImageIcon og = new ImageIcon("javazic.png");
            Image img = og.getImage();
            double ratio = (double) img.getWidth(null) / img.getHeight(null);
            int targetH = 80; // Massive logo as requested
            int targetW = (int) (targetH * ratio);

            Image scaled = img.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
            topLeft.add(new JLabel(new ImageIcon(scaled)));
        } catch (Exception e) {
        }

        JPanel topCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, -4));
        topCenter.setOpaque(false);
        JButton topHomeBtn = createIconButton(new HomeIcon());
        topHomeBtn.setPreferredSize(new Dimension(48, 48));
        topHomeBtn.addActionListener(e -> showCatalog());

        JPanel searchBox = new JPanel(new BorderLayout());
        searchBox.setOpaque(false);
        searchBox.setPreferredSize(new Dimension(350, 48));
        searchField = new JTextField(" Que souhaitez-vous écouter ?");
        searchField.setBackground(new Color(40, 40, 40));
        searchField.setForeground(new Color(179, 179, 179));
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(new EmptyBorder(0, 40, 0, 10)); // Removed white borders!
        searchField.getCaret().setVisible(false);
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                searchField.getCaret().setVisible(true);
                if (searchField.getText().equals(" Que souhaitez-vous écouter ?")) {
                    searchField.setText("");
                    searchField.setForeground(Color.WHITE);
                }
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                searchField.getCaret().setVisible(false);
                if (searchField.getText().isEmpty()) {
                    searchField.setForeground(new Color(179, 179, 179));
                    searchField.setText(" Que souhaitez-vous écouter ?");
                }
            }
        });
        searchField.addActionListener(e -> {
            if (!searchField.getText().equals(" Que souhaitez-vous écouter ?"))
                searchSong(searchField.getText());
        });
        searchBox.add(searchField, BorderLayout.CENTER);

        topCenter.add(topHomeBtn);
        topCenter.add(searchBox);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 6));
        topRight.setOpaque(false);
        JButton profileBtn = createIconButton(new ProfileCircIcon());
        profileBtn.setPreferredSize(new Dimension(48, 48));
        profileBtn.addActionListener(e -> showProfileMenu(profileBtn));
        topRight.add(profileBtn);

        topBar.add(topLeft, BorderLayout.WEST);
        topBar.add(topCenter, BorderLayout.CENTER);
        topBar.add(topRight, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // --- SIDEBAR & MAIN CONTENT ---
        sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(18, 18, 18));
        sidebar.setPreferredSize(new Dimension(280, 0));
        JPanel sideTop = new JPanel();
        sideTop.setLayout(new BoxLayout(sideTop, BoxLayout.Y_AXIS));
        sideTop.setOpaque(false);
        adminPlaylistsModel = new DefaultListModel<>();
        adminPlaylistsList = createStyledList(adminPlaylistsModel);

        myPlaylistsModel = new DefaultListModel<>();
        myPlaylistsList = createStyledList(myPlaylistsModel);

        JPanel listsPanel = new JPanel();
        listsPanel.setLayout(new BoxLayout(listsPanel, BoxLayout.Y_AXIS));
        listsPanel.setOpaque(false);

        JLabel aPlLbl = new JLabel("Playlists Officielles");
        aPlLbl.setForeground(new Color(179, 179, 179));
        aPlLbl.setFont(new Font("Arial", Font.BOLD, 11));

        JLabel mPlLbl = new JLabel("Vos Playlists");
        mPlLbl.setForeground(new Color(179, 179, 179));
        mPlLbl.setFont(new Font("Arial", Font.BOLD, 11));

        JLabel libLbl = new JLabel(" Bibliothèque");
        libLbl.setForeground(new Color(179, 179, 179));
        libLbl.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel libraryHeader = new JPanel(new BorderLayout());
        libraryHeader.setOpaque(false);

        JPanel libLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        libLeft.setOpaque(false);
        libLeft.add(libLbl);

        JButton addPlBtn = createIconButton(new PlusIcon());
        addPlBtn.addActionListener(e -> createNewPlaylistPrivate());

        libraryHeader.add(libLeft, BorderLayout.WEST);
        libraryHeader.add(addPlBtn, BorderLayout.EAST);
        
        sideTop.add(Box.createRigidArea(new Dimension(0, 20))); // Space above Bibliothèque
        sideTop.add(libraryHeader);
        sideTop.add(Box.createRigidArea(new Dimension(0, 15)));

        listsPanel.add(aPlLbl);
        listsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        listsPanel.add(adminPlaylistsList);
        listsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        listsPanel.add(mPlLbl);
        listsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        listsPanel.add(myPlaylistsList);

        JScrollPane sidebarScroll = new JScrollPane(listsPanel);
        hideScrollBar(sidebarScroll);
        sidebarScroll.setOpaque(false);
        sidebarScroll.getViewport().setOpaque(false);
        sidebar.add(sideTop, BorderLayout.NORTH);
        sidebar.add(sidebarScroll, BorderLayout.CENTER);

        adminDropHintArea = new JPanel(new BorderLayout());
        adminDropHintArea.setBackground(new Color(18, 18, 18));
        adminDropHintArea.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(20, 0, 10, 0),
                BorderFactory.createLineBorder(new Color(29, 185, 84), 1, true)));
        JLabel hintLabel = new JLabel(
                "<html><center>Admin : Glissez<br>un <b>.wav</b> d'un dossier<br>sur l'appli</center></html>");
        hintLabel.setForeground(new Color(29, 185, 84));
        hintLabel.setHorizontalAlignment(SwingConstants.CENTER);
        adminDropHintArea.add(hintLabel, BorderLayout.CENTER);
        adminDropHintArea.setPreferredSize(new Dimension(260, 100));
        adminDropHintArea.setVisible(authService.isAdmin()); // FIX: Hide if not admin
        sidebar.add(adminDropHintArea, BorderLayout.SOUTH);

        // Main Content Area
        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(new Color(18, 18, 18));

        officialPlaylistsShelf = new JPanel();
        officialPlaylistsShelf.setLayout(new BoxLayout(officialPlaylistsShelf, BoxLayout.Y_AXIS));
        officialPlaylistsShelf.setOpaque(false);
        officialPlaylistsShelf.setVisible(false);

        JLabel shelfTitle = new JLabel("Playlists Officielles");
        shelfTitle.setForeground(Color.WHITE);
        shelfTitle.setFont(new Font("Arial", Font.BOLD, 24));
        shelfTitle.setBorder(new EmptyBorder(10, 20, 10, 0));

        JPanel cardPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        cardPanel.setOpaque(false);

        officialPlaylistsShelf.add(shelfTitle);
        officialPlaylistsShelf.add(cardPanel);

        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(80, 56, 160));
        headerPanel.setBorder(new EmptyBorder(40, 40, 20, 40));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JPanel topTypePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topTypePanel.setOpaque(false);

        backBtn = new JButton("<html><font size='5'>←</font>&nbsp;&nbsp;</html>");
        backBtn.setForeground(Color.WHITE);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.setVisible(false);
        backBtn.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        
        headerTypeLabel = new JLabel("Playlist");
        headerTypeLabel.setForeground(Color.WHITE);
        headerTypeLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        topTypePanel.add(backBtn);
        topTypePanel.add(headerTypeLabel);
        textPanel.add(topTypePanel);
        headerTitleLabel = new JLabel("Titre");
        headerTitleLabel.setForeground(Color.WHITE);
        headerTitleLabel.setFont(new Font("Arial", Font.BOLD, 72));
        headerTitleLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (currentlyViewingArtist != null && authService.isAdmin()) {
                    String oldName = currentlyViewingArtist.getName();
                    String newName = JOptionPane.showInputDialog(DashboardPanel.this, "Renommer l'artiste :", oldName);
                    if (newName != null && !newName.trim().isEmpty()) {
                        String trimName = newName.trim();
                        currentlyViewingArtist.setName(trimName);
                        catalogService.getAllSongs().stream()
                            .filter(s -> s.getAlbum() != null && s.getAlbum().getArtists() != null && 
                                         s.getAlbum().getArtists().stream().anyMatch(a -> a.getName().equals(oldName)))
                            .forEach(s -> {
                                s.getAlbum().getArtists().stream()
                                    .filter(a -> a.getName().equals(oldName))
                                    .forEach(a -> a.setName(trimName));
                                catalogService.updateSong(s);
                            });
                        refresh();
                    }
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                if (currentlyViewingArtist != null && authService.isAdmin()) {
                    headerTitleLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    headerTitleLabel.setToolTipText("Modifier le nom de l'artiste");
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                headerTitleLabel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                headerTitleLabel.setToolTipText(null);
            }
        });
        headerSubtitleLabel = new JLabel("utilisateur • 0 morceaux");
        headerSubtitleLabel.setForeground(Color.WHITE);
        headerSubtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        
        headerDescriptionLabel = new JLabel("");
        headerDescriptionLabel.setForeground(new Color(179, 179, 179));
        headerDescriptionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        headerDescriptionLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (currentlyViewingArtist != null && authService.isAdmin()) {
                    String oldDesc = currentlyViewingArtist.getDescription();
                    String newDesc = JOptionPane.showInputDialog(DashboardPanel.this, "Modifier la description :", oldDesc);
                    if (newDesc != null) {
                        String trimDesc = newDesc.trim();
                        currentlyViewingArtist.setDescription(trimDesc);
                        String artistName = currentlyViewingArtist.getName();
                        catalogService.getAllSongs().stream()
                            .filter(s -> s.getAlbum() != null && s.getAlbum().getArtists() != null && 
                                         s.getAlbum().getArtists().stream().anyMatch(a -> a.getName().equals(artistName)))
                            .forEach(s -> {
                                s.getAlbum().getArtists().stream()
                                    .filter(a -> a.getName().equals(artistName))
                                    .forEach(a -> a.setDescription(trimDesc));
                                catalogService.updateSong(s);
                            });
                        refresh();
                    }
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                if (currentlyViewingArtist != null && authService.isAdmin()) {
                    headerDescriptionLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    headerDescriptionLabel.setToolTipText("Modifier la description de l'artiste");
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                headerDescriptionLabel.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                headerDescriptionLabel.setToolTipText(null);
            }
        });

        textPanel.add(headerTitleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        textPanel.add(headerDescriptionLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(headerSubtitleLabel);
        headerPanel.add(textPanel, BorderLayout.CENTER);

        JPanel actionsHeaderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        actionsHeaderPanel.setOpaque(false);
        bigPlayBtn = createIconButton(new CirclePlayIconGreen());
        bigPlayBtn.addActionListener(e -> {
            if (songTable.getRowCount() > 0) {
                songTable.setRowSelectionInterval(0, 0);
                playSelectedSong();
            }
        });
        actionsHeaderPanel.add(bigPlayBtn);

        playOptionsBtn = createIconButton(new PlaylistOptionsIcon());
        playOptionsBtn.addActionListener(e -> showPlaylistOptions(playOptionsBtn));
        actionsHeaderPanel.add(playOptionsBtn);
        headerPanel.add(actionsHeaderPanel, BorderLayout.SOUTH);
        mainContent.add(headerPanel, BorderLayout.NORTH);

        // Table NO BORDER NO '#'
        String[] columns = { "Titre", "Album", "Date d'ajout", "Écoutes", "⏱" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                if (authService.isAuthenticated() && authService.getCurrentUser().getRole() == Role.ADMIN) {
                    return col < 3;
                }
                return false;
            }
        };
        tableModel.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int col = e.getColumn();
                if (row >= 0 && row < currentDisplayedSongs.size()) {
                    Song s = currentDisplayedSongs.get(row);
                    Object newVal = tableModel.getValueAt(row, col);
                    if (newVal != null) {
                        String sVal = newVal.toString();
                        if (col == 0) {
                            if (sVal.contains(" - ")) {
                                String[] parts = sVal.split(" - ", 2);
                                String artName = parts[0].trim();
                                String titlePart = parts[1].trim();
                                s.setTitle(titlePart);
                                List<Artist> parsedArtists = parseArtists(artName);
                                if (s.getAlbum() == null) {
                                    s.setAlbum(new Album("Single", 2024, parsedArtists));
                                } else {
                                    s.getAlbum().setArtists(parsedArtists);
                                }
                            } else {
                                s.setTitle(sVal);
                            }
                            catalogService.updateSong(s);
                            // Ensure renderer updates appropriately
                            SwingUtilities.invokeLater(() -> songTable.repaint());
                        } else {
                            catalogService.updateSong(s);
                        }
                    }
                }
            }
        });
        songTable = new JTable(tableModel);
        songTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        songTable.setShowGrid(false);
        songTable.setShowHorizontalLines(false);
        songTable.setShowVerticalLines(false);
        songTable.setGridColor(new Color(18, 18, 18));
        songTable.setOpaque(true);
        songTable.setBackground(new Color(18, 18, 18));
        songTable.setRowHeight(55);
        songTable.setFocusable(false);
        songTable.setIntercellSpacing(new Dimension(0, 0));

        songTable.getTableHeader().setReorderingAllowed(false);
        songTable.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        songTable.getTableHeader().setBackground(new Color(18, 18, 18));
        songTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                l.setBackground(new Color(18, 18, 18));
                l.setOpaque(true);
                l.setForeground(new Color(179, 179, 179));
                l.setBorder(new EmptyBorder(10, column == 0 ? 30 : 10, 10, 10));
                l.setFont(new Font("Arial", Font.PLAIN, 12));
                return l;
            }
        });

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                ((JComponent) c).setBorder(new EmptyBorder(0, column == 0 ? 30 : 10, 0, 10));

                if (column == 0 && row >= 0 && row < currentDisplayedSongs.size()) {
                    Song s = currentDisplayedSongs.get(row);
                    List<Artist> artists = s.getAlbum() != null ? s.getAlbum().getArtists() : new ArrayList<>();
                    if (artists.isEmpty()) artists.add(new Band("Artiste Inconnu", null));
                    
                    StringBuilder displayHtml = new StringBuilder();
                    for (int i = 0; i < artists.size(); i++) {
                        String aName = artists.get(i).getName();
                        if (row == hoveredArtistRow && i == hoveredArtistIndex) {
                            displayHtml.append("<u>").append(aName).append("</u>");
                        } else {
                            displayHtml.append(aName);
                        }
                        if (i < artists.size() - 1) displayHtml.append(" <font color='#888888'>&amp;</font> ");
                    }

                    boolean isPlayingThis = (currentSong != null && currentSong.getTitle().equals(s.getTitle()));
                    String colorStr = isPlayingThis ? "#1DB954" : "#FFFFFF";
                    String html = "<html><b color='" + colorStr + "'>" + s.getTitle() + "</b><br><font color='#B3B3B3'>"
                            + displayHtml.toString() + "</font></html>";
                    ((JLabel) c).setText(html);
                    if (isPlayingThis)
                        c.setForeground(new Color(30, 215, 96));
                    else
                        c.setForeground(Color.WHITE);
                } else {
                    c.setForeground(new Color(179, 179, 179));
                }

                c.setBackground(isSelected ? new Color(30, 30, 30) : new Color(18, 18, 18)); // Very subtle gray for
                                                                                             // selection
                if (row >= 0 && row < currentDisplayedSongs.size()) {
                    Song s = currentDisplayedSongs.get(row);
                    if (currentSong != null && currentSong.getTitle().equals(s.getTitle())) {
                        c.setBackground(new Color(18, 18, 18)); // Zero gray for playing row
                    }
                }
                return c;
            }
        };
        for (int i = 0; i < songTable.getColumnCount(); i++)
            songTable.getColumnModel().getColumn(i).setCellRenderer(renderer);

        // Column 3 is now "Écoutes", Column 4 is "⏱"
        songTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        songTable.getColumnModel().getColumn(4).setMaxWidth(80); 
        songTable.getColumnModel().getColumn(4).setMinWidth(80);

        // --- CENTER WRAPPER (Songs & Playlists) ---
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        
        JPanel shelfContainer = new JPanel();
        shelfContainer.setLayout(new BoxLayout(shelfContainer, BoxLayout.Y_AXIS));
        shelfContainer.setOpaque(false);
        shelfContainer.add(officialPlaylistsShelf);
        
        artistAlbumsShelf = new JPanel();
        artistAlbumsShelf.setLayout(new BoxLayout(artistAlbumsShelf, BoxLayout.Y_AXIS));
        artistAlbumsShelf.setOpaque(false);
        artistAlbumsShelf.setVisible(false);
        
        JLabel albumShelfTitle = new JLabel("Albums");
        albumShelfTitle.setForeground(Color.WHITE);
        albumShelfTitle.setFont(new Font("Arial", Font.BOLD, 24));
        albumShelfTitle.setBorder(new EmptyBorder(10, 20, 10, 0));
        
        JPanel albumCardPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        albumCardPanel.setOpaque(false);
        artistAlbumsShelf.add(albumShelfTitle);
        artistAlbumsShelf.add(albumCardPanel);
        
        shelfContainer.add(artistAlbumsShelf);
        centerWrapper.add(shelfContainer, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(songTable);
        hideScrollBar(scrollPane);
        scrollPane.setViewportBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(18, 18, 18));
        centerWrapper.add(scrollPane, BorderLayout.CENTER);

        mainContent.add(centerWrapper, BorderLayout.CENTER);

        // --- QUEUE SIDEBAR --- (Right)
        queueSidebar = new JPanel(new BorderLayout());
        queueSidebar.setBackground(new Color(18, 18, 18));
        queueSidebar.setPreferredSize(new Dimension(280, 0));
        queueSidebar.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(40, 40, 40)));
        queueSidebar.setVisible(false);

        JLabel queueHeader = new JLabel("File d'attente");
        queueHeader.setForeground(Color.WHITE);
        queueHeader.setFont(new Font("Arial", Font.BOLD, 18));
        queueHeader.setBorder(new EmptyBorder(20, 20, 10, 20));
        queueSidebar.add(queueHeader, BorderLayout.NORTH);

        queueModel = new DefaultListModel<>();
        queueList = new JList<>(queueModel);
        queueList.setBackground(new Color(18, 18, 18));
        queueList.setForeground(Color.WHITE);
        queueList.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Song)
                    lbl.setText(((Song) value).getTitle());
                lbl.setBorder(new EmptyBorder(5, 10, 5, 10));
                return lbl;
            }
        });
        queueList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && queueList.getSelectedValue() != null) {
                    playSpecificSong(queueList.getSelectedValue());
                }
            }
        });
        JScrollPane queueScroll = new JScrollPane(queueList);
        hideScrollBar(queueScroll);
        queueScroll.getViewport().setBackground(new Color(18, 18, 18));
        queueSidebar.add(queueScroll, BorderLayout.CENTER);

        mainContent.add(centerWrapper, BorderLayout.CENTER);

        // --- MAIN STRUCTURE ASSEMBLY ---
        JPanel mainAndQueuePanel = new JPanel(new BorderLayout());
        mainAndQueuePanel.add(mainContent, BorderLayout.CENTER);
        mainAndQueuePanel.add(queueSidebar, BorderLayout.EAST);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, mainAndQueuePanel);
        splitPane.setDividerSize(0);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);

        // --- PLAYER BAR (SOUTH) ---
        JPanel playerBar = new JPanel(new BorderLayout(10, 0));
        playerBar.setBackground(Color.BLACK);
        playerBar.setPreferredSize(new Dimension(0, 90));
        playerBar.setBorder(new EmptyBorder(15, 20, 10, 20));

        JPanel songInfoPanel = new JPanel(new BorderLayout(10, 0));
        songInfoPanel.setOpaque(false);
        songInfoPanel.setPreferredSize(new Dimension(250, 0));

        JPanel textGroup = new JPanel(new GridLayout(2, 1));
        textGroup.setOpaque(false);
        currentSongTitleLabel = new JLabel(" ");
        currentSongTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        currentSongTitleLabel.setForeground(Color.WHITE);
        currentSongArtistLabel = new JLabel(" ");
        currentSongArtistLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        currentSongArtistLabel.setForeground(new Color(179, 179, 179));
        textGroup.add(currentSongTitleLabel);
        textGroup.add(currentSongArtistLabel);
        songInfoPanel.add(textGroup, BorderLayout.CENTER);

        likeBtn = createIconButton(new HeartIcon(false));
        likeBtn.addActionListener(e -> toggleLikeCurrentSong());
        songInfoPanel.add(likeBtn, BorderLayout.EAST);

        playerBar.add(songInfoPanel, BorderLayout.WEST);

        JPanel centerPlayerPanel = new JPanel(new BorderLayout());
        centerPlayerPanel.setOpaque(false);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        btnPanel.setOpaque(false);

        shufBtn = createIconButton(new ShuffleIcon(false));
        JButton prevBtn = createIconButton(new PrevIcon());
        playPauseBtn = createIconButton(new CirclePlayIcon());
        JButton nextBtn = createIconButton(new NextIcon());
        loopBtn = createIconButton(new LoopIcon(false));

        prevBtn.addActionListener(e -> playOffsetSong(-1));
        nextBtn.addActionListener(e -> playNextFromQueue());
        playPauseBtn.addActionListener(e -> togglePlayPause());
        shufBtn.addActionListener(e -> {
            isShuffle = !isShuffle;
            shufBtn.setIcon(new ShuffleIcon(isShuffle));
            updateQueue();
        });
        loopBtn.addActionListener(e -> {
            if (authService.getCurrentUser().getRole() == Role.VISITOR) {
                JOptionPane.showMessageDialog(this, "Inscrivez-vous gratuitement pour activer la lecture en boucle !", "Mode Visiteur", JOptionPane.WARNING_MESSAGE);
                return;
            }
            isLoop = !isLoop;
            loopBtn.setIcon(new LoopIcon(isLoop));
            audioService.setLoopPosition(isLoop);
        });

        btnPanel.add(shufBtn);
        btnPanel.add(prevBtn);
        btnPanel.add(playPauseBtn);
        btnPanel.add(nextBtn);
        btnPanel.add(loopBtn);
        centerPlayerPanel.add(btnPanel, BorderLayout.NORTH);

        JPanel sliderPanel = new JPanel(new BorderLayout(10, 0));
        sliderPanel.setBorder(new EmptyBorder(5, 0, 0, 0));
        sliderPanel.setOpaque(false);
        currentTimeLbl = createTimeLabel();
        totalTimeLbl = createTimeLabel();
        progressSlider = new JSlider(0, 1000, 0);
        progressSlider.setOpaque(false);
        progressSlider.setUI(new SpotifySliderUI(progressSlider));
        sliderPanel.add(currentTimeLbl, BorderLayout.WEST);
        sliderPanel.add(progressSlider, BorderLayout.CENTER);
        sliderPanel.add(totalTimeLbl, BorderLayout.EAST);
        centerPlayerPanel.add(sliderPanel, BorderLayout.CENTER);
        playerBar.add(centerPlayerPanel, BorderLayout.CENTER);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10)); // Zero hgap to control explicitly
        rightBar.setOpaque(false);
        rightBar.setPreferredSize(new Dimension(280, 0));

        JButton queueBtn = createIconButton(new QueueIcon());
        queueBtn.addActionListener(e -> {
            if (!authService.isAuthenticated()) {
                showStyledMessage("Mode Visiteur", "Inscrivez-vous gratuitement pour voir la liste d'attente !", false);
                return;
            }
            boolean visible = !queueSidebar.isVisible();
            queueSidebar.setVisible(visible);
            if (visible)
                updateQueue();
        });
        rightBar.add(queueBtn);

        rightBar.add(Box.createRigidArea(new Dimension(10, 0)));

        JButton dotsBtn = createIconButton(new DotsIcon());
        dotsBtn.addActionListener(e -> showDotsMenu(dotsBtn));
        rightBar.add(dotsBtn);

        rightBar.add(Box.createRigidArea(new Dimension(10, 0)));

        JLabel volIcon = new JLabel(new VolumeIcon());
        rightBar.add(volIcon);
        volSlider = new JSlider(0, 100, 50);
        volSlider.setOpaque(false);
        volSlider.setUI(new SpotifySliderUI(volSlider));
        volSlider.setPreferredSize(new Dimension(100, 20));
        volSlider.addChangeListener(e -> audioService.setVolume(volSlider.getValue()));
        rightBar.add(volSlider);

        playerBar.add(rightBar, BorderLayout.EAST);
        add(playerBar, BorderLayout.SOUTH);

        // --- LISTENERS ---
        songTable.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent me) {
                int row = songTable.rowAtPoint(me.getPoint());
                int col = songTable.columnAtPoint(me.getPoint());
                if (row >= 0 && col == 0) {
                    Rectangle rect = songTable.getCellRect(row, col, false);
                    FontMetrics fm = songTable.getFontMetrics(new Font("Arial", Font.PLAIN, 12)); // matches renderer font size
                    Song s = currentDisplayedSongs.get(row);
                    List<Artist> artists = s.getAlbum() != null ? s.getAlbum().getArtists() : new ArrayList<>();
                    if (artists.isEmpty()) artists.add(new Band("Artiste Inconnu", null));

                    int currentX = rect.x + 30; // initial offset
                    int foundIndex = -1;
                    int yStart = rect.y + rect.height / 2;

                    for (int i = 0; i < artists.size(); i++) {
                        String name = artists.get(i).getName();
                        int w = fm.stringWidth(name);
                        if (me.getY() > yStart && me.getX() >= currentX && me.getX() <= currentX + w) {
                            foundIndex = i;
                            break;
                        }
                        currentX += w;
                        if (i < artists.size() - 1) {
                            currentX += fm.stringWidth(" & ");
                        }
                    }
                    
                    if (foundIndex != -1) {
                        if (hoveredArtistRow != row || hoveredArtistIndex != foundIndex) {
                            int oldRow = hoveredArtistRow;
                            hoveredArtistRow = row;
                            hoveredArtistIndex = foundIndex;
                            if (oldRow >= 0) songTable.repaint(songTable.getCellRect(oldRow, 0, false));
                            songTable.repaint(songTable.getCellRect(row, 0, false));
                            songTable.setCursor(new Cursor(Cursor.HAND_CURSOR));
                        }
                    } else {
                        if (hoveredArtistRow != -1) {
                            int oldRow = hoveredArtistRow;
                            hoveredArtistRow = -1;
                            hoveredArtistIndex = -1;
                            songTable.repaint(songTable.getCellRect(oldRow, 0, false));
                            songTable.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                        }
                    }
                } else {
                    if (hoveredArtistRow != -1) {
                        int oldRow = hoveredArtistRow;
                        hoveredArtistRow = -1;
                        hoveredArtistIndex = -1;
                        songTable.repaint(songTable.getCellRect(oldRow, 0, false));
                        songTable.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                    }
                }
            }
        });
        
        songTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredArtistRow != -1) {
                    int oldRow = hoveredArtistRow;
                    hoveredArtistRow = -1;
                    hoveredArtistIndex = -1;
                    songTable.repaint(songTable.getCellRect(oldRow, 0, false));
                    songTable.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            }
            public void mouseClicked(MouseEvent me) {
                if (me.getClickCount() == 2)
                    playSelectedSong();
                
                if (SwingUtilities.isLeftMouseButton(me) && me.getClickCount() == 1) {
                    int row = songTable.rowAtPoint(me.getPoint());
                    int col = songTable.columnAtPoint(me.getPoint());
                    if (row >= 0 && col == 0) {
                        if (row == hoveredArtistRow && hoveredArtistIndex != -1) {
                            Song selectedSong = currentDisplayedSongs.get(row);
                            List<Artist> artists = selectedSong.getAlbum() != null ? selectedSong.getAlbum().getArtists() : new ArrayList<>();
                            if (hoveredArtistIndex < artists.size()) {
                                showArtistPage(artists.get(hoveredArtistIndex));
                            }
                            return;
                        }
                    }
                    if (row >= 0 && col == 1 && authService.isAdmin()) {
                        Song selectedSong = currentDisplayedSongs.get(row);
                        showAlbumSelectionPopup(selectedSong, me.getPoint());
                        return;
                    }
                }

                if (SwingUtilities.isRightMouseButton(me) && authService.getCurrentUser() != null
                        && authService.getCurrentUser().getRole() == Role.ADMIN) {
                    showAdminContextMenu(me);
                }
            }
        });

        // Exact Jump To click on JSlider
        progressSlider.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX();
                double percent = (double) x / (double) progressSlider.getWidth();
                int value = (int) (percent * progressSlider.getMaximum());
                progressSlider.setValue(value);
                if (audioService.isPlaying() || audioService.isPaused()) {
                    long total = audioService.getDuration();
                    long newPos = (long) (((double) progressSlider.getValue() / 1000.0) * total);
                    audioService.setPosition(newPos);
                }
            }
        });

        javax.swing.event.ListSelectionListener listListener = e -> {
            if (!e.getValueIsAdjusting()) {
                JList<Playlist> list = (JList<Playlist>) e.getSource();
                if (list.getSelectedValue() != null) {
                    if (list == adminPlaylistsList)
                        myPlaylistsList.clearSelection();
                    if (list == myPlaylistsList)
                        adminPlaylistsList.clearSelection();
                    loadPlaylist(list.getSelectedValue().getName());
                }
            }
        };
        adminPlaylistsList.addListSelectionListener(listListener);
        myPlaylistsList.addListSelectionListener(listListener);

        new Timer(500, e -> {
            if (audioService.isPlaying() || audioService.isPaused()) {
                long current = audioService.getPosition();
                long total = audioService.getDuration();
                if (total > 0 && !progressSlider.getValueIsAdjusting()) {
                    long visualPos = isLoop ? (current % total) : current;
                    progressSlider.setValue((int) (((double) visualPos / total) * 1000));
                    currentTimeLbl.setText(formatMicro(visualPos));
                    totalTimeLbl.setText(formatMicro(total));

                    if (current >= total - 500000 && !isLoop && audioService.isPlaying()) {
                        playNextFromQueue();
                    }
                }
            }
        }).start();

        setupDragAndDrop();
    }

    private void playSpecificSong(Song song) {
        if (song == null)
            return;
        
        User currentUser = authService.getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.VISITOR && currentUser.getTotalPlayCount() >= 5) {
            JOptionPane.showMessageDialog(this, 
                "<html><center>Limite d'écoute atteinte (5 titres).<br><b>Créez un compte gratuitement</b> pour continuer l'expérience !</center></html>",
                "Limite Visiteur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        currentSong = song;
        // Increment Stats
        song.setPlayCount(song.getPlayCount() + 1);
        if (authService.isAuthenticated()) {
            User u = authService.getCurrentUser();
            u.setTotalPlayCount(u.getTotalPlayCount() + 1);
        }
        catalogService.updateSong(song);

        String artist = (song.getAlbum() != null && song.getAlbum().getArtists() != null && !song.getAlbum().getArtists().isEmpty())
                ? song.getAlbum().getArtists().stream().map(Artist::getName).collect(java.util.stream.Collectors.joining(" & "))
                : "Artiste Inconnu";
        try {
            audioService.play(song.getFilePath(), song.getTitle(), artist);
            currentSongTitleLabel.setText(song.getTitle());
            currentSongArtistLabel.setText(artist);
            playPauseBtn.setIcon(new CirclePauseIcon());
            checkLikeState();
            audioService.setVolume(volSlider.getValue());
            updateQueue();
            songTable.repaint();
        } catch (Exception ex) {
        }
    }

    private void playNextFromQueue() {
        if (!queueModel.isEmpty()) {
            Song next = queueModel.getElementAt(0);
            queueModel.remove(0);
            playSpecificSong(next);
        } else {
            playOffsetSong(1); // Fallback to table if queue empty
        }
    }

    private void setupDragAndDrop() {
        TransferHandler handler = new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor) &&
                        authService.isAuthenticated() &&
                        authService.getCurrentUser().getRole() == Role.ADMIN;
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support))
                    return false;
                try {
                    List<File> files = (List<File>) support.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    for (File file : files) {
                        if (file.getName().toLowerCase().endsWith(".wav")) {
                            AudioInputStream ais = AudioSystem.getAudioInputStream(file);
                            int duration = (int) Math
                                    .round((ais.getFrameLength() + 0.0) / ais.getFormat().getFrameRate());
                            catalogService.addSong(new Song(file.getName().replace(".wav", ""), duration, Genre.OTHER,
                                    null, file.getAbsolutePath()));
                        }
                    }
                    showCatalog();
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        };
        this.setTransferHandler(handler);
        songTable.setTransferHandler(handler);
        adminDropHintArea.setTransferHandler(handler);
    }

    private void updateQueue() {
        queueModel.clear();
        if (currentSong == null || !authService.isAuthenticated()) {
            return; // Empty for everyone if no song, or guest blocked
        }

        int currentIndex = -1;
        for (int i = 0; i < currentDisplayedSongs.size(); i++) {
            if (currentDisplayedSongs.get(i).getTitle().equals(currentSong.getTitle())) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex != -1 && !isShuffle) {
            for (int i = 1; i <= 4; i++) {
                int nextIdx = (currentIndex + i) % currentDisplayedSongs.size();
                queueModel.addElement(currentDisplayedSongs.get(nextIdx));
            }
        } else {
            List<Song> pool = new java.util.ArrayList<>(currentDisplayedSongs);
            if (currentSong != null)
                pool.removeIf(s -> s.getTitle().equals(currentSong.getTitle()));
            java.util.Collections.shuffle(pool);
            for (int i = 0; i < Math.min(4, pool.size()); i++)
                queueModel.addElement(pool.get(i));
        }
    }

    private void addWavViaDialog() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            if (file.getName().toLowerCase().endsWith(".wav")) {
                try {
                    String originalName = file.getName().replace(".wav", "");
                    String artistName = "Artiste Inconnu";
                    String songTitle = originalName;

                    if (originalName.contains(" - ")) {
                        String[] parts = originalName.split(" - ", 2);
                        artistName = parts[0].trim();
                        songTitle = parts[1].trim();
                    }

                    AudioInputStream ais = AudioSystem.getAudioInputStream(file);
                    int duration = (int) Math.round((ais.getFrameLength() + 0.0) / ais.getFormat().getFrameRate());

                    List<Artist> parsedArtists = parseArtists(artistName);
                    Album albumObj = new Album("Single", 2024, parsedArtists);

                    catalogService
                            .addSong(new Song(songTitle, duration, Genre.OTHER, albumObj, file.getAbsolutePath()));
                    showCatalog();
                } catch (Exception ex) {
                }
            }
        }
    }

    public void clear() {
        if (queueSidebar != null)
            queueSidebar.setVisible(false);
        queueModel.clear();
        tableModel.setRowCount(0);
        audioService.stop();
        currentSong = null; // Fix green title persistence
        currentSongTitleLabel.setText(" ");
        currentSongArtistLabel.setText(" ");
        currentTimeLbl.setText("0:00");
        totalTimeLbl.setText("0:00");
        progressSlider.setValue(0);
        playPauseBtn.setIcon(new CirclePlayIcon());
        isHeartActive = false;
        likeBtn.setIcon(new HeartIcon(false));
    }

    public void refresh() {
        adminPlaylistsModel.clear();
        myPlaylistsModel.clear();

        if (authService.isAuthenticated()) {
            adminDropHintArea.setVisible(authService.getCurrentUser().getRole() == Role.ADMIN);

            if (authService.getCurrentUser() instanceof StandardUser) {
                StandardUser su = (StandardUser) authService.getCurrentUser();
                if (su.getPlaylists().stream().noneMatch(p -> p.getName().equals("Liked Songs"))) {
                    playlistService.createPlaylist("Liked Songs", PlaylistVisibility.PRIVATE, su);
                }
            }

            List<User> users = storeOrWait();
            for (User u : users) {
                if (u instanceof StandardUser) {
                    StandardUser su = (StandardUser) u;
                    if (su.getRole() == Role.ADMIN) {
                        su.getPlaylists().forEach(p -> {
                            if (!p.getName().equals("Liked Songs"))
                                adminPlaylistsModel.addElement(p);
                        });
                    }
                    if (su.getId().equals(authService.getCurrentUser().getId())) {
                        su.getPlaylists().forEach(p -> {
                            if (su.getRole() == Role.ADMIN) {
                                if (p.getName().equals("Liked Songs"))
                                    myPlaylistsModel.addElement(p);
                            } else {
                                myPlaylistsModel.addElement(p);
                            }
                        });
                    }
                }
            }
        } else {
            adminDropHintArea.setVisible(false);
        }
        
        if (currentlyViewingArtist != null) {
            showArtistPage(currentlyViewingArtist);
        } else if (currentlyViewingPlaylist != null) {
            loadPlaylist(currentlyViewingPlaylist.getName());
        } else if (!searchField.getText().equals(" Que souhaitez-vous écouter ?") && !searchField.getText().trim().isEmpty()) {
            searchSong(searchField.getText().trim());
        } else {
            showCatalog();
        }
    }

    private List<User> storeOrWait() {
        try {
            java.lang.reflect.Field f = authService.getClass().getDeclaredField("userDao");
            f.setAccessible(true);
            com.musicapp.dao.Dao<User, ?> dao = (com.musicapp.dao.Dao<User, ?>) f.get(authService);
            return dao.findAll();
        } catch (Exception e) {
            return java.util.Collections.emptyList();
        }
    }

    private void showCatalog() {
        currentlyViewingArtist = null;
        currentlyViewingPlaylist = null;
        headerPanel.setBackground(new Color(18, 18, 18));
        headerTypeLabel.setText("");
        headerTitleLabel.setText("JAVAzic");
        headerSubtitleLabel.setText("");
        headerDescriptionLabel.setText("");
        if (bigPlayBtn != null)
            bigPlayBtn.setVisible(false);
        if (playOptionsBtn != null)
            playOptionsBtn.setVisible(false);
        
        if (backBtn != null)
            backBtn.setVisible(false);

        if (artistAlbumsShelf != null)
            artistAlbumsShelf.setVisible(false);

        JPanel cardPanel = (JPanel) officialPlaylistsShelf.getComponent(1);
        cardPanel.removeAll();
        officialPlaylistsShelf.setVisible(true);
        for (int i = 0; i < adminPlaylistsModel.size(); i++) {
            Playlist p = adminPlaylistsModel.get(i);
            JButton pBtn = createPlaylistCard(p);
            cardPanel.add(pBtn);
        }

        adminPlaylistsList.clearSelection();
        myPlaylistsList.clearSelection();
        refreshTable(catalogService.getAllSongs());
        officialPlaylistsShelf.revalidate();
        officialPlaylistsShelf.repaint();
    }

    private JButton createPlaylistCard(Playlist p) {
        JButton btn = new JButton(p.getName());
        btn.setPreferredSize(new Dimension(150, 180));
        btn.setBackground(new Color(40, 40, 40));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setIcon(new BigAlbumIcon(p.getName())); 
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.addActionListener(e -> {
            loadPlaylist(p.getName());
            officialPlaylistsShelf.setVisible(false);
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(50, 50, 50));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(40, 40, 40));
            }
        });
        return btn;
    }

    private JButton createAlbumCard(Album album) {
        JButton btn = new JButton(album.getTitle() + " (" + album.getReleaseYear() + ")");
        btn.setPreferredSize(new Dimension(150, 180));
        btn.setBackground(new Color(40, 40, 40));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btn.setIcon(new BigAlbumIcon(album.getTitle())); 
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.addActionListener(e -> {
            showAlbumPage(album);
        });

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(50, 50, 50));
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(40, 40, 40));
            }
        });
        return btn;
    }

    private void searchSong(String query) {
        if (query != null && !query.trim().isEmpty()) {
            currentlyViewingArtist = null;
            currentlyViewingPlaylist = null;
            officialPlaylistsShelf.setVisible(false);
            headerPanel.setBackground(new Color(18, 18, 18));
            headerTypeLabel.setText("");
            headerTitleLabel.setText("Résultats");
            headerSubtitleLabel.setText("");
            refreshTable(catalogService.searchSongsByTitle(query));
        }
    }

    private void loadPlaylist(String playlistName) {
        currentlyViewingArtist = null;
        officialPlaylistsShelf.setVisible(false);
        if (backBtn != null) {
            backBtn.setVisible(true);
            for (ActionListener al : backBtn.getActionListeners()) backBtn.removeActionListener(al);
            backBtn.addActionListener(e -> showCatalog());
        }
        if (authService.getCurrentUser() instanceof StandardUser) {
            StandardUser currentAuth = (StandardUser) authService.getCurrentUser();
            for (Playlist p : currentAuth.getPlaylists()) {
                if (p.getName().equals(playlistName)) {
                    currentlyViewingPlaylist = p;
                    headerPanel.setBackground(getPlaylistColor(playlistName));
                    headerTypeLabel.setText("Playlist");
                    headerTitleLabel.setText(playlistName);
                    headerSubtitleLabel.setText(currentAuth.getUsername() + " • " + p.getSongs().size() + " morceaux");
                    headerDescriptionLabel.setText("");
                    bigPlayBtn.setVisible(true);
                    if (playOptionsBtn != null) playOptionsBtn.setVisible(true);
                    refreshTable(p.getSongs());
                    return;
                }
            }
        }

        List<User> users = storeOrWait();
        for (User u : users) {
            if (u instanceof StandardUser && u.getRole() == Role.ADMIN) {
                StandardUser su = (StandardUser) u;
                for (Playlist p : su.getPlaylists()) {
                    if (p.getName().equals(playlistName)) {
                        currentlyViewingPlaylist = p;
                        headerPanel.setBackground(getPlaylistColor(playlistName));
                        headerTypeLabel.setText("Playlist Publique Officielle");
                        headerTitleLabel.setText(playlistName);
                        String creator = (authService.isAuthenticated()
                                && authService.getCurrentUser().getRole() == Role.ADMIN) ? "admin" : "JAVAzic";
                        headerSubtitleLabel.setText(creator + " • " + p.getSongs().size() + " morceaux");
                        headerDescriptionLabel.setText("");
                        bigPlayBtn.setVisible(true);
                        if (playOptionsBtn != null) playOptionsBtn.setVisible(true);
                        refreshTable(p.getSongs());
                        return;
                    }
                }
            }
        }
    }

    private void showArtistPage(Artist artist) {
        currentlyViewingPlaylist = null;
        currentlyViewingArtist = artist;
        headerPanel.setBackground(new Color(18, 18, 18));
        headerTypeLabel.setText("ARTISTE");
        headerTitleLabel.setText(artist.getName());
        List<Song> artistSongs = catalogService.getAllSongs().stream()
                .filter(s -> s.getAlbum() != null && s.getAlbum().getArtists() != null
                        && s.getAlbum().getArtists().stream().anyMatch(a -> a.getName().equals(artist.getName())))
                .collect(java.util.stream.Collectors.toList());
        headerSubtitleLabel.setText(artistSongs.size() + " morceaux");
        
        // Reposition description above subtitle (if not already there in layout)
        // In the existing UI, these were added to a verticalBox or similar.
        // Let's check how the header is built.
        
        headerDescriptionLabel.setText(artist.getDescription());
        
        if (bigPlayBtn != null)
            bigPlayBtn.setVisible(false);
        if (playOptionsBtn != null) {
            playOptionsBtn.setVisible(authService.isAuthenticated() && authService.getCurrentUser().getRole() == Role.ADMIN);
            // Re-bind to showArtistOptions if needed
            for (java.awt.event.ActionListener al : playOptionsBtn.getActionListeners()) playOptionsBtn.removeActionListener(al);
            playOptionsBtn.addActionListener(e -> showArtistOptions(playOptionsBtn, artist));
        }

        if (backBtn != null)
            backBtn.setVisible(false);
        
        officialPlaylistsShelf.setVisible(false);
        
        // Populer artistAlbumsShelf
        JPanel albumCardPanel = (JPanel) artistAlbumsShelf.getComponent(1);
        albumCardPanel.removeAll();
        List<Album> albums = catalogService.getAllAlbums().stream()
            .filter(alb -> alb.getArtists() != null && alb.getArtists().stream().anyMatch(a -> a.getName().equals(artist.getName())))
            .collect(java.util.stream.Collectors.toList());
        
        for (Album alb : albums) {
            albumCardPanel.add(createAlbumCard(alb));
        }
        artistAlbumsShelf.setVisible(!albums.isEmpty());
        
        adminPlaylistsList.clearSelection();
        myPlaylistsList.clearSelection();
        refreshTable(artistSongs);
    }

    private void showAlbumPage(Album album) {
        headerPanel.setBackground(new Color(18, 18, 18));
        headerTypeLabel.setText("ALBUM");
        headerTitleLabel.setText(album.getTitle());
        String artistNames = album.getArtists() != null ? 
            album.getArtists().stream().map(Artist::getName).collect(java.util.stream.Collectors.joining(" & ")) : "Artiste Inconnu";
        headerSubtitleLabel.setText(artistNames + " • " + album.getReleaseYear());
        headerDescriptionLabel.setText("");
        
        if (playOptionsBtn != null) playOptionsBtn.setVisible(false);
        if (bigPlayBtn != null) bigPlayBtn.setVisible(true);
        
        if (backBtn != null) {
            backBtn.setVisible(true);
            for (ActionListener al : backBtn.getActionListeners()) backBtn.removeActionListener(al);
            backBtn.addActionListener(e -> {
                if (currentlyViewingArtist != null) showArtistPage(currentlyViewingArtist);
                else showCatalog();
            });
        }
        
        if (artistAlbumsShelf != null) artistAlbumsShelf.setVisible(false);
        officialPlaylistsShelf.setVisible(false);
        
        List<Song> albumSongs = catalogService.getAllSongs().stream()
            .filter(s -> s.getAlbum() != null && s.getAlbum().getTitle().equals(album.getTitle()))
            .collect(java.util.stream.Collectors.toList());
        refreshTable(albumSongs);
    }

    private void showArtistOptions(Component invoker, Artist artist) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(40, 40, 40));
        JMenuItem addAlbumItem = createStyledMenuItem("💿 Ajouter un album");
        addAlbumItem.addActionListener(e -> showAddAlbumDialog(artist));
        menu.add(addAlbumItem);
        menu.show(invoker, 0, invoker.getHeight());
    }

    private void showAlbumSelectionPopup(Song song, Point p) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(40, 40, 40));
        
        List<Album> allAlbums = catalogService.getAllAlbums();
        List<Artist> songArtists = song.getAlbum() != null ? song.getAlbum().getArtists() : new ArrayList<>();
        
        List<Album> relevantAlbums = allAlbums.stream()
            .filter(alb -> alb.getArtists() != null && alb.getArtists().stream()
                .anyMatch(a -> songArtists.stream().anyMatch(sa -> sa.getName().equals(a.getName()))))
            .collect(java.util.stream.Collectors.toList());
            
        for (Album alb : relevantAlbums) {
            JMenuItem item = createStyledMenuItem(alb.getTitle());
            item.addActionListener(e -> {
                song.setAlbum(alb);
                catalogService.updateSong(song);
                refresh();
            });
            menu.add(item);
        }
        
        if (relevantAlbums.isEmpty()) {
            JMenuItem none = createStyledMenuItem("(Aucun album trouvé)");
            none.setEnabled(false);
            menu.add(none);
        }
        
        menu.show(songTable, p.x, p.y);
    }

    private void showAddAlbumDialog(Artist artist) {
        JTextField titleField = new JTextField();
        JTextField yearField = new JTextField("2024");
        Object[] message = {
            "Titre de l'album:", titleField,
            "Année de sortie:", yearField
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Nouvel Album pour " + artist.getName(), JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String title = titleField.getText().trim();
                int year = Integer.parseInt(yearField.getText().trim());
                if (!title.isEmpty()) {
                    List<Artist> artists = new ArrayList<>();
                    artists.add(artist);
                    Album newAlbum = new Album(title, year, artists);
                    // Add to data store
                    catalogService.addAlbum(newAlbum);
                    JOptionPane.showMessageDialog(this, "Album '" + title + "' ajouté !");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur dans l'année.");
            }
        }
    }

    private void showAdminContextMenu(MouseEvent e) {
        int row = songTable.rowAtPoint(e.getPoint());
        if (row >= 0 && row < songTable.getRowCount()) {
            songTable.setRowSelectionInterval(row, row);
            JPopupMenu popup = new JPopupMenu();
            popup.setBackground(new Color(40, 40, 40));

            JMenuItem editItem = createStyledMenuItem("Modifier Artiste - Titre");
            editItem.addActionListener(event -> {
                Song song = currentDisplayedSongs.get(row);
                List<Artist> artists = song.getAlbum() != null ? song.getAlbum().getArtists() : new ArrayList<>();
                String currentArt = artists.isEmpty() ? "Artiste Inconnu" : artists.stream().map(Artist::getName).collect(java.util.stream.Collectors.joining(" & "));
                String currentTitle = song.getTitle();
                
                String initialValue = currentArt + " - " + currentTitle;
                
                String input = JOptionPane.showInputDialog(this, "Format (Artiste - Titre) :", initialValue);
                if (input != null && input.contains(" - ")) {
                    String[] parts = input.split(" - ", 2);
                    String newArt = parts[0].trim();
                    String newTitle = parts[1].trim();
                    
                    song.setTitle(newTitle);
                    List<Artist> parsedArtists = parseArtists(newArt);
                    if (song.getAlbum() == null) {
                        song.setAlbum(new Album("Single", 2024, parsedArtists));
                    } else {
                        song.getAlbum().setArtists(parsedArtists);
                    }
                    catalogService.updateSong(song);
                    refresh();
                } else if (input != null && !input.trim().isEmpty()) {
                    song.setTitle(input.trim());
                    catalogService.updateSong(song);
                    refresh();
                }
            });

            JMenuItem deleteItem = createStyledMenuItem("Supprimer ce titre");
            deleteItem.addActionListener(event -> {
                Song song = currentDisplayedSongs.get(row);
                if (JOptionPane.showConfirmDialog(this,
                        "Supprimer '" + song.getTitle() + "' ?") == JOptionPane.YES_OPTION) {
                    catalogService.removeSong(song);
                    refresh();
                }
            });

            JMenuItem addItem = createStyledMenuItem("Ajouter à la playlist");
            addItem.addActionListener(event -> {
                Song song = currentDisplayedSongs.get(row);
                showAddSongToPlaylistDialog(song);
            });

            popup.add(editItem);
            popup.add(addItem);
            popup.add(deleteItem);
            popup.show(songTable, e.getX(), e.getY());
        }

    }

    private void refreshTable(List<Song> songs) {
        boolean isArtistView = (currentlyViewingArtist != null);
        if (isArtistView) {
            songTable.getColumnModel().getColumn(3).setMinWidth(100);
            songTable.getColumnModel().getColumn(3).setMaxWidth(300);
            songTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        } else {
            songTable.getColumnModel().getColumn(3).setMinWidth(0);
            songTable.getColumnModel().getColumn(3).setMaxWidth(0);
            songTable.getColumnModel().getColumn(3).setPreferredWidth(0);
        }
        
        tableModel.setRowCount(0);
        currentDisplayedSongs.clear();
        for (Song s : songs) {
            String titleVal = s.getTitle();
            String artistName = "Artiste Inconnu";
            if (s.getAlbum() != null && s.getAlbum().getArtists() != null && !s.getAlbum().getArtists().isEmpty()) {
                artistName = s.getAlbum().getArtists().stream().map(Artist::getName).collect(java.util.stream.Collectors.joining(" & "));
            }

            // Automatic split if the title still contains " - "
            if (titleVal.contains(" - ")) {
                String[] parts = titleVal.split(" - ", 2);
                artistName = parts[0].trim();
                titleVal = parts[1].trim();

                // Persist the change to DB
                s.setTitle(titleVal);
                List<Artist> parsedArtists = parseArtists(artistName);
                if (s.getAlbum() == null) {
                    s.setAlbum(new Album("Single", 2024, parsedArtists));
                } else {
                    s.getAlbum().setArtists(parsedArtists);
                }
                catalogService.updateSong(s);
                // Also update local artistName to reflects split for the row display
                artistName = parsedArtists.stream().map(Artist::getName).collect(java.util.stream.Collectors.joining(" & "));
            }

            currentDisplayedSongs.add(s);
            String time = formatMicro((long) s.getDurationInSeconds() * 1000000L);
            String albumName = (s.getAlbum() != null) ? s.getAlbum().getTitle() : "Single";
            long playCount = s.getPlayCount();
            // Important: store "Artist - Title" so the inline JTable editor shows both
            tableModel.addRow(new Object[] { artistName + " - " + titleVal, albumName, "Aujourd'hui", playCount, time });
        }
    }

    private void togglePlayPause() {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this, "Inscrivez-vous gratuitement pour utiliser le lecteur !",
                    "Mode Visiteur", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (audioService.isPlaying()) {
            audioService.pause();
            playPauseBtn.setIcon(new CirclePlayIcon());
        } else if (audioService.isPaused()) {
            audioService.resume();
            playPauseBtn.setIcon(new CirclePauseIcon());
        } else {
            playSelectedSong();
        }
    }

    private void playOffsetSong(int offset) {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this, "Inscrivez-vous gratuitement pour utiliser le lecteur !",
                    "Mode Visiteur", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (songTable.getRowCount() == 0)
            return;

        int selectedRow = songTable.getSelectedRow();
        int targetRow;

        if (isShuffle && offset > 0) {
            targetRow = new java.util.Random().nextInt(songTable.getRowCount());
        } else {
            targetRow = selectedRow + offset;
        }

        if (targetRow >= songTable.getRowCount() || targetRow < 0) {
            // End of list reached or beginning (prev on 0)
            if (offset > 0) {
                // Play random from ENTIRE catalog (Autoplay)
                List<Song> all = catalogService.getAllSongs();
                if (!all.isEmpty()) {
                    Song randomSong = all.get(new java.util.Random().nextInt(all.size()));
                    playSpecificSong(randomSong);
                    return;
                }
                targetRow = 0;
            } else {
                targetRow = songTable.getRowCount() - 1;
            }
        }

        songTable.setRowSelectionInterval(targetRow, targetRow);
        playSelectedSong();
    }

    private void playSelectedSong() {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this, "Inscrivez-vous gratuitement pour écouter de la musique !",
                    "Mode Visiteur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = songTable.getSelectedRow();
        if (selectedRow == -1 && tableModel.getRowCount() > 0) {
            selectedRow = 0;
            songTable.setRowSelectionInterval(0, 0);
        } else if (selectedRow == -1)
            return;

        Song songToPlay = (selectedRow < currentDisplayedSongs.size()) ? currentDisplayedSongs.get(selectedRow) : null;
        if (songToPlay != null) {
            playSpecificSong(songToPlay);
        }
    }

    private void checkLikeState() {
        if (!(authService.getCurrentUser() instanceof StandardUser))
            return;
        StandardUser su = (StandardUser) authService.getCurrentUser();
        Playlist likedList = su.getPlaylists().stream().filter(p -> p.getName().equals("Liked Songs")).findFirst()
                .orElse(null);
        if (likedList != null) {
            isHeartActive = likedList.getSongs().stream()
                    .anyMatch(s -> s.getTitle().equals(currentSongTitleLabel.getText()));
            likeBtn.setIcon(new HeartIcon(isHeartActive));
        }
    }

    private void toggleLikeCurrentSong() {
        if (!authService.isAuthenticated()) {
            JOptionPane.showMessageDialog(this, "Inscrivez-vous gratuitement pour liker vos titres préférés !",
                    "Mode Visiteur", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!(authService.getCurrentUser() instanceof StandardUser) || currentSongTitleLabel.getText().equals(" "))
            return;
        StandardUser su = (StandardUser) authService.getCurrentUser();
        Playlist likedList = su.getPlaylists().stream().filter(p -> p.getName().equals("Liked Songs")).findFirst()
                .orElse(null);
        if (likedList == null)
            return;

        String title = currentSongTitleLabel.getText();
        Song s = catalogService.getAllSongs().stream().filter(x -> x.getTitle().equals(title)).findFirst().orElse(null);
        if (s == null)
            return;

        if (isHeartActive) {
            likedList.getSongs().removeIf(x -> x.getTitle().equals(title));
            isHeartActive = false;
        } else {
            likedList.getSongs().add(s);
            isHeartActive = true;
        }
        likeBtn.setIcon(new HeartIcon(isHeartActive));

        try {
            Class<?> dsClass = Class.forName("com.musicapp.dao.memory.DataStore");
            Object ds = dsClass.getMethod("getInstance").invoke(null);
            dsClass.getMethod("saveData").invoke(ds);
        } catch (Exception e) {
        }

        if (currentlyViewingPlaylist != null && currentlyViewingPlaylist.getName().equals(likedList.getName())) {
            loadPlaylist(likedList.getName());
        }
    }

    private void showAddSongToPlaylistDialog(Song songToAdd) {
        if (!authService.isAuthenticated()) {
            showStyledMessage("Mode Visiteur", "Inscrivez-vous gratuitement pour gérer vos propres playlists !", false);
            return;
        }
        if (!(authService.getCurrentUser() instanceof StandardUser))
            return;
        StandardUser user = (StandardUser) authService.getCurrentUser();

        String[] plNames = user.getPlaylists().stream().map(Playlist::getName).toArray(String[]::new);
        if (plNames.length == 0) {
            showStyledMessage("Erreur", "Vous n'avez aucune playlist !", false);
            return;
        }

        JComboBox<String> combo = new JComboBox<>(plNames);
        combo.setBackground(new Color(40, 40, 40));
        combo.setForeground(Color.WHITE);
        combo.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(new Color(18, 18, 18));
        JLabel lbl = new JLabel("Ajouter '" + songToAdd.getTitle() + "' à :");
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Arial", Font.BOLD, 14));
        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(combo, BorderLayout.CENTER);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        int result = JOptionPane.showOptionDialog(this, pnl, "Ajouter Musique",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[] { "Ajouter", "Annuler" }, "Ajouter");

        if (result == 0) {
            String selection = (String) combo.getSelectedItem();
            Playlist pl = user.getPlaylists().stream().filter(p -> p.getName().equals(selection)).findFirst()
                    .orElse(null);
            if (pl != null) {
                if (pl.getSongs().stream().noneMatch(s -> s.getTitle().equals(songToAdd.getTitle()))) {
                    playlistService.addSongToPlaylist(pl, songToAdd, user);
                    showStyledMessage("Succès", "Ajouté avec succès !", true);
                    if (currentlyViewingPlaylist != null && currentlyViewingPlaylist.equals(pl))
                        loadPlaylist(pl.getName());
                } else {
                    showStyledMessage("Erreur", "Déjà dans la playlist !", false);
                }
            }
        }
    }

    private void addCurrentToPlaylist() {
        if (currentSongTitleLabel == null) return;
        String title = currentSongTitleLabel.getText();
        if (title == null || title.trim().isEmpty() || title.equals(" ")) {
            showStyledMessage("Erreur", "Jouez une musique d'abord !", false);
            return;
        }
        Song songToAdd = catalogService.getAllSongs().stream().filter(s -> s.getTitle().equals(title)).findFirst()
                .orElse(null);
        if (songToAdd == null)
            return;
        showAddSongToPlaylistDialog(songToAdd);
    }

    private void showStyledMessage(String title, String message, boolean success) {
        JPanel p = new JPanel(new BorderLayout(20, 0));
        p.setBackground(new Color(18, 18, 18));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel msg = new JLabel(message);
        msg.setForeground(Color.WHITE);
        msg.setFont(new Font("Arial", Font.BOLD, 16));
        p.add(msg, BorderLayout.CENTER);

        JOptionPane.showOptionDialog(this, p, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[] { "OK" }, "OK");
    }

    private void createNewPlaylistPrivate() {
        if (!(authService.getCurrentUser() instanceof StandardUser))
            return;

        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(new Color(18, 18, 18));
        JLabel lbl = new JLabel("Nom de votre playlist :");
        lbl.setForeground(Color.WHITE);
        JTextField txt = new JTextField(15);
        txt.setBackground(new Color(40, 40, 40));
        txt.setForeground(Color.WHITE);
        txt.setCaretColor(Color.WHITE);
        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(txt, BorderLayout.CENTER);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        int res = JOptionPane.showOptionDialog(this, pnl, "Nouvelle Playlist",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[] { "Créer", "Annuler" }, "Créer");

        if (res == 0 && !txt.getText().trim().isEmpty()) {
            playlistService.createPlaylist(txt.getText().trim(), PlaylistVisibility.PRIVATE,
                    (StandardUser) authService.getCurrentUser());
            refresh();
        }
    }

    private void createNewPlaylistPublicAdmin() {
        if (!(authService.getCurrentUser() instanceof StandardUser))
            return;

        JPanel pnl = new JPanel(new BorderLayout(10, 10));
        pnl.setBackground(new Color(18, 18, 18));
        JLabel lbl = new JLabel("Nom de la playlist globale :");
        lbl.setForeground(Color.WHITE);
        JTextField txt = new JTextField(15);
        txt.setBackground(new Color(40, 40, 40));
        txt.setForeground(Color.WHITE);
        txt.setCaretColor(Color.WHITE);
        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(txt, BorderLayout.CENTER);
        pnl.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        int res = JOptionPane.showOptionDialog(this, pnl, "Playlist Publique Admin",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[] { "Créer", "Annuler" }, "Créer");

        if (res == 0 && !txt.getText().trim().isEmpty()) {
            playlistService.createPlaylist(txt.getText().trim(), PlaylistVisibility.PUBLIC,
                    (StandardUser) authService.getCurrentUser());
            refresh();
        }
    }

    private String formatMicro(long micro) {
        long seconds = micro / 1_000_000;
        if (seconds <= 0)
            return "0:00";
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    // --- GENUINE VECTOR ICONS ---
    private static class CirclePlayIconGreen implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(29, 185, 84));
            g2.fillOval(x, y, 56, 56);
            g2.setColor(Color.BLACK);
            g2.fillPolygon(new int[] { x + 23, x + 39, x + 23 }, new int[] { y + 18, y + 28, y + 38 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 56;
        }

        public int getIconHeight() {
            return 56;
        }
    }

    private static class CirclePlayIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(x, y, 32, 32);
            g2.setColor(Color.BLACK);
            g2.fillPolygon(new int[] { x + 13, x + 22, x + 13 }, new int[] { y + 10, y + 16, y + 22 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 32;
        }

        public int getIconHeight() {
            return 32;
        }
    }

    private static class CirclePauseIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(x, y, 32, 32);
            g2.setColor(Color.BLACK);
            g2.fillRect(x + 11, y + 10, 3, 12);
            g2.fillRect(x + 18, y + 10, 3, 12);
            g2.dispose();
        }

        public int getIconWidth() {
            return 32;
        }

        public int getIconHeight() {
            return 32;
        }
    }

    private static class ShuffleIcon implements Icon {
        boolean active;

        ShuffleIcon(boolean active) {
            this.active = active;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(active ? new Color(29, 185, 84) : new Color(179, 179, 179));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(x + 2, y + 12, x + 7, y + 12);
            g2.drawLine(x + 7, y + 12, x + 15, y + 4);
            g2.drawLine(x + 15, y + 4, x + 18, y + 4);
            g2.fillPolygon(new int[] { x + 16, x + 20, x + 16 }, new int[] { y + 2, y + 4, y + 6 }, 3);
            g2.drawLine(x + 2, y + 4, x + 7, y + 4);
            g2.drawLine(x + 7, y + 4, x + 15, y + 12);
            g2.drawLine(x + 15, y + 12, x + 18, y + 12);
            g2.fillPolygon(new int[] { x + 16, x + 20, x + 16 }, new int[] { y + 10, y + 12, y + 14 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 22;
        }

        public int getIconHeight() {
            return 16;
        }
    }

    private static class PrevIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(179, 179, 179));
            g2.fillRect(x + 2, y + 2, 2, 12);
            g2.fillPolygon(new int[] { x + 14, x + 5, x + 14 }, new int[] { y + 2, y + 8, y + 14 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 16;
        }

        public int getIconHeight() {
            return 16;
        }
    }

    private static class NextIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(179, 179, 179));
            g2.fillPolygon(new int[] { x + 2, x + 11, x + 2 }, new int[] { y + 2, y + 8, y + 14 }, 3);
            g2.fillRect(x + 12, y + 2, 2, 12);
            g2.dispose();
        }

        public int getIconWidth() {
            return 16;
        }

        public int getIconHeight() {
            return 16;
        }
    }

    private static class LoopIcon implements Icon {
        boolean active;

        LoopIcon(boolean active) {
            this.active = active;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(active ? new Color(29, 185, 84) : new Color(179, 179, 179));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 2, y + 2, 14, 10, 6, 6);
            g2.fillPolygon(new int[] { x + 9, x + 15, x + 9 }, new int[] { y - 1, y + 2, y + 5 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 16;
        }
    }

    private static class VolumeIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRect(x + 1, y + 5, 4, 6);
            g2.fillPolygon(new int[] { x + 5, x + 10, x + 5 }, new int[] { y + 5, y + 2, y + 10 }, 3);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawArc(x + 8, y + 3, 6, 10, -60, 120);
            g2.drawArc(x + 6, y + 1, 10, 14, -60, 120);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 16;
        }
    }

    private static class LyricsIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(179, 179, 179));
            g2.fillRoundRect(x + 6, y + 1, 6, 9, 4, 4);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawArc(x + 4, y + 5, 10, 8, 180, 180);
            g2.drawLine(x + 9, y + 13, x + 9, y + 16);
            g2.drawLine(x + 6, y + 16, x + 12, y + 16);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 18;
        }
    }

    private static class QueueIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.fillRect(x + 2, y + 3, 14, 2);
            g2.fillRect(x + 2, y + 7, 14, 2);
            g2.fillRect(x + 8, y + 11, 8, 2);
            g2.fillPolygon(new int[] { x + 2, x + 6, x + 2 }, new int[] { y + 10, y + 12, y + 14 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 16;
        }
    }

    private static class HeartIcon implements Icon {
        boolean active;

        HeartIcon(boolean active) {
            this.active = active;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(active ? new Color(29, 185, 84) : new Color(179, 179, 179));
            g2.fillArc(x + 2, y + 4, 8, 8, 0, 180);
            g2.fillArc(x + 10, y + 4, 8, 8, 0, 180);
            g2.fillPolygon(new int[] { x + 2, x + 18, x + 10 }, new int[] { y + 8, y + 8, y + 16 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 20;
        }

        public int getIconHeight() {
            return 20;
        }
    }

    private static class FullscreenIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(x + 2, y + 6, x + 2, y + 2);
            g2.drawLine(x + 2, y + 2, x + 6, y + 2);
            g2.drawLine(x + 14, y + 2, x + 18, y + 2);
            g2.drawLine(x + 18, y + 2, x + 18, y + 6);
            g2.drawLine(x + 2, y + 14, x + 2, y + 18);
            g2.drawLine(x + 2, y + 18, x + 6, y + 18);
            g2.drawLine(x + 14, y + 18, x + 18, y + 18);
            g2.drawLine(x + 18, y + 14, x + 18, y + 18);
            g2.dispose();
        }

        public int getIconWidth() {
            return 20;
        }

        public int getIconHeight() {
            return 20;
        }
    }

    private static class DotsIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.fillOval(x + 3, y + 8, 4, 4);
            g2.fillOval(x + 9, y + 8, 4, 4);
            g2.fillOval(x + 15, y + 8, 4, 4);
            g2.dispose();
        }

        public int getIconWidth() {
            return 22;
        }

        public int getIconHeight() {
            return 20;
        }
    }

    private static class HomeIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillPolygon(new int[] { x + 12, x + 24, x + 0 }, new int[] { y + 2, y + 12, y + 12 }, 3);
            g2.fillRect(x + 4, y + 12, 16, 12);
            g2.dispose();
        }

        public int getIconWidth() {
            return 24;
        }

        public int getIconHeight() {
            return 24;
        }
    }

    private class ProfileCircIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(40, 40, 40));
            g2.fillOval(x, y, 32, 32);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 14));

            String letter = authService.isAuthenticated()
                    ? authService.getCurrentUser().getUsername().substring(0, 1).toUpperCase()
                    : "V";

            FontMetrics fm = g2.getFontMetrics();
            int stringWidth = fm.stringWidth(letter);
            int startX = x + ((32 - stringWidth) / 2);
            int startY = y + ((32 - fm.getHeight()) / 2) + fm.getAscent();

            g2.drawString(letter, startX, startY);
            g2.dispose();
        }

        public int getIconWidth() {
            return 32;
        }

        public int getIconHeight() {
            return 32;
        }
    }

    private static class PlusIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.fillRect(x + 6, y, 2, 14);
            g2.fillRect(x, y + 6, 14, 2);
            g2.dispose();
        }

        public int getIconWidth() {
            return 14;
        }

        public int getIconHeight() {
            return 14;
        }
    }

    private static class LogoIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(30, 215, 96));
            g2.fillOval(x, y, 28, 28);
            g2.setColor(Color.BLACK);
            // Stylized note
            g2.fillOval(x + 8, y + 15, 6, 5);
            g2.setStroke(new BasicStroke(2.0f));
            g2.drawLine(x + 13, y + 17, x + 13, y + 7);
            g2.drawLine(x + 13, y + 7, x + 18, y + 9);
            g2.dispose();
        }

        public int getIconWidth() {
            return 28;
        }

        public int getIconHeight() {
            return 28;
        }
    }

    private static class PlayViewIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.drawRoundRect(x + 2, y + 2, 14, 14, 2, 2);
            g2.fillPolygon(new int[] { x + 7, x + 12, x + 7 }, new int[] { y + 6, y + 9, y + 12 }, 3);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 18;
        }
    }

    private void showPlaylistOptions(JButton anchor) {
        if (currentlyViewingPlaylist == null)
            return;
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(40, 40, 40));

        JMenuItem delSongs = new JMenuItem("Supprimer des sons...");
        delSongs.setForeground(Color.WHITE);
        delSongs.setBackground(new Color(40, 40, 40));
        delSongs.addActionListener(e -> {
            Playlist p = currentlyViewingPlaylist;
            DefaultListModel<Song> m = new DefaultListModel<>();
            p.getSongs().forEach(m::addElement);

            JList<Song> list = new JList<>(m);
            list.setBackground(new Color(24, 24, 24));
            list.setForeground(Color.WHITE);
            list.setSelectionBackground(new Color(40, 40, 40));
            list.setSelectionForeground(Color.WHITE);
            list.setFont(new Font("Arial", Font.PLAIN, 14));
            list.setCellRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected,
                            cellHasFocus);
                    if (value instanceof Song)
                        lbl.setText("  " + ((Song) value).getTitle());
                    lbl.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                    return lbl;
                }
            });

            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));
            scroll.setPreferredSize(new Dimension(300, 400));

            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBackground(new Color(18, 18, 18));
            panel.add(scroll, BorderLayout.CENTER);
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            int result = JOptionPane.showOptionDialog(this, panel, "Gérer les titres",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                    new String[] { "Supprimer", "Annuler" }, "Supprimer");

            if (result == 0) {
                Song selected = list.getSelectedValue();
                if (selected != null) {
                    p.removeSong(selected);
                    refreshTable(p.getSongs());
                }
            }
        });

        JMenuItem delPlaylist = new JMenuItem("Supprimer la playlist");
        delPlaylist.setForeground(new Color(255, 100, 100));
        delPlaylist.setBackground(new Color(40, 40, 40));
        delPlaylist.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,
                    "Supprimer '" + currentlyViewingPlaylist.getName() + "' ?") == JOptionPane.YES_OPTION) {
                if (authService.isAuthenticated() && authService.getCurrentUser() instanceof StandardUser) {
                    StandardUser su = (StandardUser) authService.getCurrentUser();
                    su.getPlaylists().remove(currentlyViewingPlaylist);
                    showCatalog();
                    refresh();
                }
            }
        });

        menu.add(delSongs);
        menu.add(delPlaylist);
        menu.show(anchor, 0, anchor.getHeight());
    }

    private static class PlaylistOptionsIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(179, 179, 179));
            g2.fillOval(x + 5, y + 14, 4, 4);
            g2.fillOval(x + 13, y + 14, 4, 4);
            g2.fillOval(x + 21, y + 14, 4, 4);
            g2.dispose();
        }

        public int getIconWidth() {
            return 32;
        }

        public int getIconHeight() {
            return 32;
        }
    }

    private static class DeviceIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.drawRoundRect(x + 2, y + 2, 14, 10, 2, 2);
            g2.drawLine(x + 5, y + 16, x + 13, y + 16);
            g2.drawLine(x + 9, y + 12, x + 9, y + 16);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 18;
        }
    }

    private static class MiniplayerIcon implements Icon {
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(179, 179, 179));
            g2.drawRoundRect(x + 2, y + 2, 14, 14, 2, 2);
            g2.fillRect(x + 8, y + 8, 6, 6);
            g2.dispose();
        }

        public int getIconWidth() {
            return 18;
        }

        public int getIconHeight() {
            return 18;
        }
    }

    private static class SpotifySliderUI extends BasicSliderUI {
        private boolean hovered = false;
        private JSlider slider;

        public SpotifySliderUI(JSlider b) {
            super(b);
            this.slider = b;
            slider.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    slider.repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    slider.repaint();
                }
            });
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Rectangle trackBounds = trackRect;
            int trackHeight = 4;
            int trackY = trackBounds.y + (trackBounds.height - trackHeight) / 2;
            g2.setColor(new Color(83, 83, 83));
            g2.fillRoundRect(trackBounds.x, trackY, trackBounds.width, trackHeight, trackHeight, trackHeight);
            int fillRight = thumbRect.x + (thumbRect.width / 2);
            if (hovered)
                g2.setColor(new Color(29, 185, 84));
            else
                g2.setColor(Color.WHITE);
            g2.fillRoundRect(trackBounds.x, trackY, fillRight - trackBounds.x, trackHeight, trackHeight, trackHeight);
        }

        @Override
        public void paintThumb(Graphics g) {
            if (!hovered)
                return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(thumbRect.x, thumbRect.y + (thumbRect.height / 2) - 6, 12, 12);
        }

        @Override
        public void paintFocus(Graphics g) {
        }
    }

    private JLabel createTimeLabel() {
        JLabel l = new JLabel("0:00");
        l.setForeground(new Color(179, 179, 179));
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        return l;
    }

    private Color getPlaylistColor(String name) {
        if (name.equals("Liked Songs"))
            return new Color(80, 56, 160);
        float hue = (Math.abs(name.hashCode()) % 360) / 360.0f;
        return Color.getHSBColor(hue, 0.45f, 0.75f);
    }

    private JList<Playlist> createStyledList(DefaultListModel<Playlist> model) {
        JList<Playlist> list = new JList<>(model);
        list.setBackground(new Color(18, 18, 18));
        list.setForeground(new Color(179, 179, 179));
        list.setSelectionBackground(new Color(18, 18, 18)); // No gray for sidebar selection
        list.setSelectionForeground(Color.WHITE);
        list.setFont(new Font("Arial", Font.BOLD, 14));
        list.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
        list.setCellRenderer(new PlaylistCellRenderer());
        return list;
    }

    private class PlaylistCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Playlist) {
                Playlist p = (Playlist) value;
                label.setText(p.getName());
                label.setToolTipText(null);
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                label.setIcon(new ColoredSquareIcon(p.getName()));
                label.setIconTextGap(8);
            }
            return label;
        }
    }

    private static class LibraryIconToggle implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(179, 179, 179));
            g2.setStroke(new BasicStroke(2f));
            // Basic library stack icon
            g2.drawLine(x + 4, y + 6, x + 4, y + 18);
            g2.drawLine(x + 10, y + 6, x + 10, y + 18);
            g2.drawLine(x + 16, y + 6, x + 18, y + 16); // angled book
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 24;
        }

        @Override
        public int getIconHeight() {
            return 24;
        }
    }

    private class ColoredSquareIcon implements Icon {
        private String name;
        public ColoredSquareIcon(String name) { this.name = name; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getPlaylistColor(name));
            g2.fillRoundRect(x, y + 2, 16, 16, 4, 4);
            g2.dispose();
        }
        @Override public int getIconWidth() { return 20; }
        @Override public int getIconHeight() { return 24; }
    }

    private class BigAlbumIcon implements Icon {
        private String seed;
        public BigAlbumIcon(String seed) { this.seed = seed; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getPlaylistColor(seed));
            g2.fillRoundRect(x, y, 140, 140, 10, 10);
            
            // Large Music Note 🎵
            g2.setColor(new Color(255, 255, 255, 180));
            // Head
            g2.fillOval(x + 45, y + 85, 25, 20);
            // Stem
            g2.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 67, y + 95, x + 67, y + 40);
            // Flag
            g2.drawLine(x + 67, y + 40, x + 95, y + 55);
            
            g2.dispose();
        }
        @Override public int getIconWidth() { return 140; }
        @Override public int getIconHeight() { return 140; }
    }

    private JButton createIconButton(Icon icon) {
        JButton btn = new JButton(icon) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hovered) {
                    g2.setColor(new Color(255, 255, 255, 15));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.translate(getWidth() / 2.0, getHeight() / 2.0);
                    g2.scale(1.08, 1.08);
                    g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);
                }
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusable(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createSpotifyBtn(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (primary) {
            btn.setBackground(new Color(29, 185, 84));
            btn.setForeground(Color.BLACK);
        } else {
            btn.setBackground(Color.BLACK);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(new Color(114, 114, 114)));
        }
        return btn;
    }

    private void showProfileMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(new Color(40, 40, 40));
        menu.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
        JMenuItem infoItem = createStyledMenuItem(
                authService.getCurrentUser() != null ? authService.getCurrentUser().getUsername() : "Visiteur");
        infoItem.setEnabled(false);
        menu.add(infoItem);
        menu.addSeparator();
        if (authService.isAuthenticated()) {
            User u = authService.getCurrentUser();
            JMenuItem statsItem = createStyledMenuItem("📊 Mes écoutes : " + u.getTotalPlayCount());
            statsItem.setEnabled(false);
            menu.add(statsItem);
            
            if (u.getRole() == Role.ADMIN) {
                JMenuItem userMgt = createStyledMenuItem("👥 Gérer les utilisateurs");
                userMgt.addActionListener(e -> showUserManagementDialog());
                menu.add(userMgt);
            }
        }
        JMenuItem logout = createStyledMenuItem("Déconnexion");
        logout.addActionListener(e -> {
            audioService.stop();
            authService.logout();
            parent.showLogin();
        });
        menu.add(logout);
        menu.show(invoker, 0, invoker.getHeight() + 8);
    }

    private void showUserManagementDialog() {
        JDialog d = new JDialog(parent, "Gestion des utilisateurs", true);
        d.setLayout(new BorderLayout());
        d.getContentPane().setBackground(new Color(18, 18, 18));
        DefaultListModel<User> m = new DefaultListModel<>();
        authService.getAllUsers().forEach(m::addElement);
        JList<User> userList = new JList<>(m);
        userList.setBackground(new Color(30, 30, 30));
        userList.setForeground(Color.WHITE);
        userList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User) {
                    User u = (User) value;
                    lbl.setText(u.getUsername() + " (" + u.getRole() + ")");
                }
                return lbl;
            }
        });
        userList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && userList.getSelectedValue() != null) {
                    User u = userList.getSelectedValue();
                    String details = "Nom : " + u.getUsername() + "\n" +
                            "Rôle : " + u.getRole() + "\n" +
                            "ID : " + u.getId();
                    JOptionPane.showMessageDialog(d, details, "Détails utilisateur", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnPanel.setOpaque(false);
        JButton addBtn = createStyledButton("Ajouter");
        JButton delBtn = createStyledButton("Supprimer");

        addBtn.addActionListener(e -> showAddUserDialog(d, m));
        delBtn.addActionListener(e -> {
            User selected = userList.getSelectedValue();
            if (selected != null) {
                if (JOptionPane.showConfirmDialog(d,
                        "Supprimer l'utilisateur '" + selected.getUsername() + "' ?") == JOptionPane.YES_OPTION) {
                    authService.deleteUser(selected.getId());
                    m.removeElement(selected);
                }
            }
        });

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        d.add(btnPanel, BorderLayout.SOUTH);

        JScrollPane userScroll = new JScrollPane(userList);
        hideScrollBar(userScroll);
        d.add(userScroll, BorderLayout.CENTER);
        d.setSize(450, 600);
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(30, 215, 96)); // Spotify Green
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        return btn;
    }

    private void showAddUserDialog(JDialog owner, DefaultListModel<User> model) {
        JDialog d = new JDialog(owner, "Ajouter un utilisateur", true);
        d.setLayout(new GridBagLayout());
        d.getContentPane().setBackground(new Color(18, 18, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        String[] roles = { "Standard", "Admin" };
        JComboBox<String> roleCombo = new JComboBox<>(roles);

        JLabel l1 = new JLabel("Utilisateur:");
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel("Mot de passe:");
        l2.setForeground(Color.WHITE);
        JLabel l3 = new JLabel("Rôle:");
        l3.setForeground(Color.WHITE);

        gbc.gridx = 0;
        gbc.gridy = 0;
        d.add(l1, gbc);
        gbc.gridx = 1;
        d.add(userField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        d.add(l2, gbc);
        gbc.gridx = 1;
        d.add(passField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        d.add(l3, gbc);
        gbc.gridx = 1;
        d.add(roleCombo, gbc);

        JButton saveBtn = createStyledButton("Créer");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        d.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            try {
                String u = userField.getText();
                String p = new String(passField.getPassword());
                boolean isAdmin = "Admin".equals(roleCombo.getSelectedItem());
                User newUser;
                if (isAdmin)
                    newUser = authService.registerAdminUser(u, p);
                else
                    newUser = authService.registerStandardUser(u, p);
                model.addElement(newUser);
                d.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(d, "Erreur: " + ex.getMessage());
            }
        });

        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private JMenuItem createStyledMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setForeground(Color.WHITE);
        item.setBackground(new Color(40, 40, 40));
        item.setFont(new Font("Arial", Font.PLAIN, 14));
        item.setBorder(new EmptyBorder(10, 15, 10, 15));
        item.setOpaque(true);
        item.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                item.setBackground(new Color(60, 60, 60));
            }

            public void mouseExited(MouseEvent e) {
                item.setBackground(new Color(40, 40, 40));
            }
        });
        return item;
    }

    private void showDotsMenu(Component invoker) {
        menu = new JPopupMenu();
        menu.setBackground(new Color(40, 40, 40));
        menu.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60), 1));
        JMenuItem addItem = createStyledMenuItem("Ajouter à la playlist");
        addItem.addActionListener(e -> addCurrentToPlaylist());
        menu.add(addItem);
        if (authService.isAuthenticated() && authService.getCurrentUser().getRole() == Role.ADMIN) {
            JMenuItem deleteItem = createStyledMenuItem("Supprimer ce titre (Admin)");
            deleteItem.addActionListener(e -> {
                String title = currentSongTitleLabel.getText();
                catalogService.getAllSongs().stream().filter(s -> s.getTitle().equals(title)).findFirst()
                        .ifPresent(s -> {
                            if (JOptionPane.showConfirmDialog(this,
                                    "Supprimer '" + title + "' ?") == JOptionPane.YES_OPTION) {
                                catalogService.removeSong(s);
                                refresh();
                            }
                        });
            });
            menu.addSeparator();
            menu.add(deleteItem);
        }
        menu.show(invoker, 0, -menu.getPreferredSize().height);
    }

    private List<Artist> parseArtists(String artistString) {
        List<Artist> list = new ArrayList<>();
        if (artistString == null || artistString.trim().isEmpty()) {
            list.add(new Band("Artiste Inconnu", null));
            return list;
        }
        for (String p : artistString.split(" & ")) {
            list.add(new Band(p.trim(), null));
        }
        return list;
    }

    private void hideScrollBar(JScrollPane scrollPane) {
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
    }
}
