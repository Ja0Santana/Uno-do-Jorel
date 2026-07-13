package controller;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import models.Carta;
import models.Jogador;
import models.enums.Cor;
import models.enums.TipoCarta;
import service.GerenciadorJogo;
import view.TelaCadastroView;
import view.TelaMesaView;

import java.util.ArrayList;
import java.util.List;

public class JogoFxController {

    private final TelaCadastroView telaCadastro;
    private TelaMesaView telaMesa;
    private GerenciadorJogo gerenciador;

    public JogoFxController(TelaCadastroView telaCadastro) {
        this.telaCadastro = telaCadastro;
        configurarAcoes();
    }

    private void configurarAcoes() {
        telaCadastro.getBotaoJogar().setOnAction(e -> processarCadastroJogadores());
    }

    private void processarCadastroJogadores() {
        List<TextField> campos = telaCadastro.getCamposNomes();
        List<Label> erros = telaCadastro.getLabelsErros();
        List<Jogador> jogadoresIniciais = new ArrayList<>();

        boolean temErro = false;

        for (int i = 0; i < campos.size(); i++) {
            TextField campo = campos.get(i);
            Label labelErro = erros.get(i);
            String nome = campo.getText().trim();

            if (nome.isEmpty()) {
                labelErro.setVisible(true);
                labelErro.setManaged(true);

                if (!campo.getStyle().contains("-fx-border-color: #e74c3c;")) {
                    campo.setStyle(campo.getStyle().replace("-fx-border-color: #bdc3c7;", "-fx-border-color: #e74c3c;"));
                }
                temErro = true;
            } else {
                // Instancia o objeto Jogador real esperado pelo seu service
                jogadoresIniciais.add(new Jogador(nome));
            }
        }

        if (temErro) {
            return;
        }

        iniciarPartidaGeral(jogadoresIniciais);
    }

    private void iniciarPartidaGeral(List<Jogador> jogadores) {
        System.out.println("[SISTEMA] Inicializando o GerenciadorJogo com o motor real...");

        // 1. Instancia o seu motor de regras real com os jogadores validados
        this.gerenciador = new GerenciadorJogo(jogadores);

        // 2. Instancia a tela da mesa usando o Stage atual
        this.telaMesa = new TelaMesaView(telaCadastro.getStage());

        // 3. Vincula a ação de clicar no monte de compras (Fuça)
        this.telaMesa.getBotaoFuca().setOnAction(e -> processarCliqueFuca());

        // 4. Renderiza a mesa com os dados reais do primeiro turno
        atualizarInterfaceMesa();
    }

    private void processarCliqueFuca() {
        Jogador jogadorAtual = gerenciador.getFila().getJogadorAtual();
        System.out.println("[INTERAÇÃO] " + jogadorAtual.getNome() + " clicou para fuçar.");

        // 1. Executa a animação de voo da carta saindo da Fuça e indo para o baralho do jogador
        telaMesa.animarCompraCarta(() -> {
            
            // 2. Quando o voo terminar, aplica a compra no modelo
            gerenciador.aplicarFucar(jogadorAtual);
            
            // 3. Finaliza a vez e segue para a checagem de status da partida (esconder mão, confirmar e girar)
            gerenciador.finalizarTurno();
            checarStatusPartida(jogadorAtual);
            
        });
    }


    private void atualizarInterfaceMesa() {
        Jogador jogadorAtual = gerenciador.getFila().getJogadorAtual();

        String nomeAtual = jogadorAtual.getNome();
        int humorAtual = jogadorAtual.getHumor();
        String humorTraduzido = gerenciador.tradutorHumor(jogadorAtual);

        int qtdFuca = gerenciador.getTamanhoFuca();
        Carta cartaTopo = gerenciador.getTopoDescarte();
        String topoDescarte;
        if (cartaTopo.getCor() == models.enums.Cor.PRETO) {
            topoDescarte = "[" + gerenciador.getCorAtivaGlobal() + " " + cartaTopo.getTipo() + "]";
        } else {
            topoDescarte = cartaTopo.toString();
        }

        // Monta a lista de strings com a mão do jogador atual
        List<String> cartasMaoStr = new ArrayList<>();
        for (Carta c : jogadorAtual.getMao()) {
            cartasMaoStr.add(c.toString());
        }

        // Monta a lista de strings com as informações de todos os jogadores (Nome + Qtd Cartas)
        List<String> todosJogadoresStr = new ArrayList<>();
        for (int i = 0; i < gerenciador.getFila().getTotalJogadores(); i++) {
            Jogador j = gerenciador.getFila().getJogadorPorIndice(i);
            todosJogadoresStr.add(j.getNome() + " (" + j.getMao().size() + " CARTAS)");
        }

        // 2. Envia os dados estruturados para a View ordenar os assentos na tela
        telaMesa.atualizarMesaOrdenada(
                nomeAtual,
                humorAtual,
                humorTraduzido,
                cartasMaoStr,
                todosJogadoresStr,
                topoDescarte,
                qtdFuca
        );

        // Destaca visualmente o jogador do turno na mesa
        telaMesa.destacarJogadorTurno(nomeAtual);

        // Atualiza a mini tela de logs de eventos
        telaMesa.atualizarLogs(gerenciador.getLogsEventos());

        // 3. Vincula novamente as ações de clique e a animação individual de descarte
        configurarCliquesCartasMesa(jogadorAtual.getMao());
    }

