package view;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class TelaMesaView {

    private static final int[][] MAPA_ASSENTOS = {
            {2},             // 2 jogadores: oponente no painel físico index 2
            {0, 4},          // 3 jogadores: oponentes nos painéis físicos index 0 e 4
            {0, 2, 4},       // 4 jogadores: oponentes nos painéis físicos index 0, 2 e 4
            {0, 1, 3, 4},    // 5 jogadores: oponentes nos painéis físicos index 0, 1, 3 e 4
            {0, 1, 2, 3, 4}  // 6 jogadores: oponentes nos painéis físicos index 0, 1, 2, 3 e 4
    };

    private final Stage stage;
    private HBox centroMesa;
    private AnchorPane layoutMesa;

    private Label labelContadorFuca;
    private Button botaoFuca;
    private StackPane containerDescarte;
    private Label labelCartaDescarte;

    private VBox painelOponente1;
    private VBox painelOponente2;
    private VBox painelOponente3;
    private VBox painelOponente4;
    private VBox painelOponente5;
    private VBox painelJogadorAtual;

    private Label labelNomeJogadorAtual;
    private Label labelHumorJogador;
    private Button botaoQtdCartas;
    private HBox containerMaoJogador;
    private ScrollPane scrollMaoJogador; // CORREÇÃO: Container de rolagem para conter muitas cartas

    private ScrollPane scrollLogs;
    private VBox containerLogs;

    private HBox containerBotoesCor;
    private DropShadow sombraCarta;
    private int totalJogadores = 4;

    public TelaMesaView(Stage stage) {
        this.stage = stage;
        inicializarEfeitos();
        inicializarComponentes();
    }

    private void inicializarEfeitos() {
        sombraCarta = new DropShadow();
        sombraCarta.setRadius(8.0);
        sombraCarta.setOffsetX(3.0);
        sombraCarta.setOffsetY(5.0);
        sombraCarta.setColor(Color.web("#1a0f08", 0.6));
    }

    private void inicializarComponentes() {
        layoutMesa = new AnchorPane();
        layoutMesa.setPrefSize(950, 800);
        layoutMesa.setStyle(
                "-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #6d4228 0%, #462817 100%);" +
                        "-fx-border-color: #2c1a0e;" +
                        "-fx-border-width: 12px;" +
                        "-fx-border-style: solid;");

        // MINI TELA DE LOGS (Canto Superior Esquerdo)
        containerLogs = new VBox(4);
        containerLogs.setStyle("-fx-background-color: transparent;");

        scrollLogs = new ScrollPane(containerLogs);
        scrollLogs.setPrefSize(160, 110);
        scrollLogs.setFitToWidth(true);
        scrollLogs.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollLogs.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollLogs.setStyle(
                "-fx-background: rgba(0,0,0,0.55);" +
                        "-fx-background-color: rgba(0,0,0,0.55);" +
                        "-fx-viewport-background-color: transparent;" +
                        "-fx-border-color: #2c3e50;" +
                        "-fx-border-width: 3px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-padding: 5px;"
        );
        AnchorPane.setLeftAnchor(scrollLogs, 15.0);
        AnchorPane.setTopAnchor(scrollLogs, 15.0);

        containerLogs.heightProperty().addListener((observable, oldValue, newValue) -> {
            scrollLogs.setVvalue(1.0);
        });

        // 1. CENTRO DA MESA (Tapete Verde) - Fixo no centro absoluto
        centroMesa = new HBox(50);
        centroMesa.setAlignment(Pos.CENTER);
        centroMesa.setPadding(new Insets(25, 40, 25, 40));
        centroMesa.setStyle(
                "-fx-background-color: radial-gradient(center 50% 50%, radius 70%, #1e5f38 0%, #0e301b 100%);" +
                        "-fx-border-color: #0e301b;" +
                        "-fx-border-width: 4px;" +
                        "-fx-border-radius: 25px;" +
                        "-fx-background-radius: 28px;" +
                        "-fx-effect: innershadow(three-pass-box, rgba(0,0,0,0.6), 12, 0, 0, 0);");
        centroMesa.setPrefSize(400, 220);
        // Posiciona o tapete exatamente no centro do AnchorPane (950x720)
        AnchorPane.setLeftAnchor(centroMesa, 275.0);
        AnchorPane.setTopAnchor(centroMesa, 225.0);

        // (O bloco interno da Fuça e do Descarte continua igual...)
        VBox blocoFuca = new VBox(8);
        blocoFuca.setAlignment(Pos.CENTER);
        botaoFuca = new Button("FUÇA");
        botaoFuca.setPrefSize(90, 130);
        botaoFuca.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #34495e 0%, #2c3e50 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-font-size: 15px;" +
                        "-fx-border-color: #ffffff, #1a252f;" +
                        "-fx-border-width: 4px, 1px;" +
                        "-fx-border-radius: 8px, 9px;" +
                        "-fx-background-radius: 12px;" +
                        "-fx-cursor: hand;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 8, 0, 4, 4);");
        labelContadorFuca = new Label("Restam: 0");
        labelContadorFuca.setFont(Font.font("Arial Black", FontWeight.BOLD, 12));
        labelContadorFuca.setStyle("-fx-text-fill: #f1c40f;");
        blocoFuca.getChildren().addAll(botaoFuca, labelContadorFuca);

        containerDescarte = new StackPane();
        containerDescarte.setPrefSize(90, 130);
        containerDescarte.setStyle(
                "-fx-background-color: rgba(0,0,0,0.3);" +
                        "-fx-border-color: rgba(255,255,255,0.15);" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 8px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-effect: innershadow(three-pass-box, rgba(0,0,0,0.6), 8, 0, 0, 2);");
        labelCartaDescarte = new Label("");
        containerDescarte.getChildren().add(labelCartaDescarte);
        centroMesa.getChildren().addAll(blocoFuca, containerDescarte);

        // 2. INICIALIZAÇÃO DOS PAINÉIS DOS JOGADORES (VBox)
        painelOponente1 = criarPainelOponente();
        painelOponente2 = criarPainelOponente();
        painelOponente3 = criarPainelOponente();
        painelOponente4 = criarPainelOponente();
        painelOponente5 = criarPainelOponente();

        // 3. BASE (Painel do Jogador Foco)
        painelJogadorAtual = new VBox(2);
        painelJogadorAtual.setAlignment(Pos.CENTER);

        labelNomeJogadorAtual = new Label("VEZ DE: JOGADOR");
        labelNomeJogadorAtual.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 22));
        labelNomeJogadorAtual.setStyle("-fx-text-fill: #f1c40f;");

        labelHumorJogador = new Label("HUMOR: TRANQUILO (0)");
        labelHumorJogador.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 14));

        botaoQtdCartas = new Button("CARTAS NA MÃO: 0");
        botaoQtdCartas.setFont(Font.font("Arial Black", FontWeight.BOLD, 12));
        botaoQtdCartas.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f1c40f 0%, #d4ac0d 100%);" +
                        "-fx-text-fill: #2c3e50;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: #7e5109;" +
                        "-fx-border-width: 0px 0px 4px 0px;" +
                        "-fx-border-radius: 10px;" +
                        "-fx-cursor: default;" +
                        "-fx-padding: 6px 14px;"
        );

        containerMaoJogador = new HBox(12);
        containerMaoJogador.setAlignment(Pos.CENTER);
        containerMaoJogador.setPadding(new Insets(35, 10, 20, 10));

        scrollMaoJogador = new ScrollPane(containerMaoJogador);
        scrollMaoJogador.setFitToHeight(true);
        scrollMaoJogador.setPrefWidth(750);
        scrollMaoJogador.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollMaoJogador.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollMaoJogador.setStyle(
                "-fx-background: transparent; -fx-background-color: transparent; -fx-viewport-background-color: transparent; -fx-padding: 0;");

        // Implementa a rolagem por clique e arrastamento (drag to scroll) usando
        // filtros de evento na fase de captura
        final double[] arrastarContextoX = new double[1];
        final boolean[] isDragging = new boolean[1];

        scrollMaoJogador.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, event -> {
            arrastarContextoX[0] = event.getSceneX();
            isDragging[0] = false;
        });

        scrollMaoJogador.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, event -> {
            double deltaX = event.getSceneX() - arrastarContextoX[0];
            if (Math.abs(deltaX) > 4) {
                isDragging[0] = true;
            }
            double larguraTotal = containerMaoJogador.getBoundsInLocal().getWidth();
            double larguraVisivel = scrollMaoJogador.getViewportBounds().getWidth();
            double amplitude = larguraTotal - larguraVisivel;
            if (amplitude > 0) {
                double mudanca = deltaX / amplitude;
                scrollMaoJogador.setHvalue(Math.max(0.0, Math.min(1.0, scrollMaoJogador.getHvalue() - mudanca)));
            }
            arrastarContextoX[0] = event.getSceneX();
        });

        // Consome o clique final para evitar jogar cartas acidentalmente ao soltar o
        // mouse após o arraste
        scrollMaoJogador.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_CLICKED, event -> {
            if (isDragging[0]) {
                event.consume();
                isDragging[0] = false;
            }
        });

        painelJogadorAtual.getChildren().addAll(labelNomeJogadorAtual, labelHumorJogador, botaoQtdCartas, scrollMaoJogador);

        // 4. POSICIONAMENTO INICIAL NAS COORDENADAS DA ORBITA
        AnchorPane.setLeftAnchor(painelJogadorAtual, 100.0);
        AnchorPane.setTopAnchor(painelJogadorAtual, 480.0);

        AnchorPane.setLeftAnchor(painelOponente1, 30.0);
        AnchorPane.setTopAnchor(painelOponente1, 260.0);

        AnchorPane.setLeftAnchor(painelOponente2, 200.0);
        AnchorPane.setTopAnchor(painelOponente2, 25.0);

        AnchorPane.setLeftAnchor(painelOponente3, 385.0);
        AnchorPane.setTopAnchor(painelOponente3, 25.0);

        AnchorPane.setLeftAnchor(painelOponente4, 570.0);
        AnchorPane.setTopAnchor(painelOponente4, 25.0);

        AnchorPane.setLeftAnchor(painelOponente5, 740.0);
        AnchorPane.setTopAnchor(painelOponente5, 260.0);

        // Adiciona todos no AnchorPane
        layoutMesa.getChildren().addAll(centroMesa, painelJogadorAtual, painelOponente1, painelOponente2,
                painelOponente3, painelOponente4, painelOponente5, scrollLogs);

        Scene cena = new Scene(layoutMesa, 950, 800);
        stage.setScene(cena);
    }

    private VBox criarPainelOponente() {
        VBox painel = new VBox(8);
        painel.setAlignment(Pos.CENTER);
        painel.setPrefSize(130, 180);
        painel.setPadding(new Insets(10));
        painel.setStyle(
                "-fx-background-color: #fcf8f2;" +
                        "-fx-background-radius: 15px;" +
                        "-fx-border-color: #2c3e50;" +
                        "-fx-border-width: 3px;" +
                        "-fx-border-radius: 12px;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 8, 0, 0, 4);");

        Label labelNome = new Label("AGUARDANDO...");
        labelNome.setFont(Font.font("Arial Black", FontWeight.BOLD, 11));
        labelNome.setStyle(
                "-fx-text-fill: #2c3e50;" +
                        "-fx-text-alignment: center;");
        labelNome.setWrapText(true);

        // Pilha oculta do adversário (Pilha de cartas versadas com efeito 3D)
        StackPane pilhaCartas = new StackPane();
        pilhaCartas.setPrefSize(75, 110);
        pilhaCartas.setMaxSize(75, 110);

        // Carta traseira
        Region cartaTraseira = new Region();
        cartaTraseira.setPrefSize(75, 110);
        cartaTraseira.setMaxSize(75, 110);
        cartaTraseira.setTranslateX(4);
        cartaTraseira.setTranslateY(4);
        cartaTraseira.setStyle(
                "-fx-background-color: #1a252f;" +
                        "-fx-border-color: #2c3e50;" +
                        "-fx-border-width: 2px;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 8px;");

        // Carta frontal
        StackPane cartaVerso = criarComponenteCartaVerso();

        pilhaCartas.getChildren().addAll(cartaTraseira, cartaVerso);

        painel.getChildren().addAll(labelNome, pilhaCartas);
        return painel;
    }

    private void aplicarEstiloVersoCarta(StackPane carta) {
        carta.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #34495e 0%, #2c3e50 100%);" +
                        "-fx-border-color: #ffffff, #1a252f;" +
                        "-fx-border-width: 3px, 1px;" +
                        "-fx-border-insets: 0px, 3px;" +
                        "-fx-border-radius: 6px, 3px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 8, 0, 2, 4);"
        );
    }

    private StackPane criarComponenteCartaVerso() {
        StackPane cartaVerso = new StackPane();
        cartaVerso.setPrefSize(75, 110);
        cartaVerso.setMaxSize(75, 110);
        aplicarEstiloVersoCarta(cartaVerso);

        Region detalhe = new Region();
        detalhe.setMaxSize(45, 80);
        detalhe.setStyle("-fx-border-color: rgba(255,255,255,0.15); -fx-border-width: 2px; -fx-border-radius: 4px;");
        cartaVerso.getChildren().add(detalhe);

        return cartaVerso;
    }

    private String descobrirCorHex(String textoCarta) {
        String texto = textoCarta.toLowerCase();
        if (texto.contains("azul"))
            return "#2980b9";
        if (texto.contains("verde"))
            return "#27ae60";
        if (texto.contains("vermelho"))
            return "#c0392b";
        return "#1e1e1e";
    }

    public Node criarComponenteCarta(String cartaTexto, boolean isMaoJogador) {
        StackPane cartaPane = new StackPane();
        cartaPane.setPrefSize(100, 145);
        cartaPane.setMaxSize(100, 145);

        // Limpa colchetes ou caracteres residuais
        String textoLimpo = cartaTexto.replace("[", "").replace("]", "").trim().toUpperCase();

        String corFundoStyle = "linear-gradient(from 0% 0% to 100% 100%, #2c3e50 0%, #111d28 100%)"; // Curinga / Preto
        String textoExibicao = textoLimpo;

        // 1. Identifica a cor correta pelo texto e limpa o prefixo para isolar o
        // número/efeito
        if (textoLimpo.contains("AZUL")) {
            corFundoStyle = "linear-gradient(from 0% 0% to 100% 100%, #3498db 0%, #1c3d5a 100%)";
            textoExibicao = textoLimpo.replace("AZUL", "").trim();
        } else if (textoLimpo.contains("VERDE")) {
            corFundoStyle = "linear-gradient(from 0% 0% to 100% 100%, #2ecc71 0%, #193c24 100%)";
            textoExibicao = textoLimpo.replace("VERDE", "").trim();
        } else if (textoLimpo.contains("VERMELHO")) {
            corFundoStyle = "linear-gradient(from 0% 0% to 100% 100%, #e74c3c 0%, #5e1914 100%)";
            textoExibicao = textoLimpo.replace("VERMELHO", "").trim();
        } else if (textoLimpo.contains("AMARELO")) {
            corFundoStyle = "linear-gradient(from 0% 0% to 100% 100%, #f1c40f 0%, #7d5a00 100%)";
            textoExibicao = textoLimpo.replace("AMARELO", "").trim();
        }

        // Se a carta for apenas a cor pura (sem número ou efeito ainda definidos),
        // mantém o nome
        if (textoExibicao.isEmpty()) {
            textoExibicao = textoLimpo;
        }

        // Define um texto curto e limpo para os cantos da carta
        String textoCanto = textoExibicao.substring(0, Math.min(textoExibicao.length(), 2));

        // Tratamento estético para efeitos conhecidos
        if (textoExibicao.contains("TROCA")) {
            textoExibicao = "TROCA\nMÃO";
            textoCanto = "⇄";
        } else if (textoExibicao.contains("BIRRA")) {
            textoExibicao = "BIRRA";
            textoCanto = "☠";
        }

        final String corFinalStyle = corFundoStyle;

        // Aplica a folha de estilo visual na borda e superfície da carta (Borda dupla
        // cartoon)
        cartaPane.setStyle(
                "-fx-background-color: " + corFinalStyle + ";" +
                        "-fx-border-color: #2c3e50, #ffffff;" +
                        "-fx-border-width: 3px, 1.5px;" +
                        "-fx-border-insets: 0px, 3px;" +
                        "-fx-border-radius: 8px, 5px;" +
                        "-fx-background-radius: 10px;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 8, 0, 2, 4);");

        // Cria o indicador do canto superior esquerdo
        Label labelCantoSup = new Label(textoCanto);
        labelCantoSup.setStyle("-fx-text-fill: white; -fx-font-family: 'Arial Black'; -fx-font-size: 11px;");
        StackPane.setAlignment(labelCantoSup, javafx.geometry.Pos.TOP_LEFT);
        labelCantoSup.setPadding(new javafx.geometry.Insets(5, 0, 0, 7));

        // Cria o indicador do canto inferior direito
        Label labelCantoInf = new Label(textoCanto);
        labelCantoInf.setStyle("-fx-text-fill: white; -fx-font-family: 'Arial Black'; -fx-font-size: 11px;");
        StackPane.setAlignment(labelCantoInf, javafx.geometry.Pos.BOTTOM_RIGHT);
        labelCantoInf.setPadding(new javafx.geometry.Insets(0, 7, 5, 0));

        // Cria o valor de exibição central (Número ou Nome Limpo)
        Label labelCentro = new Label(textoExibicao);
        labelCentro.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        labelCentro.setWrapText(true);

        // Se for número, usa a fonte grande clássica de Uno com sombra
        if (textoExibicao.matches("\\d+")) {
            labelCentro.setStyle(
                    "-fx-text-fill: white; -fx-font-family: 'Arial Black'; -fx-font-size: 38px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.6), 4, 0, 2, 2);");
        } else {
            labelCentro.setStyle(
                    "-fx-text-fill: white; -fx-font-family: 'Arial Black'; -fx-font-size: 11px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.6), 3, 0, 1, 1);");
        }
        StackPane.setAlignment(labelCentro, javafx.geometry.Pos.CENTER);

        cartaPane.getChildren().addAll(labelCantoSup, labelCentro, labelCantoInf);

        // Efeito visual de hover ao passar o mouse pelas cartas da mão com glow dourado
        if (isMaoJogador) {
            cartaPane.setOnMouseEntered(e -> {
                cartaPane.setTranslateY(-20);
                cartaPane.setStyle(
                        "-fx-background-color: " + corFinalStyle + ";" +
                                "-fx-border-color: #f1c40f, #ffffff;" +
                                "-fx-border-width: 3.5px, 1.5px;" +
                                "-fx-border-insets: 0px, 3px;" +
                                "-fx-border-radius: 8px, 5px;" +
                                "-fx-background-radius: 10px;" +
                                "-fx-effect: dropshadow(three-pass-box, rgba(241,196,15,0.7), 12, 0, 0, 0);");
            });
            cartaPane.setOnMouseExited(e -> {
                cartaPane.setTranslateY(0);
                cartaPane.setStyle(
                        "-fx-background-color: " + corFinalStyle + ";" +
                                "-fx-border-color: #2c3e50, #ffffff;" +
                                "-fx-border-width: 3px, 1.5px;" +
                                "-fx-border-insets: 0px, 3px;" +
                                "-fx-border-radius: 8px, 5px;" +
                                "-fx-background-radius: 10px;" +
                                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 8, 0, 2, 4);");
            });
        }

        return cartaPane;
    }

    public void mostrarPainelEscolhaCor(java.util.function.Consumer<models.enums.Cor> aoSelecionarCor) {
        containerBotoesCor = new HBox(12);
        containerBotoesCor.setAlignment(Pos.CENTER);

        Button btnAzul = criarBotaoCorEmbutido("AZUL", "#2980b9");
        Button btnVerde = criarBotaoCorEmbutido("VERDE", "#27ae60");
        Button btnVermelho = criarBotaoCorEmbutido("VERMELHO", "#c0392b");

        containerBotoesCor.getChildren().addAll(btnAzul, btnVerde, btnVermelho);

        btnAzul.setOnAction(e -> aoSelecionarCor.accept(models.enums.Cor.AZUL));
        btnVerde.setOnAction(e -> aoSelecionarCor.accept(models.enums.Cor.VERDE));
        btnVermelho.setOnAction(e -> aoSelecionarCor.accept(models.enums.Cor.VERMELHO));

        HBox tapete = centroMesa;
        tapete.getChildren().clear();
        tapete.getChildren().add(containerBotoesCor);
    }

    private Button criarBotaoCorEmbutido(String nome, String corHex) {
        Button btn = new Button(nome);
        btn.setPrefSize(85, 45);
        btn.setStyle(
                "-fx-background-color: " + corHex + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-font-size: 11px;" +
                        "-fx-border-color: #ffffff, #113b22;" +
                        "-fx-border-width: 3px, 1px;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 9px;" +
                        "-fx-cursor: hand;");
        btn.setEffect(sombraCarta);
        return btn;
    }

    public void atualizarMesaOrdenada(String nomeAtual, int humorAtual, String humorTraduzido, List<String> cartasMaoAtual,
            List<String> todosJogadores, String topoDescarte, int qtdFuca) {
        // 1. Restaura a visibilidade do container com as novas cartas prontas
        containerMaoJogador.setOpacity(1.0);

        // Atualiza a borda do tapete central de acordo com a cor ativa
        String corAtivaHex = descobrirCorHex(topoDescarte);
        centroMesa.setStyle(
                "-fx-background-color: #1e5f38;" +
                        "-fx-border-color: " + corAtivaHex + ";" +
                        "-fx-border-width: 6px;" +
                        "-fx-border-radius: 25px;" +
                        "-fx-background-radius: 28px;");

        labelContadorFuca.setText("Restam: " + qtdFuca);
        labelNomeJogadorAtual.setText("VEZ DE: " + nomeAtual.toUpperCase());
        botaoQtdCartas.setText("CARTAS NA MÃO: " + cartasMaoAtual.size());

        containerDescarte.getChildren().clear();
        containerDescarte.getChildren().add(criarComponenteCarta(topoDescarte, false));

        // 2. Renderiza o humor do jogador atual utilizando a tradução vinda do backend
        labelHumorJogador.setText("HUMOR: " + humorTraduzido.toUpperCase() + " (" + humorAtual + ")" + (humorAtual > 8 ? " - COMPRA EM DOBRO!" : ""));
        if (humorAtual >= 9) {
            labelHumorJogador.setStyle("-fx-text-fill: #e74c3c; -fx-font-family: 'Trebuchet MS'; -fx-font-weight: bold;");
        } else if (humorAtual >= 3) {
            labelHumorJogador.setStyle("-fx-text-fill: #e67e22; -fx-font-family: 'Trebuchet MS'; -fx-font-weight: bold;");
        } else {
            labelHumorJogador.setStyle("-fx-text-fill: #2ecc71; -fx-font-family: 'Trebuchet MS'; -fx-font-weight: bold;");
        }

        // 3. MATRIZ DE POSICIONAMENTO CIRCULAR RELATIVO
        int totalJogadores = todosJogadores.size();
        this.totalJogadores = totalJogadores;
        int indiceAtual = -1;

        // Encontra o índice do jogador da vez na lista absoluta
        for (int i = 0; i < totalJogadores; i++) {
            String nomeComp = todosJogadores.get(i).split(" \\(")[0];
            if (nomeComp.equalsIgnoreCase(nomeAtual)) {
                indiceAtual = i;
                break;
            }
        }

        // Esconde todos por padrão
        painelOponente1.setVisible(false);
        painelOponente1.setManaged(false);
        painelOponente2.setVisible(false);
        painelOponente2.setManaged(false);
        painelOponente3.setVisible(false);
        painelOponente3.setManaged(false);
        painelOponente4.setVisible(false);
        painelOponente4.setManaged(false);
        painelOponente5.setVisible(false);
        painelOponente5.setManaged(false);

        // Distribui os assentos geográficos mantendo o fluxo circular (Horário) com loop indexado
        if (indiceAtual != -1 && totalJogadores >= 2 && totalJogadores <= 6) {
            VBox[] paineisFisicos = { painelOponente1, painelOponente2, painelOponente3, painelOponente4, painelOponente5 };
            int[] assentosAtivos = MAPA_ASSENTOS[totalJogadores - 2];
            
            for (int i = 0; i < assentosAtivos.length; i++) {
                int indexPainel = assentosAtivos[i];
                VBox painel = paineisFisicos[indexPainel];
                
                painel.setVisible(true);
                painel.setManaged(true);
                
                String infoJogador = todosJogadores.get((indiceAtual + 1 + i) % totalJogadores);
                atualizarTextoPainel(painel, infoJogador);
            }
        }

        // 4. Desenha as cartas do jogador atual na base com efeito de revelação (leque
        // a partir do centro)
        containerMaoJogador.getChildren().clear();
        List<Node> novasCartas = new ArrayList<>();
        for (String cartaTexto : cartasMaoAtual) {
            Node cartaComponente = criarComponenteCarta(cartaTexto, true);
            cartaComponente.setOpacity(0.0);
            novasCartas.add(cartaComponente);
            containerMaoJogador.getChildren().add(cartaComponente);
        }

        if (!novasCartas.isEmpty()) {
            Platform.runLater(() -> {
                double centroX = containerMaoJogador.getWidth() / 2.0;
                ParallelTransition animacaoRevelacao = new ParallelTransition();

                for (Node carta : novasCartas) {
                    double finalX = carta.getBoundsInParent().getMinX() + (carta.getBoundsInParent().getWidth() / 2.0);
                    double deslocamentoInicialX = centroX - finalX;

                    // Posiciona temporariamente a carta no centro
                    carta.setTranslateX(deslocamentoInicialX);

                    // Translação suave de volta para a posição estável de layout
                    TranslateTransition deslizar = new TranslateTransition(Duration.millis(350), carta);
                    deslizar.setToX(0);

                    // Efeito suave de fade-in
                    FadeTransition aparecer = new FadeTransition(Duration.millis(300), carta);
                    aparecer.setToValue(1.0);

                    animacaoRevelacao.getChildren().addAll(deslizar, aparecer);
                }
                animacaoRevelacao.play();
            });
        }
    }

    private void atualizarTextoPainel(VBox painel, String texto) {
        if (painel.getChildren().size() >= 2 && painel.getChildren().get(0) instanceof Label) {
            Label labelNome = (Label) painel.getChildren().get(0);

            String[] partes = texto.split(" \\(");
            String nome = partes[0].toUpperCase();

            labelNome.setText(nome);

            // Remove a bolha de quantidade de cartas se existir para ocultar a informação
            // do adversário
            if (painel.getChildren().size() > 2) {
                painel.getChildren().remove(2);
            }
        }
    }

    public void destacarJogadorTurno(String nomeJogadorAtivo) {
        // Reseta o estilo do painel do jogador atual na base
        labelNomeJogadorAtual.setStyle(
                "-fx-text-fill: #f1c40f; -fx-font-family: 'Trebuchet MS'; -fx-font-weight: bold; -fx-font-size: 22px;");
        painelJogadorAtual.setOpacity(1.0);

        // Reseta o estilo padrão de todos os oponentes e aplica opacidade reduzida
        // (espera)
        VBox[] paineis = { painelOponente1, painelOponente2, painelOponente3, painelOponente4, painelOponente5 };
        for (VBox painel : paineis) {
            painel.setOpacity(0.65);
            painel.setStyle(
                    "-fx-background-color: #fcf8f2;" +
                            "-fx-background-radius: 15px;" +
                            "-fx-border-color: #2c3e50;" +
                            "-fx-border-width: 3px;" +
                            "-fx-border-radius: 12px;" +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 8, 0, 0, 4);");
        }

        String nomeAtualLimpo = nomeJogadorAtivo.toUpperCase().trim();
        String nomeLabelBase = labelNomeJogadorAtual.getText().replace("VEZ DE:", "").trim().toUpperCase();

        if (nomeLabelBase.equals(nomeAtualLimpo)) {
            // Destaca a base (jogador ativo)
            labelNomeJogadorAtual.setStyle(
                    "-fx-text-fill: #f1c40f;" +
                            "-fx-font-family: 'Trebuchet MS';" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-size: 22px;" +
                            "-fx-effect: dropshadow(three-pass-box, rgba(241,196,15,0.85), 10, 0, 0, 0);");
            painelJogadorAtual.setOpacity(1.0);
        } else {
            // Destaca o card do oponente ativo
            for (VBox painel : paineis) {
                if (painel.isVisible() && !painel.getChildren().isEmpty()
                        && painel.getChildren().get(0) instanceof Label) {
                    Label lbl = (Label) painel.getChildren().get(0);
                    String nomeOponente = lbl.getText().trim().toUpperCase();
                    if (nomeOponente.equals(nomeAtualLimpo)) {
                        painel.setOpacity(1.0);
                        painel.setStyle(
                                "-fx-background-color: #fcf8f2;" +
                                        "-fx-background-radius: 15px;" +
                                        "-fx-border-color: #f1c40f;" +
                                        "-fx-border-width: 4.5px;" +
                                        "-fx-border-radius: 12px;" +
                                        "-fx-effect: dropshadow(three-pass-box, rgba(241,196,15,0.7), 12, 0, 0, 0);");
                        break;
                    }
                }
            }
        }
    }

    public void exibirConfirmacaoProximoTurno(String nomeProximoJogador, Runnable aoConfirmar) {
        Platform.runLater(() -> {
            StackPane painelConfirmacao = new StackPane();
            painelConfirmacao.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

            AnchorPane.setTopAnchor(painelConfirmacao, 0.0);
            AnchorPane.setBottomAnchor(painelConfirmacao, 0.0);
            AnchorPane.setLeftAnchor(painelConfirmacao, 0.0);
            AnchorPane.setRightAnchor(painelConfirmacao, 0.0);

            VBox caixaCentral = new VBox(20);
            caixaCentral.setAlignment(Pos.CENTER);
            caixaCentral.setMaxSize(400, 250);
            caixaCentral.setPadding(new Insets(30));
            caixaCentral.setStyle(
                    "-fx-background-color: #fcf8f2;" +
                            "-fx-background-radius: 20px;" +
                            "-fx-border-color: #2c3e50;" +
                            "-fx-border-width: 4px;" +
                            "-fx-border-radius: 16px;" +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.5), 15, 0, 0, 0);");

            Label labelAviso = new Label("PASSE O DISPOSITIVO!");
            labelAviso.setFont(Font.font("Arial Black", FontWeight.BOLD, 18));
            labelAviso.setStyle("-fx-text-fill: #e74c3c;");

            Label labelProximo = new Label("PRÓXIMO JOGADOR:\n" + nomeProximoJogador.toUpperCase());
            labelProximo.setFont(Font.font("Arial Black", FontWeight.BOLD, 15));
            labelProximo.setStyle("-fx-text-fill: #2c3e50; -fx-text-alignment: center;");
            labelProximo.setWrapText(true);

            Button botaoPronto = new Button("ESTOU PRONTO!");
            botaoPronto.setFont(Font.font("Arial Black", FontWeight.BOLD, 14));
            botaoPronto.setPrefWidth(220);
            botaoPronto.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #2ecc71 0%, #27ae60 100%);" +
                            "-fx-text-fill: white;" +
                            "-fx-border-color: #2c3e50;" +
                            "-fx-border-width: 2px;" +
                            "-fx-border-radius: 6px;" +
                            "-fx-background-radius: 8px;" +
                            "-fx-cursor: hand;" +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 4, 0, 0, 2);");

            botaoPronto.setOnMouseEntered(ev -> botaoPronto.setScaleX(1.05));
            botaoPronto.setOnMouseExited(ev -> botaoPronto.setScaleX(1.0));

            botaoPronto.setOnAction(ev -> {
                layoutMesa.getChildren().remove(painelConfirmacao);
                aoConfirmar.run();
            });

            caixaCentral.getChildren().addAll(labelAviso, labelProximo, botaoPronto);
            painelConfirmacao.getChildren().add(caixaCentral);

            layoutMesa.getChildren().add(painelConfirmacao);
            painelConfirmacao.toFront();
        });
    }

    /**
     * Bloqueia a mesa com uma sobreposição escura e exibe o anúncio cartoon do
     * vencedor
     */
    /**
     * Bloqueia a mesa com uma sobreposição escura e exibe o anúncio cartoon do
     * vencedor
     */
    /**
     * Bloqueia a mesa com uma sobreposição escura e exibe o anúncio cartoon do
     * vencedor
     */
    public void exibirFimDeJogo(String nomeVencedor) {
        StackPane blackout = new StackPane();
        blackout.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        // Força o painel escuro a ocupar os 950x720 pixels da tela inteira do
        // AnchorPane
        AnchorPane.setTopAnchor(blackout, 0.0);
        AnchorPane.setBottomAnchor(blackout, 0.0);
        AnchorPane.setLeftAnchor(blackout, 0.0);
        AnchorPane.setRightAnchor(blackout, 0.0);

        VBox painelVitoria = new VBox(20);
        painelVitoria.setAlignment(Pos.CENTER);

        Label labelTrofeu = new Label("🏆");
        labelTrofeu.setFont(Font.font("Arial", 65));

        Label labelTitulo = new Label("FIM DE JOGO!");
        labelTitulo.setFont(Font.font("Arial Black", FontWeight.BOLD, 36));
        labelTitulo.setStyle("-fx-text-fill: #f1c40f;");

        Label labelAnuncio = new Label(nomeVencedor.toUpperCase() + " VENCEU A PARTIDA!");
        labelAnuncio.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 22));
        labelAnuncio.setStyle("-fx-text-fill: white;");

        Button btnSair = criarBotaoCorEmbutido("FECHAR JOGO", "#e74c3c");
        btnSair.setPrefSize(160, 45);
        btnSair.setOnAction(e -> stage.close());

        painelVitoria.getChildren().addAll(labelTrofeu, labelTitulo, labelAnuncio, btnSair);
        blackout.getChildren().add(painelVitoria);

        // Adiciona o painel por cima de todos os outros elementos do layout absoluto
        layoutMesa.getChildren().add(blackout);
    }

    /**
     * Exibe botões no tapete central com os nomes dos oponentes para a mecânica de
     * Troca de Mão
     */
    public void mostrarPainelTrocaMao(List<String> nomesOponentes,
            java.util.function.Consumer<String> aoSelecionarOponente) {
        HBox containerOponentes = new HBox(12);
        containerOponentes.setAlignment(Pos.CENTER);

        // Rótulo indicativo rápido
        Label labelInstrucao = new Label("TROCAR COM:");
        labelInstrucao.setFont(Font.font("Arial Black", FontWeight.BOLD, 11));
        labelInstrucao.setStyle("-fx-text-fill: #f1c40f;");
        containerOponentes.getChildren().add(labelInstrucao);

        for (String nomeCompleto : nomesOponentes) {
            // Limpa o texto de cartas para pegar apenas o nome limpo do oponente
            String nomeLimpo = nomeCompleto.split(" \\(")[0];

            Button btnOponente = criarBotaoCorEmbutido(nomeLimpo.toUpperCase(), "#2c3e50");
            btnOponente.setPrefWidth(100);
            btnOponente.setOnAction(e -> aoSelecionarOponente.accept(nomeLimpo));

            containerOponentes.getChildren().add(btnOponente);
        }

        // Substitui temporariamente o centro do tapete pelos botões de escolha
        HBox tapete = centroMesa;
        tapete.getChildren().clear();
        tapete.getChildren().add(containerOponentes);
    }

    public void animarPassagemTurnoCartas(Runnable aoTerminar) {
        List<Node> cartas = new ArrayList<>(containerMaoJogador.getChildren());
        if (cartas.isEmpty()) {
            aoTerminar.run();
            return;
        }

        // Ponto central para onde todas as cartas vão convergir
        double centroX = containerMaoJogador.getWidth() / 2.0;
        ParallelTransition recolherCartas = new ParallelTransition();

        // 1. Junta todas as cartas no meio do container
        for (Node carta : cartas) {
            double atualX = carta.getBoundsInParent().getMinX() + (carta.getBoundsInParent().getWidth() / 2.0);
            double deslocamentoX = centroX - atualX;

            TranslateTransition tt = new TranslateTransition(Duration.millis(300), carta);
            tt.setToX(deslocamentoX);
            recolherCartas.getChildren().add(tt);
        }

        recolherCartas.setOnFinished(e -> {
            VBox painelDestino = painelOponente5;
            if (this.totalJogadores == 2) {
                painelDestino = painelOponente3;
            }
            javafx.geometry.Point2D posicaoDestinoGlobal = painelDestino.localToScene(0, 0);

            // Transfere as cartas para o layoutMesa para flutuarem livres de clipping
            ParallelTransition viagemDeCartas = new ParallelTransition();
            for (Node carta : cartas) {
                javafx.geometry.Point2D posCartaGlobal = carta.localToScene(0, 0);

                containerMaoJogador.getChildren().remove(carta);
                layoutMesa.getChildren().add(carta);

                AnchorPane.setLeftAnchor(carta, posCartaGlobal.getX());
                AnchorPane.setTopAnchor(carta, posCartaGlobal.getY());

                // Reseta a translação local acumulada do recolhimento
                carta.setTranslateX(0);
                carta.setTranslateY(0);

                // Transforma a carta em verso cinza/azul cartoon
                if (carta instanceof StackPane) {
                    StackPane st = (StackPane) carta;
                    st.getChildren().clear();
                    aplicarEstiloVersoCarta(st);
                }

                // Calcula a distância física até o painelDestino
                double deltaX = posicaoDestinoGlobal.getX() - posCartaGlobal.getX() + 25;
                double deltaY = posicaoDestinoGlobal.getY() - posCartaGlobal.getY() + 25;

                TranslateTransition mover = new TranslateTransition(Duration.millis(400), carta);
                mover.setToX(deltaX);
                mover.setToY(deltaY);

                FadeTransition sumir = new FadeTransition(Duration.millis(350), carta);
                sumir.setToValue(0.0);

                viagemDeCartas.getChildren().addAll(mover, sumir);
            }

            viagemDeCartas.setOnFinished(ev -> {
                for (Node carta : cartas) {
                    layoutMesa.getChildren().remove(carta);
                    AnchorPane.clearConstraints(carta);
                    carta.setOpacity(1.0); // Restaura opacidade original
                }
                aoTerminar.run(); // Dispara a rotação da mesa no controller
            });

            viagemDeCartas.play();
        });

        recolherCartas.play();
    }

    /**
     * Limpa botões temporários de escolha do tapete e restaura a Fuça e o Descarte
     * normais
     */
    public void limparPainelCentro() {
        Platform.runLater(() -> {
            centroMesa.getChildren().clear();
            // Reconstrói a Fuça colocada no bloco original
            VBox blocoFuca = new VBox(8);
            blocoFuca.setAlignment(Pos.CENTER);
            blocoFuca.getChildren().addAll(botaoFuca, labelContadorFuca);

            centroMesa.getChildren().addAll(blocoFuca, containerDescarte);
        });
    }

    public Button getBotaoFuca() {
        return botaoFuca;
    }

    public HBox getContainerMaoJogador() {
        return containerMaoJogador;
    }

    public VBox getPainelOponente1() {
        return painelOponente1;
    }

    public VBox getPainelOponente2() {
        return painelOponente2;
    }

    public VBox getPainelOponente3() {
        return painelOponente3;
    }

    public VBox getPainelOponente4() {
        return painelOponente4;
    }

    public VBox getPainelOponente5() {
        return painelOponente5;
    }

    // Modifique este método para retornar apenas o ScrollPane das cartas
    public Node getPainelJogadorAtual() {
        return scrollMaoJogador;
    }

    /**
     * Anima uma carta individual da mão deslizando até a pilha de descarte central
     */
    /**
     * Anima uma carta individual da mão deslizando até a pilha de descarte central
     */
    public void animarCartaParaDescarte(Node cartaNode, Runnable aoTerminar) {
        // 1. Calcula as posições globais atuais na tela antes de remover do contêiner
        javafx.geometry.Point2D posicaoCartaGlobal = cartaNode.localToScene(0, 0);
        javafx.geometry.Point2D posicaoDescarteGlobal = containerDescarte.localToScene(0, 0);

        // 2. Transfere a carta do container da mão para o layout principal (root
        // AnchorPane)
        // para que ela fique por cima de todos os painéis e livre de qualquer
        // corte/clipping de scroll
        containerMaoJogador.getChildren().remove(cartaNode);
        layoutMesa.getChildren().add(cartaNode);

        // 3. Posiciona a carta de forma absoluta no AnchorPane na exata coordenada de
        // cena onde estava
        AnchorPane.setLeftAnchor(cartaNode, posicaoCartaGlobal.getX());
        AnchorPane.setTopAnchor(cartaNode, posicaoCartaGlobal.getY());

        // Resetamos o translate de hover pois a carta agora está fixada de forma
        // absoluta na cena
        cartaNode.setTranslateX(0);
        cartaNode.setTranslateY(0);

        // 4. Descobre o deslocamento necessário das coordenadas da carta até o descarte
        // no AnchorPane
        double deltaX = posicaoDescarteGlobal.getX() - posicaoCartaGlobal.getX();
        double deltaY = posicaoDescarteGlobal.getY() - posicaoCartaGlobal.getY();

        // 5. Configura a transição de movimento suave
        TranslateTransition transicao = new TranslateTransition(Duration.millis(300), cartaNode);
        transicao.setToX(deltaX);
        transicao.setToY(deltaY);

        // Adiciona um leve efeito de rotação para parecer um descarte real
        RotateTransition rotacao = new RotateTransition(Duration.millis(300), cartaNode);
        rotacao.setToAngle(new java.util.Random().nextInt(20) - 10);

        ParallelTransition animacaoCompleta = new ParallelTransition(cartaNode, transicao, rotacao);

        animacaoCompleta.setOnFinished(e -> {
            // Remove a carta do painel raiz
            layoutMesa.getChildren().remove(cartaNode);
            AnchorPane.clearConstraints(cartaNode);

            // Reseta as translações para a carta encaixar de forma estável no descarte
            cartaNode.setTranslateX(0);
            cartaNode.setTranslateY(0);
            cartaNode.setRotate(0);

            // Limpa o descarte e insere a carta nova fisicamente lá
            containerDescarte.getChildren().clear();
            containerDescarte.getChildren().add(cartaNode);

            // Executa a lógica de negócio do controller
            aoTerminar.run();
        });

        animacaoCompleta.play();
    }

    public void animarCompraCarta(Runnable aoTerminar) {
        Platform.runLater(() -> {
            // 1. Calcula as posições globais da Fuça e o destino (centro da mão do jogador)
            javafx.geometry.Point2D posicaoFucaGlobal = botaoFuca.localToScene(0, 0);
            
            // Centraliza o destino no meio do containerMaoJogador
            double centroX = containerMaoJogador.getWidth() / 2.0;
            javafx.geometry.Point2D posicaoMaoGlobal = containerMaoJogador.localToScene(centroX, 20);

            // 2. Cria a carta representativa (verso)
            StackPane cartaVisual = criarComponenteCartaVerso();

            // 3. Adiciona temporariamente a carta no layout principal por cima de tudo
            layoutMesa.getChildren().add(cartaVisual);
            AnchorPane.setLeftAnchor(cartaVisual, posicaoFucaGlobal.getX());
            AnchorPane.setTopAnchor(cartaVisual, posicaoFucaGlobal.getY());

            // 4. Calcula o vetor de translação exato no AnchorPane
            double deltaX = posicaoMaoGlobal.getX() - posicaoFucaGlobal.getX() - 37.5; // Offset 75 / 2 = 37.5
            double deltaY = posicaoMaoGlobal.getY() - posicaoFucaGlobal.getY();

            // 5. Configura a transição de voo da carta da Fuça para a mão
            TranslateTransition transicao = new TranslateTransition(Duration.millis(320), cartaVisual);
            transicao.setToX(deltaX);
            transicao.setToY(deltaY);

            // Efeito suave de rotação durante a compra
            RotateTransition rotacao = new RotateTransition(Duration.millis(320), cartaVisual);
            rotacao.setToAngle(new java.util.Random().nextInt(30) - 15);

            ParallelTransition animacaoCompleta = new ParallelTransition(cartaVisual, transicao, rotacao);
            animacaoCompleta.setOnFinished(e -> {
                // Remove a carta do painel raiz ao pousar
                layoutMesa.getChildren().remove(cartaVisual);
                AnchorPane.clearConstraints(cartaVisual);
                
                // Dispara o callback para prosseguir com a lógica e avanço de turno
                aoTerminar.run();
            });

            animacaoCompleta.play();
        });
    }

    public void atualizarLogs(List<String> logs) {
        Platform.runLater(() -> {
            containerLogs.getChildren().clear();
            int inicio = Math.max(0, logs.size() - 50);
            for (int i = inicio; i < logs.size(); i++) {
                String logOriginal = logs.get(i);
                String corHex = "#bdc3c7";
                String logTratado = logOriginal;

                if (logOriginal.startsWith("[JOGADA]")) {
                    corHex = "#f1c40f";
                    logTratado = logOriginal.replace("[JOGADA]", "").trim();
                } else if (logOriginal.startsWith("[COMPRA]")) {
                    corHex = "#3498db";
                    logTratado = logOriginal.replace("[COMPRA]", "").trim();
                } else if (logOriginal.startsWith("[EFEITO]")) {
                    corHex = "#2ecc71";
                    logTratado = logOriginal.replace("[EFEITO]", "").trim();
                } else if (logOriginal.startsWith("[PENALIDADE]") || logOriginal.startsWith("[AVISO]")) {
                    corHex = "#e74c3c";
                    logTratado = logOriginal.replace("[PENALIDADE]", "").replace("[AVISO]", "").trim();
                } else if (logOriginal.startsWith("[SISTEMA]") || logOriginal.startsWith("[INFO]")) {
                    corHex = "#bdc3c7";
                    logTratado = logOriginal.replace("[SISTEMA]", "").replace("[INFO]", "").trim();
                } else if (logOriginal.startsWith("[DEBUG]")) {
                    continue; // Omitir debugs internos na mesa do jogo
                }

                Label lbl = new Label(logTratado);
                lbl.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, 10));
                lbl.setStyle("-fx-text-fill: " + corHex + "; -fx-wrap-text: true;");
                containerLogs.getChildren().add(lbl);
            }
        });
    }
}