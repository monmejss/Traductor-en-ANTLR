import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main extends Application {

    private TextArea inputArea;
    private TextArea outputArea;
    private TitledPane salidaPane;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        mostrarPantallaInicio(stage);
    }

    // configuracion pantalla de inicio
    private void mostrarPantallaInicio(Stage stage) {
        Label titulo = new Label("✨ Traductor Ru ✨");
        titulo.getStyleClass().add("titulo-inicio");

        // darle formato con de fade-in
        FadeTransition fade = new FadeTransition(Duration.seconds(2), titulo);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        Button iniciarBtn = new Button("Iniciar Traducción");
        iniciarBtn.setOnAction(e -> mostrarEditor(stage));

        Button salirBtn = new Button("Salir");
        salirBtn.setOnAction(e -> stage.close());

        // aplicar estilo de botón (CSS)
        iniciarBtn.getStyleClass().add("button");
        salirBtn.getStyleClass().add("button");

        VBox layout = new VBox(20, titulo, iniciarBtn, salirBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(50));

        Scene scene = new Scene(layout, 850, 600);
        scene.getStylesheets().add(getClass().getResource("estilo.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    // pantalla de ejecucion
    private void mostrarEditor(Stage stage) {
        stage.setTitle("✨ Traductor RuLang");

        Label titulo = new Label("🌈 Traductor Ru  con ANTLR + JavaFX");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-family: 'Century Gothic'; -fx-font-weight: bold; -fx-text-fill: #4a148c;");

        inputArea = new TextArea();
        inputArea.setPromptText("Escribe aquí código en Ru...");
        inputArea.setWrapText(true);
        inputArea.getStyleClass().add("input-area");

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(true);
        outputArea.getStyleClass().add("output-area");

        // congiguracion del resultado
        salidaPane = new TitledPane("Resultado", outputArea);
        salidaPane.setCollapsible(false);
        salidaPane.setVisible(false);

        Button ejecutarBtn = new Button("▶ Ejecutar");
        ejecutarBtn.getStyleClass().add("button");
        ejecutarBtn.setOnAction(e -> {
            interpretar();
            mostrarResultadosConAnimacion();
        });

        Button abrirBtn = new Button("📂 Abrir archivo");
        abrirBtn.getStyleClass().add("button");
        abrirBtn.setOnAction(e -> abrirArchivo(stage));

        Button limpiarBtn = new Button("🧹 Limpiar");
        limpiarBtn.getStyleClass().add("button");
        limpiarBtn.setOnAction(e -> {
            outputArea.clear();
            salidaPane.setVisible(false);
        });

        Button salirBtn = new Button("Salir");
        salirBtn.getStyleClass().add("button");
        salirBtn.setOnAction(e -> stage.close());

        HBox botones = new HBox(10, ejecutarBtn, abrirBtn, limpiarBtn, salirBtn);
        botones.setAlignment(Pos.CENTER);
        botones.setPadding(new Insets(10));

        VBox centro = new VBox(10,
                new TitledPane("Código Fuente", inputArea),
                botones,
                salidaPane
        );
        centro.setPadding(new Insets(15));

        BorderPane root = new BorderPane();
        root.setTop(titulo);
        root.setCenter(centro);
        BorderPane.setAlignment(titulo, Pos.CENTER);

        Scene scene = new Scene(root, 850, 600);
        scene.getStylesheets().add(getClass().getResource("estilo.css").toExternalForm());

        stage.setScene(scene);
    }

    private void mostrarResultadosConAnimacion() {
        salidaPane.setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.seconds(0.5), salidaPane);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    // aqui es para ejecutar 
    private void interpretar() {
        try {
            outputArea.clear();
            String codigo = inputArea.getText();
            String resultado = RuInterprete.ejecutar(codigo);
            outputArea.setText(resultado);
        } catch (Exception ex) {
            outputArea.setText("❌ Error:\n" + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // se usa paara abrir archivo .ru 
    private void abrirArchivo(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecciona un archivo .ru");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos Ru", "*.ru"));

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                String content = Files.readString(Path.of(file.getAbsolutePath()));
                inputArea.setText(content);
                mostrarResultadosConAnimacion();
            } catch (IOException e) {
                outputArea.setText("❌ Error al leer el archivo:\n" + e.getMessage());
            }
        }
    }
}
