package service;

import infrastructure.FilaJogadores;
import infrastructure.PilhaCartas;
import models.Carta;
import models.Jogador;
import models.enums.Cor;
import models.enums.TipoCarta;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class GerenciadorJogo {
    private PilhaCartas fuca;
    private PilhaCartas descarte;
    private FilaJogadores fila;
    private Cor corAtivaGlobal;
    private int contadorJogadas;
    private int contadorRodadas;
    private Scanner scanner;
    private final List<String> logsEventos = new java.util.ArrayList<>();

    public GerenciadorJogo(List<Jogador> jogadoresIniciais) {
        this.fuca = new PilhaCartas();
        this.descarte = new PilhaCartas();
        this.fila = new FilaJogadores(jogadoresIniciais);
        this.contadorJogadas = 0;
        this.contadorRodadas = 0;
        this.scanner = new Scanner(System.in);

        inicializarJogo();
    }

    public void registrarLog(String log) {
        logsEventos.add(log);
        System.out.println(log);
    }

    public List<String> getLogsEventos() {
        return new java.util.ArrayList<>(logsEventos);
    }

    private void inicializarJogo() {
        gerarBaralho();
        this.fuca.embaralhar();

        for (int i = 0; i < fila.getTotalJogadores(); i++) {
            Jogador jogador = fila.getJogadorPorIndice(i);
            for (int c = 0; c < 7; c++) {
                jogador.addCarta(fuca.pop());
            }
            jogador.recalibrarHumor();
        }

        Carta cartaInicial = fuca.pop();
        while (cartaInicial.getCor() == Cor.PRETO) {
            fuca.push(cartaInicial);
            fuca.embaralhar();
            cartaInicial = fuca.pop();
        }
        this.descarte.push(cartaInicial);
        this.corAtivaGlobal = cartaInicial.getCor();
    }

    private void gerarBaralho() {
        String caminhoAdaptado = "baralho";
        try {
            java.io.File localJar = new java.io.File(GerenciadorJogo.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            java.io.File arquivoBaralho = new java.io.File(localJar.getParentFile(), "baralho");
            if (!arquivoBaralho.exists()) {
                arquivoBaralho = new java.io.File(localJar.getParentFile().getParentFile(), "baralho");
            }
            if (!arquivoBaralho.exists()) {
                arquivoBaralho = new java.io.File(localJar.getParentFile().getParentFile().getParentFile(), "baralho");
            }
            if (arquivoBaralho.exists()) {
                caminhoAdaptado = arquivoBaralho.getAbsolutePath();
            } else {
                caminhoAdaptado = Path.of("baralho").toAbsolutePath().toString();
            }
        } catch (Exception e) {
            caminhoAdaptado = Path.of("baralho").toAbsolutePath().toString();
        }

        try (BufferedReader br = new BufferedReader(new FileReader(caminhoAdaptado))) {
            String linha;

            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linha.split(",");

                int quantidade = Integer.parseInt(partes[0].trim());
                Cor cor = Cor.valueOf(partes[1].trim());
                TipoCarta tipo = TipoCarta.valueOf(partes[2].trim());

                for (int i = 0; i < quantidade; i++) {
                    fuca.push(new Carta(cor, tipo));
                }
            }

            registrarLog("[SISTEMA] Baralho de " + fuca.getTamanho() + " cartas carregado com sucesso via TXT.");

        } catch (IOException e) {
            registrarLog("[ERRO] Nao foi possivel ler o arquivo baralho.txt. O jogo nao pôde ser iniciado.");
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            registrarLog("[ERRO] Erro de sintaxe no TXT. Verifique se os nomes das cores ou tipos estao corretos.");
            e.printStackTrace();
        }
    }

    public boolean isJogadaValida(Carta cartaAlvo) {
        Carta topo = descarte.peek();

        if (cartaAlvo.getCor() == Cor.PRETO) {
            return true;
        }

        if (topo.getCor() == Cor.PRETO) {
            return cartaAlvo.getCor() == this.corAtivaGlobal;
        }

        if (cartaAlvo.getCor() == topo.getCor() || cartaAlvo.getTipo() == topo.getTipo()) {
            return true;
        }

        return false;
    }

    private Carta puxarCartaDoFuca() {
        if (fuca.isEmpty()) {
            executarReciclagemBaralho();
        }
        return fuca.pop();
    }


    public void aplicarFucar(Jogador jogador) {
        int quantidadeCompras = 1;

        if (jogador.getHumor() > 8) {
            quantidadeCompras = 2;
            registrarLog("[AVISO] " + jogador.getNome() + " esta muito irritado! Compra duplicada.");
        }

        for (int i = 0; i < quantidadeCompras; i++) {
            Carta comprada = puxarCartaDoFuca();
            jogador.addCarta(comprada);
            registrarLog("[COMPRA] " + jogador.getNome() + " comprou uma carta.");
        }

        jogador.recalibrarHumor();
    }

    public void realizarJogada(Jogador jogador, Carta carta) {
        jogador.removeCarta(carta);
        descarte.push(carta);
        this.corAtivaGlobal = carta.getCor();
        registrarLog("[JOGADA] " + jogador.getNome() + " jogou: " + carta);

        if (carta.getCor() == Cor.PRETO) {
            solicitarEscolhaDeCor();
            processarEfeitoEspecial(carta.getTipo(), jogador);
        } else {
            jogador.recalibrarHumor();
            finalizarTurno();
        }
    }

    private void solicitarEscolhaDeCor() {
        System.out.println("Escolha a nova cor do jogo: (1-AZUL, 2-VERDE, 3-VERMELHO)");
        int escolha = scanner.nextInt();
        if (escolha == 2) this.corAtivaGlobal = Cor.VERDE;
        else if (escolha == 3) this.corAtivaGlobal = Cor.VERMELHO;
        else this.corAtivaGlobal = Cor.AZUL;
    }

    private void processarEfeitoEspecial(TipoCarta tipo, Jogador jogador) {
        if (tipo == TipoCarta.COMPRA_DOIS) {
            aplicarCompraDois();
        } else if (tipo == TipoCarta.PERDAO) {
            aplicarPerdao(jogador);
        } else if (tipo == TipoCarta.BIRRA_DO_JOREL) {
            aplicarBirraDoJorel();
        } else if (tipo == TipoCarta.TROCA_MAO) {
            aplicarTrocaMao();
        }
    }

    private void aplicarCompraDois() {
        Jogador alvo = fila.verProximoJogador();
        int cartasParaComprar = 2;

        if (alvo.getHumor() > 8) {
            cartasParaComprar = 4;
            registrarLog("[PENALIDADE] Compra Duplicada! Humor de " + alvo.getNome() + " e maior que 8.");
        }

        for (int i = 0; i < cartasParaComprar; i++) {
            alvo.addCarta(puxarCartaDoFuca());
        }
        alvo.recalibrarHumor();
        registrarLog("[EFEITO] [COMPRA DOIS] " + alvo.getNome() + " comprou " + cartasParaComprar + " cartas e perdeu a vez!");

        fila.avancarTurno(2);
        processarFimDeTurno();
    }

    private void aplicarPerdao(Jogador jogador) {
        registrarLog("[DEBUG] Aplicando Perdão para: " + jogador.getNome());
        registrarLog("[DEBUG] Mão antes do Perdão: " + jogador.getMao().size() + " cartas.");
        jogador.addPerdao();
        jogador.recalibrarHumor();
        registrarLog("[DEBUG] Mão pós recalibrarHumor: " + jogador.getMao().size() + " cartas.");
        registrarLog("[DEBUG] Humor final calculado: " + jogador.getHumor());
        registrarLog("[EFEITO] [PERDÃO] O humor de " + jogador.getNome() + " diminuiu para " + jogador.getHumor() + "!");

        finalizarTurno();
    }

    private void aplicarBirraDoJorel() {
        Jogador alvo = fila.getJogadorPorIndice(0);
        int menorQuantidade = alvo.getMao().size();

        for (int i = 1; i < fila.getTotalJogadores(); i++) {
            Jogador temp = fila.getJogadorPorIndice(i);
            if (temp.getMao().size() < menorQuantidade) {
                menorQuantidade = temp.getMao().size();
                alvo = temp;
            }
        }

        int cartasParaComprar = 3;
        if (alvo.getHumor() > 8) {
            cartasParaComprar = 6;
            registrarLog("[PENALIDADE] Birra Duplicada! Humor de " + alvo.getNome() + " e maior que 8.");
        }

        for (int i = 0; i < cartasParaComprar; i++) {
            alvo.addCarta(puxarCartaDoFuca());
        }
        alvo.recalibrarHumor();
        registrarLog("[EFEITO] [BIRRA DO JOREL] " + alvo.getNome() + " tinha menos cartas e comprou +" + cartasParaComprar);

        finalizarTurno();
    }

    private void aplicarTrocaMao() {
        Jogador atual = fila.getJogadorAtual();

        System.out.println("Deseja ativar o efeito de Troca Mao? (1-SIM, 2-NAO)");
        int opcao = scanner.nextInt();

        if (opcao == 1) {
            System.out.println("Escolha o indice do jogador para trocar de mao:");
            for (int i = 0; i < fila.getTotalJogadores(); i++) {
                System.out.println(i + " - " + fila.getJogadorPorIndice(i).getNome());
            }
            int escolhaIndice = scanner.nextInt();
            Jogador alvo = fila.getJogadorPorIndice(escolhaIndice);

            if (alvo != null && alvo != atual) {
                List<Carta> maoTemporaria = atual.getMao();
                atual.setMao(alvo.getMao());
                alvo.setMao(maoTemporaria);

                atual.recalibrarHumor();
                alvo.recalibrarHumor();
                registrarLog("[EFEITO] [TROCA DE MÃO] Mãos trocadas com sucesso entre " + atual.getNome() + " e " + alvo.getNome() + "!");
            } else {
                registrarLog("[AVISO] Escolha invalida. O efeito foi anulado e tratado como descarte comum.");
            }
        } else {
            registrarLog("[INFO] Voce escolheu NAO ativar o efeito de troca.");
        }

        finalizarTurno();
    }

    public void finalizarTurno() {
        fila.avancarTurno(1);
        processarFimDeTurno();
    }

    private void processarFimDeTurno() {
        contadorJogadas++;

        if (contadorJogadas == fila.getTotalJogadores()) {
            contadorJogadas = 0;
            contadorRodadas++;

            if (contadorRodadas == 5) {
                registrarLog("[GATILHO] Verificando jogador mais puto...");
                fila.reposicionarJogadorMaisPuto();
                registrarLog("[SISTEMA] Fila reorganizada! O mais puto foi movido para o inicio.");
                contadorRodadas = 0;
            }
        }
    }

    private void executarReciclagemBaralho() {
        registrarLog("[SISTEMA] O Fuça esvaziou! Reciclando as cartas da mesa...");
        Carta topoDescarte = descarte.pop();

        while (!descarte.isEmpty()) {
            fuca.push(descarte.pop());
        }

        fuca.embaralhar();
        descarte.push(topoDescarte);
    }

    public FilaJogadores getFila() {
        return this.fila;
    }

    public Carta getTopoDescarte() {
        return this.descarte.peek();
    }

    public Cor getCorAtivaGlobal() {
        return this.corAtivaGlobal;
    }

    public int getTamanhoFuca() {
        return this.fuca.getTamanho();
    }

    public String tradutorHumor(Jogador jogador) {
        int humor = jogador.getHumor();
        if (humor < 3) return "De boa";
        if (humor < 6) return "Pálpebra tremendo";
        if (humor < 9) return "Pressão 14 por 11";
        return "Puto pra krlh";
    }
}
