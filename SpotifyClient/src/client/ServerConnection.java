package client;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * ServerConnection.java
 * Gère la connexion socket avec le serveur Mini Spotify.
 * Fournit des méthodes pour envoyer des commandes et recevoir des données.
 */
public class ServerConnection {

    private Socket socket;
    private BufferedReader textIn;
    private PrintWriter textOut;
    private DataInputStream dataIn;

    private String serverIP;
    private int serverPort;
    private boolean connected = false;

    public ServerConnection(String serverIP, int serverPort) {
        this.serverIP   = serverIP;
        this.serverPort = serverPort;
    }

    /** Connecte au serveur. Retourne true si succès. */
    public boolean connect() {
        try {
            socket   = new Socket(serverIP, serverPort);
            textIn   = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            textOut  = new PrintWriter(socket.getOutputStream(), true);
            dataIn   = new DataInputStream(socket.getInputStream());
            connected = true;
            System.out.println("✅ Connecté à " + serverIP + ":" + serverPort);
            return true;
        } catch (IOException e) {
            System.out.println("❌ Connexion échouée : " + e.getMessage());
            return false;
        }
    }

    /** Déconnecte proprement */
    public void disconnect() {
        try {
            if (connected) {
                sendCommand("QUIT");
                socket.close();
                connected = false;
            }
        } catch (IOException e) { /* ignoré */ }
    }

    /** Envoie une commande texte au serveur */
    public void sendCommand(String command) {
        if (textOut != null) {
            textOut.println(command);
        }
    }

    /** Lit une ligne de réponse texte */
    public String readLine() throws IOException {
        return textIn.readLine();
    }

    /** Récupère la liste des musiques depuis le serveur */
    public List<String> getMusicList() throws IOException {
        sendCommand("LIST");
        int count = Integer.parseInt(textIn.readLine().trim());
        List<String> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(textIn.readLine());
        }
        return list;
    }

    /**
     * Streame un fichier MP3 depuis le serveur.
     * Appelle onData à chaque chunk reçu pour alimenter le lecteur audio.
     * @param fileName nom du fichier
     * @param onData callback recevant les bytes
     * @return les données complètes du fichier
     */
    public byte[] streamMusic(String fileName) throws IOException {
        sendCommand("PLAY " + fileName);
        String response = textIn.readLine();

        if (response == null || response.startsWith("ERROR")) {
            throw new IOException("Erreur serveur : " + response);
        }

        // Lire la taille du fichier
        long fileSize = dataIn.readLong();
        byte[] data   = new byte[(int) fileSize];

        // Lire tous les bytes
        int totalRead = 0;
        while (totalRead < fileSize) {
            int read = dataIn.read(data, totalRead, (int)(fileSize - totalRead));
            if (read == -1) break;
            totalRead += read;
        }
        return data;
    }

    /** Télécharge un fichier MP3 */
    public byte[] downloadMusic(String fileName) throws IOException {
        sendCommand("DOWNLOAD " + fileName);
        String response = textIn.readLine();

        if (response == null || response.startsWith("ERROR")) {
            throw new IOException("Erreur serveur : " + response);
        }

        long fileSize = dataIn.readLong();
        byte[] data   = new byte[(int) fileSize];

        int totalRead = 0;
        while (totalRead < fileSize) {
            int read = dataIn.read(data, totalRead, (int)(fileSize - totalRead));
            if (read == -1) break;
            totalRead += read;
        }
        return data;
    }

    /** Demande la musique suivante */
    public byte[] nextMusic() throws IOException {
        sendCommand("NEXT");
        String response = textIn.readLine();
        if (response == null || response.startsWith("ERROR")) {
            throw new IOException("Erreur : " + response);
        }
        long fileSize = dataIn.readLong();
        byte[] data   = new byte[(int) fileSize];
        int totalRead = 0;
        while (totalRead < fileSize) {
            int read = dataIn.read(data, totalRead, (int)(fileSize - totalRead));
            if (read == -1) break;
            totalRead += read;
        }
        return data;
    }

    /** Demande la musique précédente */
    public byte[] previousMusic() throws IOException {
        sendCommand("PREVIOUS");
        String response = textIn.readLine();
        if (response == null || response.startsWith("ERROR")) {
            throw new IOException("Erreur : " + response);
        }
        long fileSize = dataIn.readLong();
        byte[] data   = new byte[(int) fileSize];
        int totalRead = 0;
        while (totalRead < fileSize) {
            int read = dataIn.read(data, totalRead, (int)(fileSize - totalRead));
            if (read == -1) break;
            totalRead += read;
        }
        return data;
    }

    public boolean isConnected() { return connected && socket != null && !socket.isClosed(); }
    public String getServerIP()  { return serverIP; }
    public int getServerPort()   { return serverPort; }
}
