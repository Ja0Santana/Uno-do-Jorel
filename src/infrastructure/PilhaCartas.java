package infrastructure;

import infrastructure.exceptions.PilhaVaziaException;
import models.Carta;

import java.util.Random;

public class PilhaCartas {
    private static class No {
        Carta carta;
        No proximo;

        No (Carta carta) {
            this.carta = carta;
            this.proximo = null;
        }
    }

    private No topo;
    private int tamanho;

    public PilhaCartas() {
        this.topo =  null;
        this.tamanho = 0;
    }

    public void push(Carta carta) {
        No novoNo = new No(carta);
        novoNo.proximo = this.topo;
        this.topo = novoNo;
        this.tamanho++;
    }

    public Carta pop() {
        if (this.isEmpty()) {
            throw new PilhaVaziaException("Pilha vazia!");
        }

        Carta cartaRetornada = topo.carta;
        topo = topo.proximo;
        tamanho--;
        return cartaRetornada;
    }

    public Carta peek() {
        if (this.isEmpty()) {
            throw new PilhaVaziaException("Pilha vazia!");
        }
        return topo.carta;
    }

    public boolean isEmpty() {
        return getTamanho() == 0;
    }

    public int getTamanho() {
        return this.tamanho;
    }

    public void embaralhar () {
        if (tamanho <= 1) {
            return;
        }

        Carta[] arrayTemp = new Carta[tamanho];
        No atual = topo;
        int indice = 0;

        while (atual != null) {
            arrayTemp[indice] = atual.carta;
            atual = atual.proximo;
            indice++;
        }

        Random random = new Random();
        for (int i = arrayTemp.length - 1; i >= 0; i--) {
            int j = random.nextInt(i + 1);
            Carta temp = arrayTemp[i];
            arrayTemp[i] = arrayTemp[j];
            arrayTemp[j] = temp;
        }

        this.topo = null;
        this.tamanho = 0;

        for (int i = 0; i < arrayTemp.length; i++) {
            this.push(arrayTemp[i]);
        }
    }
}
