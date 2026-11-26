package fazenda.model;

import java.util.Objects;

public abstract class Produto implements Vendavel {
    private String nome;
    private double precoUnitario;
    private int quantidade;

    public Produto(String nome, double precoUnitario, int quantidade) {
        this.nome = nome;
        this.precoUnitario = precoUnitario;
        this.quantidade = quantidade;
    }

    @Override
    public abstract double getPreco();

    public String getNome() {
        return nome;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public int getQuantidade() {
        return quantidade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Produto outro = (Produto) o;
        return quantidade == outro.quantidade && nome.equals(outro.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), nome, quantidade);
    }

    @Override
    public String toString() {
        return String.format("%s (%d un.) - R$ %.2f", nome, quantidade, getPreco());
    }

}
