package fazenda.model;

public abstract class Animal implements Vendavel {
    private String nome;
    private double peso;
    private int idade;
    private double precoBase;
    private boolean vendido;
    
    public Animal(String nome, double peso, int idade, double precoBase) {
        this.nome = nome;
        this.peso = peso;
        this.idade = idade;
        this.precoBase = precoBase;
        this.vendido = false;
    }

    public String getNome() {
        return nome;
    }

    public double getPeso() {
        return peso;
    }

    public int getIdade() {
        return idade;
    }

    public boolean getVendido() {
        return vendido;
    }

    public void setVendido(boolean vendido) {
        this.vendido = vendido;
    }

    @Override public double getPreco() {
        return precoBase;
    }

    @Override
    public String toString() {
        return String.format("%s %s (%.1f kg, %d ano(s)) - R$ %.2f%s", getClass().getSimpleName(), nome, peso, idade, getPreco(), vendido ? " [VENDIDO]" : "");
    }

}
