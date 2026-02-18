import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

/**
 * MainServer.java
 * Point d'entrée du serveur Mini Spotify
 * - Port 5000 : clients (écoute musique)
 * - Port 5001 : admins (gestion musiques)
 * Plusieurs clients peuvent se connecter simultanément
 */
public class MainServer {

    public static final int CLIENT_PORT = 5000;
    public static final int ADMIN_PORT  = 5001;

    public static void main(String[] args) {

        MusiqueService musiqueService = new MusiqueService();
        List<String> musiques = musiqueService.getMusicList();

        System.out.println("🎵 Mini Spotify Server démarré !");
        System.out.println("Port clients : " + CLIENT_PORT);
        System.out.println("Port admins  : " + ADMIN_PORT);
        System.out.println("Musique(s) disponible(s) : " + musiques.size());
        for (String m : musiques) System.out.println("  - " + m);

        // Thread pour accepter les admins sur port 5001
        new Thread(() -> {
            try (ServerSocket adminServer = new ServerSocket(ADMIN_PORT)) {
                System.out.println("En attente des admins (port " + ADMIN_PORT + ")...");
                while (true) {
                    Socket s = adminServer.accept();
                    System.out.println("✅ Admin connecté : " + s.getInetAddress());
                    new Thread(new AdminHandler(s)).start();
                }
            } catch (IOException e) {
                System.out.println("Erreur serveur admin : " + e.getMessage());
            }
        }).start();

        // Thread principal : accepter les clients sur port 5000
        try (ServerSocket clientServer = new ServerSocket(CLIENT_PORT)) {
            System.out.println("En attente des clients (port " + CLIENT_PORT + ")...");
            while (true) {
                Socket s = clientServer.accept();
                System.out.println("✅ Client connecté : " + s.getInetAddress());
                new Thread(new ClientHandler(s)).start();
            }
        } catch (IOException e) {
            System.out.println("Erreur serveur client : " + e.getMessage());
        }
    }
}
