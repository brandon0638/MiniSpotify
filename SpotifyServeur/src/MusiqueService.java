import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MusiqueService.java
 * Service côté serveur pour gérer les fichiers MP3
 * - Lister les musiques disponibles
 * - Récupérer un fichier MP3
 * Note : la lecture audio se fait côté CLIENT (streaming)
 */
public class MusiqueService {

    // Chemin relatif depuis SpotifyServeur/
    private final String musicDir;

    public MusiqueService() {
        // Compatible Windows et Linux
        String base = System.getProperty("user.dir");
        musicDir = base + File.separator + "data" + File.separator + "musiques" + File.separator;
    }

    public MusiqueService(String customDir) {
        this.musicDir = customDir;
    }

    /**
     * Retourne la liste des fichiers MP3 disponibles
     */
    public List<String> getMusicList() {
        List<String> musiques = new ArrayList<>();
        File dir = new File(musicDir);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile() && f.getName().toLowerCase().endsWith(".mp3")) {
                        musiques.add(f.getName());
                    }
                }
            }
        }
        return musiques;
    }

    /**
     * Retourne le File d'un fichier MP3 par son nom
     */
    public File getMusicFile(String fileName) {
        // Sécurité : pas de traversal
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            return null;
        }
        File f = new File(musicDir + fileName);
        return (f.exists() && f.isFile()) ? f : null;
    }

    /**
     * Retourne le chemin du dossier musiques
     */
    public String getMusicDir() {
        return musicDir;
    }
}
