package fazenda.model;

public class Galinha extends Animal {
    private static final double PRECO_OVO = 0.90;
    private int ovos;

    public Galinha(String nome, double peso, int idade, double precoBase, int ovos) {
        super(nome, peso, idade, precoBase);
        this.ovos = ovos;
    }

    public int getOvos() {
        return ovos;
    }

    public Ovo botarOvo() {
        return new Ovo("Ovo caipira", PRECO_OVO, 1, "M");
    }
}
