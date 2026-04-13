package com.musicapp.controller;

import com.musicapp.model.entity.Playlist;
import com.musicapp.model.entity.Song;
import com.musicapp.model.entity.StandardUser;
import com.musicapp.model.enums.PlaylistVisibility;
import com.musicapp.model.service.CatalogService;
import com.musicapp.model.service.PlaylistService;
import com.musicapp.view.IView;
import java.util.List;

public class PlaylistController {
    private PlaylistService playlistService;
    private CatalogService catalogService;
    private CatalogController catalogController; 
    private IView view;

    public PlaylistController(PlaylistService playlistService, CatalogService catalogService, IView view) {
        this.playlistService = playlistService;
        this.catalogService = catalogService;
        this.view = view;
    }

    public void setCatalogController(CatalogController catalogController) {
        this.catalogController = catalogController;
    }

    public void manageMyPlaylists(StandardUser user) {
        boolean back = false;
        while (!back) {
            view.displayMessage("\n--- Mes Playlists ---");
            view.displayMessage("1. Voir mes playlists");
            view.displayMessage("2. Créer une nouvelle playlist");
            view.displayMessage("3. Choisir une playlist (Lecture/Gestion)");
            view.displayMessage("4. Retour");
            
            int choice = view.getIntInput("Votre choix", 1, 4);
            switch (choice) {
                case 1: listPlaylists(user); break;
                case 2: createPlaylist(user); break;
                case 3: manageSpecificPlaylist(user); break;
                case 4: back = true; break;
            }
        }
    }

    private void listPlaylists(StandardUser user) {
        List<Playlist> playlists = user.getPlaylists();
        if (playlists.isEmpty()) {
            view.displayMessage("Vous n'avez aucune playlist.");
            return;
        }
        for (int i = 0; i < playlists.size(); i++) {
            Playlist p = playlists.get(i);
            view.displayMessage((i + 1) + ". " + p.getName() + " (" + p.getSongCount() + " titres)");
        }
    }

    private void createPlaylist(StandardUser user) {
        String name = view.getInput("Nom de la playlist:");
        int visChoice = view.getIntInput("Visibilité (1: PUBLIC, 2: PRIVATE)", 1, 2);
        PlaylistVisibility visibility = (visChoice == 1) ? PlaylistVisibility.PUBLIC : PlaylistVisibility.PRIVATE;
        playlistService.createPlaylist(name, visibility, user);
        view.displayMessage("Playlist créée !");
    }

    private void manageSpecificPlaylist(StandardUser user) {
        List<Playlist> playlists = user.getPlaylists();
        if (playlists.isEmpty()) {
            view.displayMessage("Aucune playlist.");
            return;
        }
        listPlaylists(user);
        int choice = view.getIntInput("Choisir numéro", 1, playlists.size());
        Playlist p = playlists.get(choice - 1);

        boolean back = false;
        while (!back) {
            view.displayMessage("\n--- " + p.getName() + " ---");
            view.displayMessage("1. Écouter la playlist");
            view.displayMessage("2. Voir/Gérer les titres");
            view.displayMessage("3. Supprimer cette playlist");
            view.displayMessage("4. Retour");
            
            int subChoice = view.getIntInput("Votre choix", 1, 4);
            switch (subChoice) {
                case 1: 
                    if (catalogController != null) catalogController.handleAudioPlayback(p.getSongs());
                    else view.displayError("Contrôleur audio non lié.");
                    break;
                case 2: managePlaylistSongs(p); break;
                case 3:
                    if (view.getInput("Confirmer suppression (o/n) :").equalsIgnoreCase("o")) {
                        user.getPlaylists().remove(p);
                        view.displayMessage("Playlist supprimée.");
                        back = true;
                    }
                    break;
                case 4: back = true; break;
            }
        }
    }

    private void managePlaylistSongs(Playlist p) {
        boolean back = false;
        while (!back) {
            view.displayMessage("\n--- Titres de " + p.getName() + " ---");
            List<Song> songs = p.getSongs();
            if (songs.isEmpty()) view.displayMessage("(Playlist vide)");
            else {
                for (int i = 0; i < songs.size(); i++) {
                    view.displayMessage((i + 1) + ". " + songs.get(i).getTitle());
                }
            }
            view.displayMessage("\n1. Ajouter un titre du catalogue");
            view.displayMessage("2. Supprimer un titre");
            view.displayMessage("3. Retour");

            int choice = view.getIntInput("Choix", 1, 3);
            if (choice == 1) {
                List<Song> catalog = catalogService.getAllSongs();
                for (int i = 0; i < catalog.size(); i++) {
                    view.displayMessage((i + 1) + ". " + catalog.get(i).getTitle());
                }
                int songChoice = view.getIntInput("Titre à ajouter", 1, catalog.size());
                p.addSong(catalog.get(songChoice - 1));
                view.displayMessage("Titre ajouté.");
            } else if (choice == 2) {
                if (songs.isEmpty()) view.displayMessage("Rien à supprimer.");
                else {
                    int delChoice = view.getIntInput("Titre à supprimer", 1, songs.size());
                    p.removeSong(songs.get(delChoice - 1));
                    view.displayMessage("Titre supprimé.");
                }
            } else back = true;
        }
    }
}
