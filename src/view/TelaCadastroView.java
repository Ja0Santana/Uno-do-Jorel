package view;

import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TelaCadastroView {

    private final Stage stage;
    private ComboBox<Integer> comboQuantidade;
    private VBox containerCamposNomes;
    private Button botaoJogar;
    private final List<TextField> camposNomes = new ArrayList<>();
    private final List<Label> labelsErros = new ArrayList<>();
    private javafx.scene.layout.StackPane raizPrincipal;

    public TelaCadastroView(Stage stage) {
        this.stage = stage;
        configurarTela();
    }

    private void configurarTela() {
        // 0. Raiz da Cena para Overlays
        raizPrincipal = new javafx.scene.layout.StackPane();

        // 1. Layout Principal (Fundo da Janela)
        VBox layoutPrincipal = new VBox(20);
        layoutPrincipal.setAlignment(Pos.CENTER);
        layoutPrincipal.setPadding(new Insets(30));
        // Fundo com gradiente vertical vibrante estilo cartoon
        layoutPrincipal.setStyle("-fx-background-color: linear-gradient(to bottom, #2bc4d1 0%, #1192a4 100%);");

        // 2. Título do Jogo (Substituído de Label para Imagem Cartoon)
        // Certifique-se de que a imagem esteja em: resources/images/titulo_jogo.png
        Image imgTitulo = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/titulo_jogo.png")));
        ImageView visualizadorTitulo = new ImageView(imgTitulo);

        visualizadorTitulo.setFitWidth(400); // Ajusta a largura máxima do título
        visualizadorTitulo.setPreserveRatio(true); // Mantém a proporção da imagem sem distorcer
        visualizadorTitulo.setSmooth(true); // Melhora a qualidade da renderização

        // 3. Contêiner Central (Formulário Estilo Cartoon)
        VBox painelFormulario = new VBox(15);
        painelFormulario.setAlignment(Pos.CENTER);
        painelFormulario.setMaxWidth(400);
        painelFormulario.setPadding(new Insets(25));
        // Fundo creme, cantos bem arredondados e borda preta grossa (traço de caneta)
        painelFormulario.setStyle(
                "-fx-background-color: #fcf8f2;" +
                        "-fx-background-radius: 25px;" +
                        "-fx-border-color: #2c3e50;" +
                        "-fx-border-width: 4px;" +
                        "-fx-border-radius: 21px;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 4, 4);"
        );

        // 4. Seletor de Quantidade de Jogadores
        Label labelQtd = new Label("Quantos vão jogar?");
        labelQtd.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 16));
        labelQtd.setStyle("-fx-text-fill: #2c3e50;");

        comboQuantidade = new ComboBox<>(FXCollections.observableArrayList(2, 3, 4, 5, 6));
        comboQuantidade.setValue(2); // Começa com 2 por padrão
        comboQuantidade.setStyle(
                "-fx-font-family: 'Trebuchet MS';" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #2c3e50;" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 5px;"
        );

        // 5. Contêiner Dinâmico para os Campos de Nome
        containerCamposNomes = new VBox(10);
        containerCamposNomes.setAlignment(Pos.CENTER);

        // Inicializa os campos baseado na seleção padrão (2 jogadores)
        atualizarCamposNomes(2);

        // Ouvinte (Listener) para recriar os campos sempre que mudar o ComboBox
        comboQuantidade.setOnAction(e -> atualizarCamposNomes(comboQuantidade.getValue()));

        // 6. Botão Iniciar Jogo (Verde, 3D e atraente)
        botaoJogar = new Button("JOGAR!");
        botaoJogar.setFont(Font.font("Arial Black", FontWeight.BOLD, 18));
        botaoJogar.setPrefWidth(200);
        botaoJogar.setStyle(
                "-fx-background-color: #2ecc71;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-color: #27ae60;" +
                        "-fx-border-width: 0px 0px 5px 0px;" + // Borda inferior grossa para efeito 3D
                        "-fx-border-radius: 12px;" +
                        "-fx-cursor: hand;"
        );

        // Adiciona efeitos visuais interativos ao botão (Hover)
        configurarEfeitosBotao(botaoJogar);

        // 7. Botão de Regras (Amarelo, 3D)
        Button botaoRegras = new Button("REGRAS");
        botaoRegras.setFont(Font.font("Arial Black", FontWeight.BOLD, 14));
        botaoRegras.setPrefWidth(160);
        botaoRegras.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f1c40f 0%, #d68910 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #b7791f;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-cursor: hand;"
        );

        botaoRegras.setOnMouseEntered(event -> botaoRegras.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f39c12 0%, #b7791f 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #7e5109;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-cursor: hand;"
        ));
        botaoRegras.setOnMouseExited(event -> botaoRegras.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f1c40f 0%, #d68910 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #b7791f;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-cursor: hand;"
        ));

        botaoRegras.setOnAction(event -> exibirModalRegras());

        // Juntando as peças no painel e no layout principal
        painelFormulario.getChildren().addAll(labelQtd, comboQuantidade, containerCamposNomes, botaoJogar, botaoRegras);
        layoutPrincipal.getChildren().addAll(visualizadorTitulo, painelFormulario);

        raizPrincipal.getChildren().add(layoutPrincipal);

        // Configura e exibe a cena
        Scene cena = new Scene(raizPrincipal, 500, 600);
        stage.setTitle("Uno do Jorel - Cadastro");
        stage.setScene(cena);
        stage.setResizable(false);
        stage.show();
    }

    private void atualizarCamposNomes(int quantidade) {
        containerCamposNomes.getChildren().clear();
        camposNomes.clear();
        labelsErros.clear();

        for (int i = 1; i <= quantidade; i++) {
            // Bloco individual do jogador (Agrupa Campo + Erro)
            VBox blocoJogador = new VBox(3);
            blocoJogador.setAlignment(Pos.CENTER);

            // Campo de Texto
            TextField campo = new TextField();
            campo.setPromptText("Nome do Jogador " + i);
            campo.setMaxWidth(280);
            campo.setStyle(
                    "-fx-font-family: 'Trebuchet MS';" +
                            "-fx-font-size: 14px;" +
                            "-fx-padding: 8px;" +
                            "-fx-background-color: #ffffff;" +
                            "-fx-border-color: #bdc3c7;" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 8px;" +
                            "-fx-background-radius: 8px;"
            );

            // Efeito de foco com borda mais grossa e cor ativa
            campo.focusedProperty().addListener((obs, antigo, novoFoco) -> {
                if (novoFoco) {
                    campo.setStyle(
                            "-fx-font-family: 'Trebuchet MS';" +
                                    "-fx-font-size: 14px;" +
                                    "-fx-padding: 8px;" +
                                    "-fx-background-color: #ffffff;" +
                                    "-fx-border-color: #1192a4;" +
                                    "-fx-border-width: 2px;" +
                                    "-fx-border-radius: 8px;" +
                                    "-fx-background-radius: 8px;" +
                                    "-fx-effect: dropshadow(three-pass-box, rgba(17,146,164,0.3), 8, 0, 0, 0);"
                    );
                } else {
                    campo.setStyle(
                            "-fx-font-family: 'Trebuchet MS';" +
                                    "-fx-font-size: 14px;" +
                                    "-fx-padding: 8px;" +
                                    "-fx-background-color: #ffffff;" +
                                    "-fx-border-color: #bdc3c7;" +
                                    "-fx-border-width: 2px;" +
                                    "-fx-border-radius: 8px;" +
                                    "-fx-background-radius: 8px;"
                    );
                }
            });

            // Texto de Erro (Invisível por padrão)
            Label labelErro = new Label("Ei, este campo não pode ficar vazio!");
            labelErro.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 11));
            labelErro.setStyle("-fx-text-fill: #e74c3c;"); // Vermelho cartoon vibrante
            labelErro.setVisible(false); // Começa escondido
            labelErro.setManaged(false); // Não ocupa espaço na tela enquanto invisível

            // Limpa o erro assim que o jogador começar a digitar novamente
            campo.textProperty().addListener((observable, oldValue, newValue) -> {
                labelErro.setVisible(false);
                labelErro.setManaged(false);
                campo.setStyle(campo.getStyle().replace("-fx-border-color: #e74c3c;", "-fx-border-color: #bdc3c7;"));
            });

            camposNomes.add(campo);
            labelsErros.add(labelErro);

            blocoJogador.getChildren().addAll(campo, labelErro);
            containerCamposNomes.getChildren().add(blocoJogador);
        }
    }

    private void configurarEfeitosBotao(Button botao) {
        // Animação para crescer levemente (Efeito Pop-up)
        ScaleTransition crescer = new ScaleTransition(Duration.millis(100), botao);
        crescer.setToX(1.05);
        crescer.setToY(1.05);

        ScaleTransition diminuir = new ScaleTransition(Duration.millis(100), botao);
        diminuir.setToX(1.0);
        diminuir.setToY(1.0);

        // Quando o mouse entra no botão
        botao.setOnMouseEntered(e -> {
            botao.setStyle(
                    "-fx-background-color: #2cf27b;" + // Tom de verde mais claro
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 12px;" +
                            "-fx-border-color: #27ae60;" +
                            "-fx-border-width: 0px 0px 5px 0px;" +
                            "-fx-border-radius: 12px;" +
                            "-fx-cursor: hand;"
            );
            crescer.playFromStart();
        });

        // Quando o mouse sai do botão
        botao.setOnMouseExited(e -> {
            botao.setStyle(
                    "-fx-background-color: #2ecc71;" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 12px;" +
                            "-fx-border-color: #27ae60;" +
                            "-fx-border-width: 0px 0px 5px 0px;" +
                            "-fx-border-radius: 12px;" +
                            "-fx-cursor: hand;"
            );
            diminuir.playFromStart();
        });

        // Efeito visual de clique afundando
        botao.setOnMousePressed(e -> botao.setStyle(
                "-fx-background-color: #27ae60;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-border-width: 0px;" + // Remove a borda inferior para dar efeito de pressionado
                        "-fx-padding: 11px 8px 5px 8px;" // Ajusta o padding para compensar a perda da borda
        ));
    }

    private void exibirModalRegras() {
        StackPane overlayRegras = new StackPane();
        overlayRegras.setStyle("-fx-background-color: rgba(0, 0, 0, 0.75);");

        VBox containerPrincipal = getVBox();

        Label labelTitulo = new Label("REGRAS DO JOGO");
        labelTitulo.setFont(Font.font("Arial Black", FontWeight.BOLD, 22));
        labelTitulo.setStyle(
                "-fx-text-fill: #f1c40f;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 3, 0, 2, 2);"
        );

        VBox caixaTexto = new VBox(10);
        caixaTexto.setAlignment(Pos.TOP_LEFT);
        caixaTexto.setPadding(new Insets(10));
        caixaTexto.setStyle("-fx-background-color: transparent;");

        caixaTexto.getChildren().addAll(
                criarLabelSubtitulo("COMO JOGAR:"),
                criarLabelTexto("Descarte todas as cartas da sua mão. Você pode jogar cartas que combinem com a Cor Ativa ou com o Tipo (Número/Efeito) da carta no topo do descarte."),

                criarLabelSubtitulo("SISTEMA DE HUMOR:"),
                criarLabelTexto("Jogadores começam 'Tranquilos' (Humor 0). Se você acumular mais do que 15 cartas na sua mão, seu humor se altera e a raiva cresce!\n" +
                        "Ao atingir o estado PUTO DA VIDA (Humor > 8), o jogo fica caótico: TODAS as penalidades de compra direcionadas a você são DUPLICADAS (incluindo compras normais na Fuça, Compra Dois e Birra do Jorel!)."),

                criarLabelSubtitulo("CARTAS ESPECIAIS:"),
                criarLabelTexto("• COMPRA DOIS: O próximo jogador compra 2 cartas (4 se estiver puto) e perde o turno.\n" +
                        "• PERDÃO: O jogador ganha perdões adicionais acumulados.\n" +
                        "• BIRRA DO JOREL (Preta): Escolhe a nova cor e pune o jogador com a MENOR quantidade de cartas na mesa com +3 compras (+6 se estiver puto).\n" +
                        "• TROCA MÃO (Preta): Escolhe a nova cor e permite que você troque de mão inteira com qualquer oponente de sua escolha!")
        );

        ScrollPane scrollTexto = new ScrollPane(caixaTexto);
        scrollTexto.setFitToWidth(true);
        scrollTexto.setPrefHeight(300);
        scrollTexto.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollTexto.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollTexto.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-viewport-background-color: transparent; -fx-padding: 0;");

        final double[] arrastarY = new double[1];
        scrollTexto.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> arrastarY[0] = event.getSceneY());
        scrollTexto.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, event -> {
            double deltaY = event.getSceneY() - arrastarY[0];
            double alturaTotal = caixaTexto.getBoundsInLocal().getHeight();
            double alturaVisivel = scrollTexto.getViewportBounds().getHeight();
            double amplitude = alturaTotal - alturaVisivel;
            if (amplitude > 0) {
                double mudanca = deltaY / amplitude;
                scrollTexto.setVvalue(Math.max(0.0, Math.min(1.0, scrollTexto.getVvalue() - mudanca)));
            }
            arrastarY[0] = event.getSceneY();
        });

        Button botaoFechar = new Button("ENTENDI!");
        botaoFechar.setFont(Font.font("Arial Black", FontWeight.BOLD, 14));
        botaoFechar.setPrefWidth(160);
        botaoFechar.setStyle(
                "-fx-background-color: #2ecc71;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: #27ae60;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-cursor: hand;"
        );

        botaoFechar.setOnMouseEntered(ev -> botaoFechar.setStyle(
                "-fx-background-color: #2cf27b;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: #27ae60;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-cursor: hand;"
        ));
        botaoFechar.setOnMouseExited(ev -> botaoFechar.setStyle(
                "-fx-background-color: #2ecc71;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-border-color: #27ae60;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-cursor: hand;"
        ));
        botaoFechar.setOnAction(ev -> raizPrincipal.getChildren().remove(overlayRegras));

        containerPrincipal.getChildren().addAll(labelTitulo, scrollTexto, botaoFechar);
        overlayRegras.getChildren().add(containerPrincipal);

        raizPrincipal.getChildren().add(overlayRegras);
        overlayRegras.toFront();
    }

    private static VBox getVBox() {
        VBox containerPrincipal = new VBox(15);
        containerPrincipal.setAlignment(Pos.CENTER);
        containerPrincipal.setMaxSize(420, 480);
        containerPrincipal.setPadding(new Insets(20));
        containerPrincipal.setStyle(
                "-fx-background-color: #fcf8f2;" +
                        "-fx-background-radius: 18px;" +
                        "-fx-border-color: #1e2a38;" +
                        "-fx-border-width: 4px;" +
                        "-fx-border-radius: 14px;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 15, 0, 0, 0);"
        );
        return containerPrincipal;
    }

    private Label criarLabelSubtitulo(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Arial Black", FontWeight.BOLD, 13));
        lbl.setStyle("-fx-text-fill: #e74c3c; -fx-padding: 5px 0 0 0;");
        return lbl;
    }

    private Label criarLabelTexto(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        lbl.setStyle("-fx-text-fill: #2c3e50;");
        lbl.setWrapText(true);
        return lbl;
    }

    // Getters para permitir que o Controller capture os eventos e dados
    public Button getBotaoJogar() {
        return botaoJogar;
    }

    public List<TextField> getCamposNomes() {
        return camposNomes;
    }

    public List<Label> getLabelsErros() {
        return labelsErros;
    }

    public Stage getStage() {
        return this.stage;
    }
}