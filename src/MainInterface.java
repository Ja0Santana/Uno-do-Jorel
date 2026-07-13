import controller.JogoFxController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import view.TelaCadastroView;

public class MainInterface extends Application {

    @Override
    public void start(Stage primaryStage) {
        // 1. Instancia a View (Interface Gráfica)
        TelaCadastroView telaCadastro = new TelaCadastroView(primaryStage);

        // 2. Entrega o controle da View para o Controller
        new controller.JogoFxController(telaCadastro);
    }

    public static void main(String[] args) {
        launch(args);
    }
}