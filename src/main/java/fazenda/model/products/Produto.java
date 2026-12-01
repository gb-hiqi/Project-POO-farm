package fazenda.model.products;

import fazenda.model.interfaces.Vendavel;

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
    public double getPreco() {
        return precoUnitario;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public String toString() {
        return nome + " | quantidade: " + quantidade + " | R$ " + String.format("%.2f", precoUnitario) + " cada";
    }

}
