package infrastructure;

import models.Jogador;

import java.util.List;

public class FilaJogadores {
    private Jogador[]  jogadores;
    private int indiceAtual;
    private int totalJogadores;

    public FilaJogadores(List<Jogador> jogadoresIniciais) {
        this.totalJogadores = jogadoresIniciais.size();
        this.jogadores = new Jogador[totalJogadores];

        for (int i = 0; i < totalJogadores; i++) {
            this.jogadores[i] = jogadoresIniciais.get(i);
        }

        this.indiceAtual = 0;
    }

    public Jogador getJogadorAtual() {
        return this.jogadores[this.indiceAtual];
    }

    public int getTotalJogadores() {
        return this.totalJogadores;
    }

    public void avancarTurno (int passos) {
        this.indiceAtual = (this.indiceAtual + passos) % this.totalJogadores;
    }

    public Jogador verProximoJogador () {
        int proximoJogador = (this.indiceAtual + 1) % this.totalJogadores;
        return this.jogadores[proximoJogador];
    }

    public Jogador getJogadorPorIndice (int indice) {
        if (indice < 0 || indice >= this.totalJogadores) {
            return null;
        }
        return this.jogadores[indice];
    }

    public void reposicionarJogadorMaisPuto () {
        if (totalJogadores <= 1) {
            return;
        }

        int maiorHumor = -1;
        int indiceAlvo = -1;

        for (int i = 0; i < this.totalJogadores; i++) {
            if (jogadores[i].getHumor() > maiorHumor) {
                maiorHumor = jogadores[i].getHumor();
                indiceAlvo = i;
            }
        }

        if (indiceAlvo == 0) {
            return;
        }

        Jogador jogadorMaisPuto = jogadores[indiceAlvo];

        for (int i = indiceAlvo; i > 0; i--) {
            jogadores[i] = jogadores[i - 1];
        }

        jogadores[0] = jogadorMaisPuto;
    }
}
