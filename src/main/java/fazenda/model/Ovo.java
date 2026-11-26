package fazenda.model;

import java.util.Objects;

public class Ovo extends Produto {
    private String tamanho;

    public Ovo(String nome, double precoUnitario, int quantidade, String tamanho) {
        super(nome, precoUnitario, quantidade);
        this.tamanho = tamanho;
    }

    public String getTamanho() {
        return tamanho;
    }

    @Override
    public double getPreco() {
        return getPrecoUnitario() * getQuantidade() * fatorTamanho();
    }
    
    private double fatorTamanho() {
        switch (tamanho) {
            case "P": return 0.8;
            case "G": return 1.2;
            default:  return 1.0;
        }
    }

    @Override
    public boolean equals(Object o) {
        return super.equals(o) && tamanho.equals(((Ovo) o).tamanho);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), tamanho);
    }

}
