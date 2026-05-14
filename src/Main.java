import view.LoginView;
import javax.swing.SwingUtilities;

// Punto de entrada de la aplicación.
// Lanza la ventana de Login en el hilo de eventos de Swing (EDT).

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginView::new);
    }
}