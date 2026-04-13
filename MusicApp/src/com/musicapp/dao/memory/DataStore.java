package com.musicapp.dao.memory;

import com.musicapp.model.entity.*;
import java.io.*;
import java.util.List;
import java.util.ArrayList;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public List<User> users = new ArrayList<>();
    public List<Song> songs = new ArrayList<>();
    public List<Album> albums = new ArrayList<>();
    public List<Artist> artists = new ArrayList<>();

    public static void save(DataStore store, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(store);
        } catch (IOException e) {
            System.err.println("Erreur de sauvegarde de la base de donnees : " + e.getMessage());
        }
    }

    public static DataStore load(String filename) {
        File file = new File(filename);
        if (!file.exists()) return new DataStore();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (DataStore) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erreur de chargement de la base de donnees : " + e.getMessage());
            return new DataStore();
        }
    }
}
