package calculator;

import java.rmi.Naming;

import javax.swing.SwingUtilities;

/**
 * ETAPE 4 : le client.
 *
 * Il fait deux choses :
 *   1. Recuperer la reference distante (le Stub) avec Naming.lookup().
 *   2. Fournir ce Stub a l'interface graphique, qui appelle ses methodes.
 *
 * Le client ne cree JAMAIS CalculatriceImp : il ne connait que CalculatriceIntf.
 * Le calcul reel se fait toujours sur le serveur.
 */
public class Client {

    // Meme adresse que le rebind du serveur. Pour un autre ordinateur,
    // remplacer "localhost" par l'adresse IP de la machine du serveur.
    private static final String SERVER_URL = Serveur.URL;

    private CalculatriceIntf stub; // null tant qu'on n'est pas connecte

    /** Tente de se connecter. Retourne true si le Stub a ete obtenu. */
    public boolean connect() {
        try {
            stub = (CalculatriceIntf) Naming.lookup(SERVER_URL);
            return true;
        } catch (Exception e) {
            stub = null; // serveur eteint, mauvais nom, etc.
            return false;
        }
    }

    /** Oublie le Stub (utilise quand une panne reseau est detectee). */
    public void disconnect() {
        stub = null;
    }

    public boolean isConnected() {
        return stub != null;
    }

    /** Le Stub : on appelle ses methodes comme celles d'un objet local. */
    public CalculatriceIntf getStub() {
        return stub;
    }

    public static void main(String[] args) {
        Client client = new Client();
        client.connect(); // premier essai ; l'interface affichera l'etat

        // Les composants Swing doivent etre crees dans le thread graphique (EDT)
        SwingUtilities.invokeLater(() -> new CalculatorFrame(client).setVisible(true));
    }
}
