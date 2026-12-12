package calculator;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * ETAPE 2 : l'implementation de l'objet distant.
 *
 * Condition 1 : elle herite de UnicastRemoteObject ET implemente CalculatriceIntf.
 *               UnicastRemoteObject "exporte" automatiquement l'objet : il se met
 *               a ecouter sur un port pour recevoir les appels venant des clients.
 * Condition 2 : les methodes distantes declarent RemoteException.
 *
 * Ces methodes s'executent sur le SERVEUR, pas sur le client.
 */
public class CalculatriceImp extends UnicastRemoteObject implements CalculatriceIntf {

    // Le constructeur doit declarer RemoteException car l'export de l'objet peut echouer.
    public CalculatriceImp() throws RemoteException {
        super(); // appelle le constructeur de UnicastRemoteObject (c'est lui qui exporte l'objet)
    }

    @Override
    public double add(double a, double b) throws RemoteException {
        System.out.println("[Serveur] add(" + a + ", " + b + ")");
        return a + b;
    }

    @Override
    public double sub(double a, double b) throws RemoteException {
        System.out.println("[Serveur] sub(" + a + ", " + b + ")");
        return a - b;
    }

    @Override
    public double multiply(double a, double b) throws RemoteException {
        System.out.println("[Serveur] multiply(" + a + ", " + b + ")");
        return a * b;
    }

    @Override
    public double div(double a, double b) throws RemoteException {
        System.out.println("[Serveur] div(" + a + ", " + b + ")");
        // Securite cote serveur : on refuse la division par zero.
        // (L'interface graphique verifie aussi, pour afficher un message clair.)
        if (b == 0) {
            throw new ArithmeticException("Division by zero is not allowed.");
        }
        return a / b;
    }
}