    /**
     * Vincula cada componente visual de carta ao método de descarte passando o objeto original
     */
    private void configurarCliquesCartasMesa(List<Carta> cartasMao) {
        // Captura a lista de nós visuais que a View acabou de desenhar na mão
        List<javafx.scene.Node> cartasVisuais = telaMesa.getContainerMaoJogador().getChildren();

        // Garante que o tamanho das listas bate para não gerar IndexOutOfBoundsException
        int limite = Math.min(cartasMao.size(), cartasVisuais.size());

        for (int i = 0; i < limite; i++) {
            Carta cartaDados = cartasMao.get(i);
            javafx.scene.Node cartaVisual = cartasVisuais.get(i);

            // Configura o evento de clique na carta física da base
            cartaVisual.setOnMouseClicked(event -> {

                // 1. Valida se a jogada é permitida pelas regras do Uno
                if (gerenciador.isJogadaValida(cartaDados)) {

                    // 2. Executa a animação da carta voando e girando até o descarte
                    telaMesa.animarCartaParaDescarte(cartaVisual, () -> {

                        // 3. CALLBACK: Executa o processamento de regras, threads e troca de turno
                        // apenas quando a animação de deslize chegar ao fim
                        processarDescarteCarta(cartaDados);

                    });

                } else {
                    System.out.println("[AVISO] Jogada inválida! A carta " + cartaDados + " não combina com a mesa.");
                }
            });
        }
    }

    /**
     * Converte o Enum de cor e tipo da sua classe Carta em strings amigáveis para a estilização CSS
     */
    private String formatarCartaParaTexto(Carta carta) {
        if (carta.getCor() == Cor.PRETO) {
            return carta.getTipo().toString(); // Retorna "BLOQUEIO", "COMPRA_QUATRO", etc.
        }

        // Ex: "Verde", "Azul"
        String corNome = carta.getCor().toString().toLowerCase();
        corNome = corNome.substring(0, 1).toUpperCase() + corNome.substring(1);

        String tipoNome = carta.getTipo().toString();

        // CORREÇÃO: Remove a palavra "NUMERO_" ou o prefixo "N_" para deixar apenas o número limpo
        if (tipoNome.startsWith("NUMERO_")) {
            tipoNome = tipoNome.replace("NUMERO_", "");
        } else if (tipoNome.startsWith("N_")) {
            tipoNome = tipoNome.replace("N_", "");
        }

        return corNome + " " + tipoNome;
    }

