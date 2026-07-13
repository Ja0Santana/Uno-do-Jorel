package controller;

import infrastructure.FilaJogadores;
import models.Carta;
import models.Jogador;
import service.GerenciadorJogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class JogoController {
    private Scanner scanner;
    private GerenciadorJogo gerenciador;

    public JogoController() {
        this.scanner = new Scanner(System.in);
    }


    public void iniciar() {
        System.out.println("=== BEM-VINDO AO UNO DO JOREL ===");

        List<Jogador> jogadoresIniciais = cadastrarJogadores();

        this.gerenciador = new GerenciadorJogo(jogadoresIniciais);
        FilaJogadores fila = gerenciador.getFila();

        System.out.println("\n=== O JOGO COMECOU ===");

        boolean jogoRodando = true;
        while (jogoRodando) {
            Jogador jogadorAtual = fila.getJogadorAtual();
            exibirEstadoMesa(jogadorAtual);

            List<Carta> mao = jogadorAtual.getMao();
            exibirMaoJogador(mao);

            boolean temJogadaValida = false;
            for (int i = 0; i < mao.size(); i++) {
                if (gerenciador.isJogadaValida(mao.get(i))) {
                    temJogadaValida = true;
                }
            }

            if (!temJogadaValida) {
                processarFluxoCompra(jogadorAtual, mao);
            } else {
                processarFluxoDescarte(jogadorAtual, mao);
            }

            if (jogadorAtual.getMao().isEmpty()) {
                System.out.println("\n==================================================");
                System.out.println("PARABENS! O JOGADOR " + jogadorAtual.getNome() + " FICOU SEM CARTAS E VENCEU O JOGO!");
                System.out.println("==================================================");
                jogoRodando = false;
            }
        }

        scanner.close();
    }

    private List<Jogador> cadastrarJogadores() {
        int qtdJogadores = 0;
        while (qtdJogadores < 2 || qtdJogadores > 6) {
            System.out.print("Digite a quantidade de jogadores (2 a 6): ");
            qtdJogadores = scanner.nextInt();
            scanner.nextLine();
        }

        List<Jogador> lista = new ArrayList<>();
        for (int i = 1; i <= qtdJogadores; i++) {
            System.out.print("Digite o nome do jogador " + i + ": ");
            String nome = scanner.nextLine();
            lista.add(new Jogador(nome));
        }
        return lista;
    }

    private void exibirEstadoMesa(Jogador jogadorAtual) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("VEZ DE: " + jogadorAtual.getNome());
        System.out.println("CARTA NO TOPO: " + gerenciador.getTopoDescarte());
        System.out.println("COR ATIVA NA MESA: " + gerenciador.getCorAtivaGlobal());
        System.out.println("SEU HUMOR ATUAL: " + jogadorAtual.getHumor() + "/10");
        System.out.println("--------------------------------------------------");
    }

    private void exibirMaoJogador(List<Carta> mao) {
        System.out.println("Sua mao:");
        for (int i = 0; i < mao.size(); i++) {
            System.out.println(i + 1 + " - " + mao.get(i));
        }
    }

    private void processarFluxoCompra(Jogador jogadorAtual, List<Carta> mao) {
        System.out.println("\n[SISTEMA] Voce nao possui cartas validas. Pegando a carta do topo do fuça...");
        int tamanhoMaoAntes = mao.size();
        gerenciador.aplicarFucar(jogadorAtual);

        boolean jogouComprada = false;
        int tamanhoMaoDepois = mao.size();

        for (int i = tamanhoMaoAntes; i < tamanhoMaoDepois; i++) {
            Carta cartaComprada = mao.get(i);
            if (!jogouComprada && gerenciador.isJogadaValida(cartaComprada)) {
                System.out.println("[SISTEMA] A carta comprada " + cartaComprada + " é valida! Deseja joga-la? (1-SIM, 2-NAO)");
                int opcao = scanner.nextInt();
                if (opcao == 1) {
                    gerenciador.realizarJogada(jogadorAtual, cartaComprada);
                    jogouComprada = true;
                }
            }
        }

        if (!jogouComprada) {
            System.out.println("[SISTEMA] Nenhuma carta comprada pode ser usada. Passando a vez.");
            gerenciador.finalizarTurno();
        }
    }

    private void processarFluxoDescarte(Jogador jogadorAtual, List<Carta> mao) {
        int escolhaIndice;
        boolean escolhaValida = false;

        while (!escolhaValida) {
            System.out.print("\nDigite o numero da carta que deseja jogar: ");
            escolhaIndice = scanner.nextInt()-1;

            if (escolhaIndice >= 0 && escolhaIndice < mao.size()) {
                Carta cartaEscolhida = mao.get(escolhaIndice);
                if (gerenciador.isJogadaValida(cartaEscolhida)) {
                    escolhaValida = true;
                    gerenciador.realizarJogada(jogadorAtual, cartaEscolhida);
                } else {
                    System.out.println("[AVISO] Essa carta nao e valida para o topo atual! Tente novamente.");
                }
            } else {
                System.out.println("[AVISO] Indice invalido! Escolha um numero da sua lista de cartas.");
            }
        }
    }
}
