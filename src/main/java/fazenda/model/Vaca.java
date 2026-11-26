package fazenda.model;

public class Vaca extends Animal {
    private static final double PRECO_LITRO = 3.50;
    private double litros;

    public Vaca(String nome, double peso, int idade, double precoBase, double litros) {
        super(nome, peso, idade, precoBase);
        this.litros = litros;
    }

    public double getLitros() {
        return litros;
    }
    
    public Leite ordenhar() {
        return new Leite("Leite cru", PRECO_LITRO, 1, false);
    }
}
