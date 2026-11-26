package fazenda.model;

public class Porco extends Animal {
    private String raca;

    public Porco(String nome, double peso, int idade, double precoBase, String raca) {
        super(nome, peso, idade, precoBase);
        this.raca = raca;
    }

    public String getRaca() {
        return raca;
    }
}
