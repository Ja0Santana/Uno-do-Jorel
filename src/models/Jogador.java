package models;

import java.util.ArrayList;
import java.util.List;

public class Jogador {
    private final String nome;
    private List<Carta> mao;
    private int humor;
    private int totalPerdao;

    public Jogador(String nome) {
        this.nome = nome;
        this.mao = new ArrayList<>();
        this.humor = 0;
        this.totalPerdao = 0;
    }

    public String getNome() {
        return this.nome;
    }

    public int getHumor() {
        return this.humor;
    }

    public List<Carta> getMao() {
        return this.mao;
    }

    public void setMao(List<Carta> novaMao) {
        this.mao = novaMao;
    }

    public void addCarta(Carta carta) {
        this.mao.add(carta);
    }

    public void removeCarta(Carta carta) {
        this.mao.remove(carta);
    }

    public void addPerdao () {
        this.totalPerdao+=2;
    }

    public void recalibrarHumor() {
        int quantidadeCartas = this.mao.size();
        System.out.println("[DEBUG-HUMOR] Recalibrando " + this.nome + " | Qtd Cartas: " + quantidadeCartas + " | totalPerdao acumulado: " + this.totalPerdao);

        if (quantidadeCartas <= 15) {
            this.humor = 0;
            this.totalPerdao = 0;
            System.out.println("[DEBUG-HUMOR] Cartas <= 15. Humor resetado para 0.");
        } else {
            int novoHumor = (quantidadeCartas - 15) - this.totalPerdao;
            System.out.println("[DEBUG-HUMOR] novoHumor calculado: " + novoHumor + " (antes dos limites)");

            if (novoHumor > 10) {
                novoHumor = 10;
            }
            if (novoHumor < 0) {
                novoHumor = 0;
            }

            this.humor = novoHumor;
            System.out.println("[DEBUG-HUMOR] Humor final definido: " + this.humor);
        }
    }

    @Override
    public String toString() {
        return  this.nome + "(Cartas: " + this.mao.size() + " | Humor: " + this.humor + ")";
    }
}
