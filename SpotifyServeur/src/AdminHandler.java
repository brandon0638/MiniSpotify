import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.util.*;

/**
 * AdminHandler.java
 * Gère les commandes admin dans un thread dédié.
 *
 * Commandes :
 *   LIST           → liste les MP3
 *   ADD <fichier>  → déplace depuis temp_uploads/ vers musiques/
 *   REMOVE <fichier> → supprime un MP3
 *   UPLOAD_START <fichier> <taille> → reçoit un fichier binaire depuis l'admin
 *   EXIT           → déconnexion
 */
public class AdminHandler implements Runnable {

    private final Socket adminSocket;
    private BufferedReader in;
    private PrintWriter out;
    private DataInputStream dataIn;

    private final String musicDir;
    private final String tempDir;

    public AdminHandler(Socket socket) {
        this.adminSocket = socket;
        String base = System.getProperty("user.dir");
        this.musicDir = base + File.separator + "data" + File.separator + "musiques" + File.separator;
        this.tempDir  = base + File.separator + "data" + File.separator + "temp_uploads" + File.separator;

        // Crée les dossiers si nécessaire
        new File(musicDir).mkdirs();
        new File(tempDir).mkdirs();

        try {
            in      = new BufferedReader(new InputStreamReader(adminSocket.getInputStream()));
            out     = new PrintWriter(adminSocket.getOutputStream(), true);
            dataIn  = new DataInputStream(adminSocket.getInputStream());
        } catch (IOException e) {
            System.out.println("Erreur init AdminHandler : " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            out.println("WELCOME Admin connecté ! Commandes : LIST, ADD, REMOVE, UPLOAD_START, EXIT");

            String command;
            while ((command = in.readLine()) != null) {
                System.out.println("📩 [Admin] " + adminSocket.getInetAddress() + " → " + command);

                if (command.equalsIgnoreCase("EXIT")) {
                    System.out.println("Admin déconnecté : " + adminSocket.getInetAddress());
                    break;

                } else if (command.equalsIgnoreCase("LIST")) {
                    List<String> musiques = listMusics();
                    out.println("COUNT " + musiques.size());
                    for (String m : musiques) out.println(m);

                } else if (command.startsWith("ADD ")) {
                    String fileName = command.substring(4).trim();
                    boolean ok = addMusic(fileName);
                    out.println(ok ? "OK Musique ajoutée : " + fileName : "ERROR Fichier introuvable dans temp_uploads");

                } else if (command.startsWith("REMOVE ")) {
                    String fileName = command.substring(7).trim();
                    boolean ok = removeMusic(fileName);
                    out.println(ok ? "OK Musique supprimée : " + fileName : "ERROR Fichier introuvable");

                } else if (command.startsWith("UPLOAD_START ")) {
                    // Format : UPLOAD_START <fileName> <fileSize>
                    String[] parts = command.substring(13).trim().split(" ");
                    if (parts.length == 2) {
                        String fileName = parts[0];
                        long fileSize   = Long.parseLong(parts[1]);
                        receiveFile(fileName, fileSize);
                    } else {
                        out.println("ERROR Format : UPLOAD_START <fileName> <fileSize>");
                    }

                } else {
                    out.println("ERROR Commande inconnue");
                }
            }

        } catch (IOException e) {
            System.out.println("Erreur communication Admin : " + e.getMessage());
        } finally {
            try { adminSocket.close(); } catch (IOException ignored) {}
        }
    }

    /** Liste les MP3 dans le dossier musiques */
    private List<String> listMusics() {
        List<String> list = new ArrayList<>();
        File dir = new File(musicDir);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.isFile() && f.getName().toLowerCase().endsWith(".mp3")) {
                        list.add(f.getName());
                    }
                }
            }
        }
        return list;
    }

    /** Copie un fichier de temp_uploads vers musiques */
    private boolean addMusic(String fileName) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) return false;
        File src  = new File(tempDir + fileName);
        File dest = new File(musicDir + fileName);
        if (!src.exists()) { System.out.println("⚠ Introuvable dans temp_uploads : " + fileName); return false; }
        try {
            Files.copy(src.toPath(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("✅ Admin a ajouté : " + fileName);
            return true;
        } catch (IOException e) {
            System.out.println("Erreur ajout : " + e.getMessage());
            return false;
        }
    }

    /** Supprime un MP3 */
    private boolean removeMusic(String fileName) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) return false;
        File file = new File(musicDir + fileName);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) System.out.println("✅ Admin a supprimé : " + fileName);
            return deleted;
        }
        System.out.println("⚠ Introuvable pour suppression : " + fileName);
        return false;
    }

    /**
     * Reçoit un fichier binaire directement depuis le client admin.
     * Le fichier est sauvegardé dans musiques/ directement.
     */
    private void receiveFile(String fileName, long fileSize) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            out.println("ERROR Nom de fichier invalide");
            return;
        }
        out.println("READY"); // signal au client pour commencer l'envoi
        File dest = new File(musicDir + fileName);
        try (FileOutputStream fos = new FileOutputStream(dest);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {

            byte[] buffer = new byte[8192];
            long remaining = fileSize;
            while (remaining > 0) {
                int toRead = (int) Math.min(buffer.length, remaining);
                int read   = dataIn.read(buffer, 0, toRead);
                if (read == -1) break;
                bos.write(buffer, 0, read);
                remaining -= read;
            }
            bos.flush();
            out.println("OK Fichier reçu : " + fileName);
            System.out.println("✅ Admin a uploadé : " + fileName + " (" + fileSize + " bytes)");

        } catch (IOException e) {
            out.println("ERROR " + e.getMessage());
            System.out.println("Erreur réception fichier : " + e.getMessage());
        }
    }
}
