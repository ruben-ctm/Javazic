package com.musicapp;

import com.musicapp.dao.memory.*;
import com.musicapp.model.service.*;
import com.musicapp.view.gui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public class MainGui {
    public static void main(String[] args) {
        setupDarkTheme();

        DataStore store = DataStore.load("javazic_data.dat");

        UserDaoInMemory userDao = new UserDaoInMemory(store.users);
        SongDaoInMemory songDao = new SongDaoInMemory(store.songs);
        AlbumDaoInMemory albumDao = new AlbumDaoInMemory(store.albums);
        ArtistDaoInMemory artistDao = new ArtistDaoInMemory(store.artists);

        AuthService authService = new AuthService(userDao);
        CatalogService catalogService = new CatalogService(songDao, albumDao, artistDao);
        PlaylistService playlistService = new PlaylistService();
        AudioPlayerService audioService = new AudioPlayerService();

        if (store.users.stream().noneMatch(u -> u.getUsername().equals("admin"))) {
            authService.registerAdminUser("admin", "admin123");
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> DataStore.save(store, "javazic_data.dat")));

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(authService, catalogService, playlistService, audioService);
            frame.setVisible(true);
        });
    }

    private static void setupDarkTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {}

        Color bgMain = new Color(18, 18, 18);
        Color fgMain = Color.WHITE;
        
        UIManager.put("Panel.background", bgMain);
        UIManager.put("Label.foreground", fgMain);

        UIManager.put("Table.background", bgMain);
        UIManager.put("Table.foreground", fgMain);
        UIManager.put("Table.selectionBackground", new Color(42, 42, 42));
        UIManager.put("Table.selectionForeground", fgMain);
        UIManager.put("Table.gridColor", bgMain); 
        UIManager.put("Table.font", new Font("Arial", Font.PLAIN, 14));
        UIManager.put("Table.rowHeight", 55);

        UIManager.put("TableHeader.background", bgMain);
        UIManager.put("TableHeader.foreground", new Color(179, 179, 179));
        UIManager.put("TableHeader.font", new Font("Arial", Font.BOLD, 12));
        
        UIManager.put("TextField.background", new Color(40, 40, 40));
        UIManager.put("TextField.foreground", fgMain);
        UIManager.put("TextField.caretForeground", fgMain);
        
        UIManager.put("PasswordField.background", new Color(40, 40, 40));
        UIManager.put("PasswordField.foreground", fgMain);
        UIManager.put("PasswordField.caretForeground", fgMain);

        UIManager.put("ScrollBar.thumb", new Color(83, 83, 83));
        UIManager.put("ScrollBar.track", bgMain);
        
        UIManager.put("OptionPane.background", new Color(30, 30, 30));
        UIManager.put("OptionPane.messageForeground", fgMain);
        
        UIManager.put("List.background", new Color(0, 0, 0));
        UIManager.put("List.foreground", new Color(179, 179, 179));
        UIManager.put("List.selectionBackground", new Color(40, 40, 40));
        UIManager.put("List.selectionForeground", fgMain);
        UIManager.put("List.font", new Font("Arial", Font.PLAIN, 14));
    }
}
