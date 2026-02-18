import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * ClientHandler.java
 * Gère UN client connecté dans son propre thread.
 *
 * Commandes supportées (texte) :
 *   LIST              → renvoie la liste des MP3
 *   PLAY <fichier>    → stream le fichier MP3
 *   DOWNLOAD <fichier>→ télécharge le fichier MP3
 *   NEXT              → musique suivante
 *   PREVIOUS          → musique précédente
 *   SEEK <secondes>   → confirmation seek (le client gère la position)
 *   QUIT              → déconnexion
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private DataOutputStream dataOut;

    private final MusiqueService musiqueService;
    private List<String> playlist;
    private int currentIndex = 0;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.musiqueService = new MusiqueService();
        this.playlist = musiqueService.getMusicList();
    }

    @Override
    public void run() {
        try {
            in      = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out     = new PrintWriter(socket.getOutputStream(), true);
            dataOut = new DataOutputStream(socket.getOutputStream());

            String command;
            while ((command = in.readLine()) != null) {
                System.out.println("📩 [Client] " + socket.getInetAddress() + " → " + command);

                if (command.equalsIgnoreCase("LIST")) {
                    sendMusicList();

                } else if (command.startsWith("PLAY ")) {
                    String fileName = command.substring(5).trim();
                    currentIndex = playlist.indexOf(fileName);
                    sendMusic(fileName, "STREAM");

                } else if (command.startsWith("DOWNLOAD ")) {
                    String fileName = command.substring(9).trim();
                    sendMusic(fileName, "DOWNLOAD");

                } else if (command.equalsIgnoreCase("NEXT")) {
                    sendNextMusic();

                } else if (command.equalsIgnoreCase("PREVIOUS")) {
                    sendPreviousMusic();

                } else if (command.startsWith("SEEK ")) {
                    // Le client gère le seek localement, on confirme juste
                    out.println("OK " + command);

                } else if (command.equalsIgnoreCase("QUIT")) {
                    break;

                } else {
                    out.println("ERROR Unknown command");
                }
            }

        } catch (IOException e) {
            System.out.println("⚠ Client déconnecté : " + socket.getInetAddress());
        } finally {
            closeResources();
        }
    }

    /** Envoie la liste mise à jour des musiques */
    private void sendMusicList() {
        playlist = musiqueService.getMusicList(); // refresh
        out.println(playlist.size());
        for (String music : playlist) {
            out.println(music);
        }
        System.out.println("📤 Liste envoyée (" + playlist.size() + " musiques)");
    }

    /** Envoie le fichier audio en binaire après un header texte */
    private void sendMusic(String fileName, String mode) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            out.println("ERROR Invalid file name");
            return;
        }

        File file = musiqueService.getMusicFile(fileName);
        if (file == null || !file.exists()) {
            out.println("ERROR File not found");
            System.out.println("❌ Fichier introuvable : " + fileName);
            return;
        }

        try {
            // Header : type d'envoi + taille
            if (mode.equals("STREAM")) {
                out.println("START_STREAM");
            } else {
                out.println("START_DOWNLOAD");
            }
            dataOut.writeLong(file.length());
            dataOut.flush();

            // Envoi binaire
            try (FileInputStream fis = new FileInputStream(file);
                 BufferedInputStream bis = new BufferedInputStream(fis)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    dataOut.write(buffer, 0, bytesRead);
                }
                dataOut.flush();
            }

            System.out.println("🎶 Fichier envoyé : " + fileName + " (" + file.length() + " bytes)");

        } catch (IOException e) {
            System.out.println("Erreur envoi fichier : " + e.getMessage());
        }
    }

    private void sendNextMusic() {
        playlist = musiqueService.getMusicList();
        if (playlist.isEmpty()) { out.println("ERROR No music"); return; }
        currentIndex = (currentIndex + 1) % playlist.size();
        sendMusic(playlist.get(currentIndex), "STREAM");
    }

    private void sendPreviousMusic() {
        playlist = musiqueService.getMusicList();
        if (playlist.isEmpty()) { out.println("ERROR No music"); return; }
        currentIndex = (currentIndex - 1 + playlist.size()) % playlist.size();
        sendMusic(playlist.get(currentIndex), "STREAM");
    }

    private void closeResources() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (dataOut != null) dataOut.close();
            if (socket != null && !socket.isClosed()) socket.close();
            System.out.println("❌ Client déconnecté proprement : " + socket.getInetAddress());
        } catch (IOException e) { e.printStackTrace(); }
    }
}
