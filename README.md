# 🎵 Javazic — Lecteur musical desktop en Java

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00.svg?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Swing](https://img.shields.io/badge/UI-Java%20Swing-6DB33F.svg)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Architecture](https://img.shields.io/badge/Architecture-MVC-blue.svg)](#-architecture)
[![Audio](https://img.shields.io/badge/Audio-WAV-purple.svg)](#-lecture-audio)

## 📋 Description

**Javazic** est une application desktop de gestion et de lecture musicale développée entièrement en Java. Elle propose une interface graphique sombre inspirée des plateformes de streaming, un catalogue musical, des playlists personnalisées et un système complet de comptes avec plusieurs niveaux d'accès.

Le projet repose uniquement sur les API standards de Java : **Swing** pour l'interface, **Java Sound** pour la lecture audio et la sérialisation native pour la persistance locale des données.

**Stack :** Java, Swing, Java Sound API, architecture MVC, DAO en mémoire, sérialisation locale

![Interface de Javazic](javazic.png)

## 🎯 Features

- ✅ Interface graphique desktop moderne avec thème sombre
- ✅ Version console disponible en complément de l'interface Swing
- ✅ Inscription, connexion et navigation en mode visiteur
- ✅ Trois rôles : visiteur, utilisateur standard et administrateur
- ✅ Catalogue de titres avec recherche par nom
- ✅ Lecture de fichiers audio WAV en local
- ✅ Contrôles de lecture : lecture, pause, reprise, précédent et suivant
- ✅ Réglage du volume et navigation dans la piste
- ✅ Modes aléatoire et répétition
- ✅ Création de playlists publiques ou privées
- ✅ Ajout, suppression et lecture des titres d'une playlist
- ✅ Espace administrateur pour gérer les titres, artistes et utilisateurs
- ✅ Statistiques d'écoute par titre et par utilisateur
- ✅ Sauvegarde automatique des données dans `javazic_data.dat`

## 🏗️ Architecture

```
Javazic/
├── MusicApp/
│   └── src/com/musicapp/
│       ├── Main.java                 # Point d'entrée de la version console
│       ├── MainGui.java              # Point d'entrée de l'interface Swing
│       ├── controller/               # Authentification, catalogue, playlists, admin
│       ├── dao/
│       │   ├── Dao.java              # Contrat générique d'accès aux données
│       │   └── memory/               # DAO en mémoire et persistance DataStore
│       ├── model/
│       │   ├── entity/               # User, Song, Album, Artist, Playlist…
│       │   ├── enums/                # Rôles, genres et visibilité
│       │   ├── exception/            # Exceptions métier
│       │   └── service/              # Auth, catalogue, playlists et audio
│       ├── resources/                # Ressources graphiques
│       └── view/
│           ├── console/              # Interface en ligne de commande
│           └── gui/                  # Écrans Swing
├── Lancer-Javazic.bat                # Lanceur Windows
├── Lancer-Javazic.sh                 # Lanceur Linux/macOS
└── javazic.png                       # Aperçu de l'application
```

## 🚀 Quick Start

### Prérequis

- JDK 17 ou plus récent
- Un terminal ou un IDE Java comme IntelliJ IDEA, Eclipse ou VS Code
- Des fichiers audio au format `.wav` pour alimenter le catalogue

Aucune dépendance externe n'est nécessaire.

### Installation

```bash
git clone https://github.com/ruben-ctm/Javazic.git
cd Javazic
```

### Compiler

Sous Linux ou macOS :

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find MusicApp/src -name "*.java")
```

Sous Windows PowerShell :

```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem -Recurse MusicApp/src -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $files
```

### Lancer l'interface graphique

```bash
java -cp out com.musicapp.MainGui
```

### Lancer la version console

```bash
java -cp out com.musicapp.Main
```

### Générer un fichier JAR exécutable

```bash
jar --create --file MusicApp.jar --main-class com.musicapp.MainGui -C out .
java -jar MusicApp.jar
```

Une fois le JAR généré à la racine du projet, les scripts `Lancer-Javazic.sh` et `Lancer-Javazic.bat` peuvent également être utilisés.

## 👥 Gestion des rôles

| Rôle | Accès |
|---|---|
| Visiteur | Consultation du catalogue et écoute limitée à 5 titres |
| Utilisateur | Écoute complète, playlists personnelles, répétition et fonctionnalités avancées |
| Administrateur | Gestion du catalogue, des artistes et des comptes utilisateurs |

Au premier lancement, un compte administrateur de démonstration est automatiquement créé :

```text
Utilisateur : admin
Mot de passe : admin123
```

> Ces identifiants sont destinés à un usage local et pédagogique. Ils doivent être modifiés avant toute utilisation réelle.

## 🎧 Lecture audio

Javazic utilise `javax.sound.sampled`, inclus dans le JDK. Pour garantir la compatibilité, les morceaux ajoutés au catalogue doivent être au format **WAV**.

Lors de l'ajout d'un titre, l'administrateur renseigne le chemin local absolu du fichier audio. Le lecteur permet ensuite de :

- démarrer, suspendre et reprendre la lecture ;
- se déplacer dans un morceau ;
- ajuster le volume ;
- passer au titre précédent ou suivant ;
- activer la répétition ou la lecture aléatoire.

## 💾 Persistance des données

Les utilisateurs, artistes, albums et morceaux sont conservés dans un `DataStore` en mémoire, puis sérialisés automatiquement dans le fichier `javazic_data.dat` à la fermeture de l'application.

Cette approche permet de faire fonctionner le projet sans serveur ni base de données externe.

## 🧩 Modèle métier

Le projet met en pratique plusieurs concepts de programmation orientée objet :

- héritage entre `User`, `StandardUser`, `Admin` et `Visitor` ;
- spécialisation des artistes avec `SoloArtist` et `Band` ;
- encapsulation de la logique métier dans des services ;
- séparation MVC entre modèles, vues et contrôleurs ;
- abstraction de l'accès aux données avec le pattern DAO ;
- gestion des droits selon le rôle de l'utilisateur.

## 📝 TODO / Roadmap

- [ ] Ajouter Maven ou Gradle pour automatiser la compilation
- [ ] Intégrer le support des formats MP3 et FLAC
- [ ] Remplacer la sérialisation locale par une base de données
- [ ] Sécuriser les mots de passe avec un hachage adapté
- [ ] Ajouter des tests unitaires
- [ ] Permettre l'import automatique d'un dossier musical
- [ ] Générer une distribution native pour Windows, macOS et Linux

## 🤝 Contributing

Projet personnel à but pédagogique. Les suggestions et contributions sont les bienvenues via les issues et pull requests.

## 👤 Auteur

**Ruben Combe-Tamain**

- GitHub : [@ruben-ctm](https://github.com/ruben-ctm)
- LinkedIn : [Ruben Combe-Tamain](https://www.linkedin.com/in/rubencombe-tamain/)

---

⭐ Star ce projet si tu le trouves utile !
