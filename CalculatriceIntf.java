package calculator;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * ETAPE 1 : l'interface distante.
 *
 * Condition 1 : elle herite de Remote (interface "marqueur" qui dit a Java :
 *               "les methodes de cette interface peuvent etre appelees a distance").
 * Condition 2 : chaque methode declare "throws RemoteException"
 *               (le reseau peut tomber en panne, il faut donc le prevoir).
 *
 * Le client ne connait QUE cette interface, jamais la classe d'implementation.
 */
public interface CalculatriceIntf extends Remote {

    double add(double a, double b) throws RemoteException;       // addition
    double sub(double a, double b) throws RemoteException;       // soustraction
    double multiply(double a, double b) throws RemoteException;  // multiplication
    double div(double a, double b) throws RemoteException;       // division
}
