package calculator;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.rmi.RemoteException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

/**
 * Interface graphique (Swing) du client.
 * Cette classe ne fait AUCUN calcul : elle lit les champs, appelle le Stub,
 * puis affiche le resultat ou un message d'erreur.
 */
public class CalculatorFrame extends JFrame {

    // ---- Palette de couleurs simple ----
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color CARD       = Color.WHITE;
    private static final Color PRIMARY    = new Color(37, 99, 235);   // bleu
    private static final Color PRIMARY_HOVER = new Color(29, 78, 216);
    private static final Color TEXT       = new Color(31, 41, 55);
    private static final Color MUTED      = new Color(107, 114, 128);
    private static final Color BORDER     = new Color(209, 213, 219);
    private static final Color SUCCESS    = new Color(22, 163, 74);   // vert
    private static final Color ERROR      = new Color(220, 38, 38);   // rouge

    private static final Font FONT = new Font("SansSerif", Font.PLAIN, 15);

    private final Client client; // fournit le Stub

    private final JTextField firstNumberField  = createField();
    private final JTextField secondNumberField = createField();
    private final JLabel statusLabel  = new JLabel();
    private final JLabel resultLabel  = new JLabel("-", SwingConstants.CENTER);
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

    public CalculatorFrame(Client client) {
        this.client = client;

        setTitle("RMI Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        updateStatus();
        pack();
        setMinimumSize(new Dimension(420, 460));
        setLocationRelativeTo(null); // centre l'ecran
    }

    // ------------------------------------------------------------
    // Construction de l'interface
    // ------------------------------------------------------------

    /** Titre + etat de la connexion. */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 0, 24));

        JLabel title = new JLabel("RMI Calculator");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT);

        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));

        header.add(title, BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.EAST);
        return header;
    }

    /** Carte blanche : champs, boutons, resultat. */
    private JPanel buildCenter() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACKGROUND);
        wrapper.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));

        JPanel card = new JPanel();
        card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 16),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        card.add(createCaption("First number"));
        card.add(firstNumberField);
        card.add(javax.swing.Box.createVerticalStrut(12));
        card.add(createCaption("Second number"));
        card.add(secondNumberField);
        card.add(javax.swing.Box.createVerticalStrut(18));

        // Quatre boutons : + - x /
        JPanel buttons = new JPanel(new GridLayout(1, 4, 10, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        buttons.add(createOperationButton("+", "add"));
        buttons.add(createOperationButton("-", "sub"));
        buttons.add(createOperationButton("\u00D7", "multiply")); // x
        buttons.add(createOperationButton("\u00F7", "div"));      // division
        card.add(buttons);
        card.add(javax.swing.Box.createVerticalStrut(20));

        // Zone resultat
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBackground(BACKGROUND);
        resultPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        resultPanel.setAlignmentX(LEFT_ALIGNMENT);
        resultPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel resultCaption = new JLabel("Result", SwingConstants.CENTER);
        resultCaption.setFont(new Font("SansSerif", Font.PLAIN, 12));
        resultCaption.setForeground(MUTED);

        resultLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        resultLabel.setForeground(TEXT);

        messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        resultPanel.add(resultCaption, BorderLayout.NORTH);
        resultPanel.add(resultLabel, BorderLayout.CENTER);
        resultPanel.add(messageLabel, BorderLayout.SOUTH);
        card.add(resultPanel);

        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel createCaption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        label.setForeground(MUTED);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return label;
    }

    private static JTextField createField() {
        JTextField field = new JTextField();
        field.setFont(FONT);
        field.setForeground(TEXT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, 10),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return field;
    }

    private JButton createOperationButton(String symbol, String operation) {
        JButton button = new RoundedButton(symbol);
        // Quand on clique, on lance le calcul avec le nom de l'operation
        button.addActionListener(e -> calculate(operation));
        return button;
    }

    // ------------------------------------------------------------
    // Logique du client
    // ------------------------------------------------------------

    /** Lit les champs, appelle le serveur via le Stub, affiche le resultat. */
    private void calculate(String operation) {
        // 1. Lire et verifier les nombres saisis
        Double a = readNumber(firstNumberField, "First number");
        if (a == null) return;
        Double b = readNumber(secondNumberField, "Second number");
        if (b == null) return;

        // 2. Verifier la division par zero AVANT d'appeler le serveur
        if (operation.equals("div") && b == 0) {
            showError("Division by zero is not allowed.");
            return;
        }

        // 3. S'assurer qu'on est connecte (nouvel essai si besoin)
        if (!client.isConnected()) {
            client.connect();
            updateStatus();
        }
        if (!client.isConnected()) {
            showError("Cannot reach the RMI server. Start the server first.");
            return;
        }

        // 4. Appel distant : le Stub envoie la requete au serveur
        try {
            CalculatriceIntf stub = client.getStub();
            double result;
            switch (operation) {
                case "add":      result = stub.add(a, b);      break;
                case "sub":      result = stub.sub(a, b);      break;
                case "multiply": result = stub.multiply(a, b); break;
                default:         result = stub.div(a, b);      break;
            }
            showResult(result);
        } catch (ArithmeticException e) {
            // Exception levee par le serveur (division par zero) et renvoyee au client
            showError(e.getMessage());
        } catch (RemoteException e) {
            // Probleme reseau / serveur arrete pendant l'appel
            client.disconnect();
            updateStatus();
            showError("Connection lost. Please restart the server.");
        }
    }

    /** Convertit le texte d'un champ en double, ou affiche une erreur et retourne null. */
    private Double readNumber(JTextField field, String fieldName) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            showError(fieldName + " is empty.");
            return null;
        }
        try {
            // On accepte la virgule francaise : 2,5 devient 2.5
            return Double.parseDouble(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            showError(fieldName + " is not a valid number.");
            return null;
        }
    }

    // ------------------------------------------------------------
    // Affichage
    // ------------------------------------------------------------

    private void showResult(double result) {
        // Affiche 8 et non 8.0 ; limite les decimales (0.1 + 0.2 -> 0.3)
        DecimalFormat format = new DecimalFormat("#.##########", DecimalFormatSymbols.getInstance(Locale.US));
        resultLabel.setText(format.format(result));
        resultLabel.setForeground(TEXT);
        messageLabel.setText(" ");
    }

    private void showError(String message) {
        resultLabel.setText("-");
        messageLabel.setForeground(ERROR);
        // Le code HTML permet de passer a la ligne si le message est long
        messageLabel.setText("<html><div style='text-align:center; width:280px'>" + message + "</div></html>");
    }

    /** Affiche Connected (vert) ou Disconnected (rouge). */
    private void updateStatus() {
        if (client.isConnected()) {
            statusLabel.setText("\u25CF Connected");
            statusLabel.setForeground(SUCCESS);
        } else {
            statusLabel.setText("\u25CF Disconnected");
            statusLabel.setForeground(ERROR);
        }
    }

    // ------------------------------------------------------------
    // Composants graphiques arrondis (purement decoratifs)
    // ------------------------------------------------------------

    /** Bordure arrondie. */
    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(java.awt.Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component c) {
            return new java.awt.Insets(1, 1, 1, 1);
        }
    }

    /** Bouton bleu arrondi avec effet au survol. */
    private static class RoundedButton extends JButton {
        private boolean hover = false;

        RoundedButton(String text) {
            super(text);
            setFont(new Font("SansSerif", Font.BOLD, 20));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false); // on dessine le fond nous-memes
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(70, 46));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? PRIMARY_HOVER : PRIMARY);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g); // dessine le texte
        }
    }
}
