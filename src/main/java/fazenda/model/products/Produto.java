package fazenda.model.products;

import fazenda.model.interfaces.Vendavel;

public abstract class Produto implements Vendavel {
    private String nome;
    private double precoUnitario;
    private int quantidade;

    public Produto(String nome, double precoUnitario, int quantidade) {
        this.nome = nome;
        if(precoUnitario < 0) {
            throw new IllegalArgumentException("Digite um preco valido.");
        }
        if(quantidade < 0) {
            throw new IllegalArgumentException("Digite uma quantidade valida.");
        }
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
        if(quantidade < 0) {
            throw new IllegalArgumentException("Digite uma quantidade valida.");
        }
        this.quantidade = quantidade;
    }

    @Override
    public String toString() {
        return nome + " | quantidade: " + quantidade + " | R$ " + String.format("%.2f", precoUnitario) + " cada";
    }

}
