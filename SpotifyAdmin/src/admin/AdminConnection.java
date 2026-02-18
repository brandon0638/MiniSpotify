package admin;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminConnection.java
 * Gère la connexion socket entre l'interface admin et le serveur.
 * Port admin : 5001
 */
public class AdminConnection {

    private Socket socket;
    private BufferedReader textIn;
    private PrintWriter    textOut;
    private DataOutputStream dataOut;

    private final String serverIP;
    private final int    serverPort;
    private boolean      connected = false;

    public AdminConnection(String serverIP, int serverPort) {
        this.serverIP   = serverIP;
        this.serverPort = serverPort;
    }

    /** Connexion au serveur admin */
    public boolean connect() {
        try {
            socket   = new Socket(serverIP, serverPort);
            textIn   = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            textOut  = new PrintWriter(socket.getOutputStream(), true);
            dataOut  = new DataOutputStream(socket.getOutputStream());
            connected = true;
            // Lire le message de bienvenue
            String welcome = textIn.readLine();
            System.out.println("Serveur : " + welcome);
            return true;
        } catch (IOException e) {
            System.out.println("Connexion admin échouée : " + e.getMessage());
            return false;
        }
    }

    /** Déconnecte proprement */
    public void disconnect() {
        try {
            if (connected) {
                textOut.println("EXIT");
                socket.close();
                connected = false;
            }
        } catch (IOException ignored) {}
    }

    /** Récupère la liste des musiques */
    public List<String> getMusicList() throws IOException {
        textOut.println("LIST");
        String countLine = textIn.readLine(); // "COUNT N"
        int count = 0;
        if (countLine != null && countLine.startsWith("COUNT ")) {
            count = Integer.parseInt(countLine.substring(6).trim());
        }
        List<String> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String line = textIn.readLine();
            if (line != null) list.add(line);
        }
        return list;
    }

    /**
     * Envoie un fichier MP3 directement au serveur via socket.
     * @param localFile le fichier sur le PC admin
     * @param fileName  le nom à donner sur le serveur
     * @param progress  callback (0-100) pour barre de progression
     */
    public String uploadMusic(File localFile, String fileName, java.util.function.Consumer<Integer> progress) throws IOException {
        long fileSize = localFile.length();

        // Commande d'upload
        textOut.println("UPLOAD_START " + fileName + " " + fileSize);

        // Attendre READY
        String response = textIn.readLine();
        if (response == null || !response.equals("READY")) {
            return "ERROR : " + response;
        }

        // Envoyer le fichier
        try (FileInputStream fis = new FileInputStream(localFile);
             BufferedInputStream bis = new BufferedInputStream(fis)) {

            byte[] buffer  = new byte[8192];
            long   sent    = 0;
            int    read;

            while ((read = bis.read(buffer)) != -1) {
                dataOut.write(buffer, 0, read);
                sent += read;
                if (progress != null && fileSize > 0) {
                    progress.accept((int)(sent * 100 / fileSize));
                }
            }
            dataOut.flush();
        }

        // Réponse du serveur
        return textIn.readLine();
    }

    /** Supprime une musique */
    public String removeMusic(String fileName) throws IOException {
        textOut.println("REMOVE " + fileName);
        return textIn.readLine();
    }

    /** Ajoute depuis temp_uploads */
    public String addMusic(String fileName) throws IOException {
        textOut.println("ADD " + fileName);
        return textIn.readLine();
    }

    public boolean isConnected() { return connected && socket != null && !socket.isClosed(); }
}
