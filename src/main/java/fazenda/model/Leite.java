package fazenda.model;

import java.util.Objects;

public class Leite extends Produto {
    private static final double ACRESCIMO_PASTEURIZADO = 1.25;
    private boolean pasteurizado;

    public Leite(String nome, double precoUnitario, int quantidade, boolean pasteurizado) {
        super(nome, precoUnitario, quantidade);
        this.pasteurizado = pasteurizado;
    }

    @Override
    public double getPreco() {

        double preco = getPrecoUnitario() * getQuantidade();

        if (pasteurizado) {
            return preco * ACRESCIMO_PASTEURIZADO;
        } else {
            return preco;
     }
}

    public boolean getPasteurizado() {
        return pasteurizado;
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && pasteurizado == ((Leite) o).pasteurizado;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), pasteurizado);
    }
}
