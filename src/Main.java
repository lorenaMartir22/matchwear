import view.LoginView;
import view.ui.Tema;
import javax.swing.SwingUtilities;

// Punto de entrada de Matchwear.
// Instala el tema visual y lanza la ventana de Login en el hilo de eventos de Swing (EDT).

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.instalar();
            new LoginView();
        });
    }
}