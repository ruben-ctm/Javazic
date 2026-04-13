package com.musicapp;

import com.musicapp.controller.*;
import com.musicapp.dao.memory.*;
import com.musicapp.model.service.*;
import com.musicapp.view.console.ConsoleView;

public class Main {
    public static void main(String[] args) {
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

        ConsoleView view = new ConsoleView();

        AuthController authController = new AuthController(authService, view);
        CatalogController catalogController = new CatalogController(catalogService, audioService, authService, view);
        PlaylistController playlistController = new PlaylistController(playlistService, catalogService, view);
        playlistController.setCatalogController(catalogController);
        AdminController adminController = new AdminController(catalogService, authService, view);

        MainController mainController = new MainController(
                authService, authController, catalogController, playlistController, adminController, view
        );

        mainController.start();
    }
}
