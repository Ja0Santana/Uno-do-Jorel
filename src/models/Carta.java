package models;

import models.enums.Cor;
import models.enums.TipoCarta;

public class Carta {
    private final Cor cor;
    private final TipoCarta tipo;

    public Carta(Cor cor, TipoCarta tipo) {
        this.cor = cor;
        this.tipo = tipo;
    }

    public Cor getCor () {
        return this.cor;
    }

    public TipoCarta getTipo () {
        return this.tipo;
    }

    @Override
    public String toString () {
        if (this.cor == Cor.PRETO) {
            return "["+ this.tipo + "]";
        }
        return "[" + tipo.toString().replace("NUMERO_", "") + " " + cor + "]";
    }
}
