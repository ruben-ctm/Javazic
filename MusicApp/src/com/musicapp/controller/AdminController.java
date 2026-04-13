package com.musicapp.controller;

import com.musicapp.model.entity.Artist;
import com.musicapp.model.entity.Band;
import com.musicapp.model.entity.Song;
import com.musicapp.model.enums.Genre;
import com.musicapp.model.service.CatalogService;
import com.musicapp.model.service.AuthService;
import com.musicapp.view.IView;
import java.time.LocalDate;
import java.util.List;

public class AdminController {
    private CatalogService catalogService;
    private AuthService authService;
    private IView view;

    public AdminController(CatalogService catalogService, AuthService authService, IView view) {
        this.catalogService = catalogService;
        this.authService = authService;
        this.view = view;
    }

    public void showAdminMenu() {
        boolean back = false;
        while (!back) {
            view.displayMessage("\n=== MENU ADMINISTRATEUR ===");
            view.displayMessage("1. Ajouter un titre (Song)");
            view.displayMessage("2. Supprimer un titre");
            view.displayMessage("3. Gérer les utilisateurs");
            view.displayMessage("4. Ajouter un artiste (Demo)");
            view.displayMessage("5. Retour au menu principal");
            
            int choice = view.getIntInput("Votre choix", 1, 5);
            switch (choice) {
                case 1: addSong(); break;
                case 2: deleteSong(); break;
                case 3: manageUsers(); break;
                case 4: addArtist(); break;
                case 5: back = true; break;
            }
        }
    }

    private void deleteSong() {
        List<Song> songs = catalogService.getAllSongs();
        if (songs.isEmpty()) {
            view.displayMessage("Aucun titre dans le catalogue.");
            return;
        }
        for (int i = 0; i < songs.size(); i++) {
            view.displayMessage((i + 1) + ". " + songs.get(i).getTitle());
        }
        int choice = view.getIntInput("Titre à supprimer", 1, songs.size());
        catalogService.removeSong(songs.get(choice - 1));
        view.displayMessage("Titre supprimé.");
    }

    private void manageUsers() {
        boolean back = false;
        while (!back) {
            view.displayMessage("\n--- Gestion des Utilisateurs ---");
            List<com.musicapp.model.entity.User> users = authService.getAllUsers();
            for (int i = 0; i < users.size(); i++) {
                com.musicapp.model.entity.User u = users.get(i);
                view.displayMessage((i + 1) + ". " + u.getUsername() + " [" + u.getRole() + "]");
            }
            view.displayMessage((users.size() + 1) + ". Ajouter un utilisateur");
            view.displayMessage((users.size() + 2) + ". Supprimer un utilisateur");
            view.displayMessage((users.size() + 3) + ". Retour");

            int choice = view.getIntInput("Choix", 1, users.size() + 3);
            if (choice <= users.size()) {
                com.musicapp.model.entity.User u = users.get(choice - 1);
                view.displayMessage("Détails: " + u.getUsername() + " | Role: " + u.getRole() + " | ID: " + u.getId());
            } else if (choice == users.size() + 1) {
                String name = view.getInput("Nom:");
                String pass = view.getInput("MDP:");
                int roleChoice = view.getIntInput("Role (1:Standard, 2:Admin)", 1, 2);
                if (roleChoice == 2) authService.registerAdminUser(name, pass);
                else authService.registerStandardUser(name, pass);
                view.displayMessage("Utilisateur créé.");
            } else if (choice == users.size() + 2) {
                int delChoice = view.getIntInput("Numéro de l'utilisateur à supprimer", 1, users.size());
                authService.deleteUser(users.get(delChoice - 1).getId());
                view.displayMessage("Utilisateur supprimé.");
            } else {
                back = true;
            }
        }
    }

    private void addArtist() {
        String name = view.getInput("Nom de l'artiste/groupe:");
        Artist artist = new Band(name, LocalDate.now()); 
        catalogService.addArtist(artist);
        view.displayMessage("Artiste ajouté avec succès.");
    }

    private void addSong() {
        String title = view.getInput("Titre du morceau:");
        int duration = view.getIntInput("Durée en secondes", 1, 3600);
        String filePath = view.getInput("Chemin absolu vers le fichier audio (.wav) :");
        Song song = new Song(title, duration, Genre.OTHER, null, filePath);
        catalogService.addSong(song);
        view.displayMessage("Titre ajouté avec succès.");
    }
}
