package calculator;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * ETAPE 3 : le serveur.
 *
 * Il fait trois choses :
 *   1. Instancier l'objet distant (CalculatriceImp).
 *   2. Demarrer le Registry RMI sur le port 1099.
 *   3. Deposer (rebind) la reference de l'objet dans le Registry sous le nom "calc".
 *
 * Le serveur ne contient AUCUN code d'interface graphique.
 * Il doit etre lance AVANT le client.
 */
public class Serveur {

    public static final int PORT = 1099;
    public static final String URL = "rmi://localhost:" + PORT + "/calc";

    public static void main(String[] args) {
        try {
            // 1. Creer l'objet distant
            CalculatriceImp calc = new CalculatriceImp();

            // 2. Demarrer le Registry (l'annuaire) sur le port 1099
            LocateRegistry.createRegistry(PORT);

            // 3. Publier l'objet dans l'annuaire sous le nom "calc"
            //    rebind = enregistre, ou remplace si le nom existe deja
            Naming.rebind(URL, calc);

            System.out.println("RMI server is ready.");
            System.out.println("Registry port : " + PORT);
            System.out.println("Bound name    : " + URL);
            System.out.println("Waiting for clients... (Ctrl+C to stop)");
            // Le programme ne se termine pas : l'objet exporte garde le serveur actif.
        } catch (Exception e) {
            System.err.println("Server error:");
            e.printStackTrace();
        }
    }
}