    private void processarDescarteCarta(Carta cartaAlvo) {
        if (!gerenciador.isJogadaValida(cartaAlvo)) {
            System.out.println("[AVISO] Jogada inválida! A carta " + cartaAlvo + " não combina com a mesa.");
            return;
        }

        Jogador jogadorAtual = gerenciador.getFila().getJogadorAtual();

        if (cartaAlvo.getCor() == Cor.PRETO) {
            telaMesa.mostrarPainelEscolhaCor(corEscolhida -> {
                int escolhaCorNum = 1;
                if (corEscolhida == Cor.VERDE) escolhaCorNum = 2;
                else if (corEscolhida == Cor.VERMELHO) escolhaCorNum = 3;

                final int corNum = escolhaCorNum;

                if (cartaAlvo.getTipo() == TipoCarta.TROCA_MAO) {
                    List<String> oponentesLista = obterNomesOponentes(jogadorAtual.getNome());
                    telaMesa.mostrarPainelTrocaMao(oponentesLista, nomeAlvoEscolhido -> {
                        telaMesa.limparPainelCentro();
                        new Thread(() -> {
                            try {
                                int indiceAlvo = 0;
                                for (int i = 0; i < gerenciador.getFila().getTotalJogadores(); i++) {
                                    if (gerenciador.getFila().getJogadorPorIndice(i).getNome().equalsIgnoreCase(nomeAlvoEscolhido)) {
                                        indiceAlvo = i;
                                        break;
                                    }
                                }

                                String inputSimulado = corNum + "\n1\n" + indiceAlvo + "\n";
                                simularEntradaConsole(inputSimulado);
                                gerenciador.realizarJogada(jogadorAtual, cartaAlvo);
                                simularEntradaConsole("");

                                Platform.runLater(() -> checarStatusPartida(jogadorAtual));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }).start();
                    });
                } else {
                    telaMesa.limparPainelCentro();
                    new Thread(() -> {
                        try {
                            String inputSimulado = corNum + "\n";
                            simularEntradaConsole(inputSimulado);
                            gerenciador.realizarJogada(jogadorAtual, cartaAlvo);
                            simularEntradaConsole("");

                            Platform.runLater(() -> checarStatusPartida(jogadorAtual));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }).start();
                }
            });
            return;
        }

        // Cartas Coloridas Comuns
        new Thread(() -> {
            try {
                gerenciador.realizarJogada(jogadorAtual, cartaAlvo);
                Platform.runLater(() -> checarStatusPartida(jogadorAtual));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Anima a rotação da mesa durante a jogada
     * @param aoTerminar Runnable a ser executado ao final da animação
     */
    /**
     * Executa a animação de rotação circular dos painéis da mesa no sentido correto
     */
    private void animarRotacaoMesa(Runnable aoTerminar) {
        // Captura os nós reais da View através dos getters
        javafx.scene.Node p0 = telaMesa.getPainelJogadorAtual();
        javafx.scene.Node p1 = telaMesa.getPainelOponente1();
        javafx.scene.Node p2 = telaMesa.getPainelOponente2();
        javafx.scene.Node p3 = telaMesa.getPainelOponente3();
        javafx.scene.Node p4 = telaMesa.getPainelOponente4();
        javafx.scene.Node p5 = telaMesa.getPainelOponente5();

        javafx.animation.ParallelTransition transicaoGlobal = new javafx.animation.ParallelTransition();

        int total = gerenciador.getFila().getTotalJogadores();

        if (total == 2) {
            transicaoGlobal.getChildren().addAll(
                    criarMovimento(p0, 285, -465),
                    criarMovimento(p3, -285, 465)
            );
        } else if (total == 3) {
            transicaoGlobal.getChildren().addAll(
                    criarMovimento(p0, 640, -230),
                    criarMovimento(p5, -710, 0),
                    criarMovimento(p1, 70, 230)
            );
        } else if (total == 4) {
            transicaoGlobal.getChildren().addAll(
                    criarMovimento(p0, 640, -230),
                    criarMovimento(p5, -355, -235),
                    criarMovimento(p3, -355, 235),
                    criarMovimento(p1, 70, 230)
            );
        } else if (total == 5) {
            transicaoGlobal.getChildren().addAll(
                    criarMovimento(p0, 640, -230),
                    criarMovimento(p5, -170, -235),
                    criarMovimento(p4, -370, 0),
                    criarMovimento(p2, -170, 235),
                    criarMovimento(p1, 70, 230)
            );
        } else {
            transicaoGlobal.getChildren().addAll(
                    criarMovimento(p0, 640, -230),
                    criarMovimento(p5, -170, -235),
                    criarMovimento(p4, -185, 0),
                    criarMovimento(p3, -185, 0),
                    criarMovimento(p2, -170, 235),
                    criarMovimento(p1, 70, 230)
            );
        }

        // Quando o movimento terminar, resetamos os deslocamentos físicos (Translate)
        // para que a View possa renderizar os novos textos nas posições estáveis
        transicaoGlobal.setOnFinished(e -> {
            p0.setTranslateX(0); p0.setTranslateY(0);
            p1.setTranslateX(0); p1.setTranslateY(0);
            p2.setTranslateX(0); p2.setTranslateY(0);
            p3.setTranslateX(0); p3.setTranslateY(0);
            p4.setTranslateX(0); p4.setTranslateY(0);
            p5.setTranslateX(0); p5.setTranslateY(0);
            aoTerminar.run(); // Avança para a atualização da interface
        });

        transicaoGlobal.play();
    }

    private javafx.animation.TranslateTransition criarMovimento(javafx.scene.Node no, double destinoX, double destinoY) {
        javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(600), no);
        tt.setToX(destinoX);
        tt.setToY(destinoY);
        return tt;
    }

    /**
     * Métodos auxiliares de isolamento criados para manter o código limpo e reusável
     */

    private void simularEntradaConsole(String comando) throws Exception {
        if (comando.isEmpty()) {
            System.setIn(System.in);
            return;
        }
        System.setIn(new java.io.ByteArrayInputStream(comando.getBytes()));
        java.lang.reflect.Field campoScanner = GerenciadorJogo.class.getDeclaredField("scanner");
        campoScanner.setAccessible(true);
        campoScanner.set(gerenciador, new java.util.Scanner(System.in));
    }

    private List<String> obterNomesOponentes(String nomeAtual) {
        List<String> oponentes = new ArrayList<>();
        int total = gerenciador.getFila().getTotalJogadores();
        for (int i = 0; i < total; i++) {
            Jogador oponente = gerenciador.getFila().getJogadorPorIndice(i);
            if (!oponente.getNome().equals(nomeAtual)) {
                oponentes.add(oponente.getNome() + " (" + oponente.getMao().size() + " cartas)");
            }
        }
        return oponentes;
    }

    /**
     * Cria uma caixa de diálogo modal com botões coloridos para o jogador escolher a nova cor do jogo
     */
    private Cor exibirJanelaEscolhaCor() {
        Dialog<Cor> dialog = new Dialog<>();
        dialog.setTitle("Escolha a Nova Cor");
        dialog.setHeaderText("Qual cor você deseja ativar no jogo?");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(telaMesa.getContainerMaoJogador().getScene().getWindow());

        // Botões coloridos estilizados (Apenas as cores reais do jogo)
        Button btnAzul = criarBotaoCorJanela("AZUL", "#2980b9");
        Button btnVerde = criarBotaoCorJanela("VERDE", "#27ae60");
        Button btnVermelho = criarBotaoCorJanela("VERMELHO", "#c0392b");

        // Mantém apenas os 3 botões na caixa horizontal
        HBox boxBotoes = new HBox(15, btnAzul, btnVerde, btnVermelho);
        boxBotoes.setPadding(new Insets(20));
        boxBotoes.setAlignment(Pos.CENTER);

        dialog.getDialogPane().setContent(boxBotoes);

        // Mapeia os cliques para fechar o diálogo retornando a cor correta
        btnAzul.setOnAction(e -> dialog.setResult(Cor.AZUL));
        btnVerde.setOnAction(e -> dialog.setResult(Cor.VERDE));
        btnVermelho.setOnAction(e -> dialog.setResult(Cor.VERMELHO));

        // Exibe a janela e aguarda o clique do usuário de forma síncrona na UI
        dialog.showAndWait();

        return dialog.getResult() != null ? dialog.getResult() : Cor.AZUL;
    }

    private Button criarBotaoCorJanela(String nome, String corHex) {
        Button btn = new Button(nome);
        btn.setPrefSize(110, 50);
        btn.setStyle(
                "-fx-background-color: " + corHex + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-font-size: 12px;" +
                        "-fx-border-color: #ffffff, #2c3e50;" +
                        "-fx-border-width: 3px, 1px;" +
                        "-fx-border-radius: 5px, 6px;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }

    /**
     * Verifica se o jogador venceu ou se o jogo deve continuar
     */
    private void checarStatusPartida(Jogador jogadorAnterior) {
        // 1. Se a mão do jogador que acabou de jogar está vazia, decreta fim de jogo
        if (jogadorAnterior.getMao().isEmpty()) {
            telaMesa.exibirFimDeJogo(jogadorAnterior.getNome());
            return;
        }

        // Captura o próximo jogador da vez
        Jogador proximo = gerenciador.getFila().getJogadorAtual();

        // 2. Executa a primeira etapa: Recolhe e esconde as cartas na base
        telaMesa.animarPassagemTurnoCartas(() -> {

            // 3. Exibe o prompt de privacidade do jogo local
            telaMesa.exibirConfirmacaoProximoTurno(proximo.getNome(), () -> {

                // 4. Executa a segunda etapa: Gira o carrossel dos oponentes
                animarRotacaoMesa(() -> {

                    // 5. Etapa final: Atualiza a interface e faz a nova mão se revelar
                    atualizarInterfaceMesa();

                });

            });
        });
    }
}