package fazenda.model.products;

public class Leite extends Produto {
    private static final double PRECO_LITRO = 4.50;

    private boolean pasteurizado;

    public Leite(int litros, boolean pasteurizado) {
        super("Leite", PRECO_LITRO, litros); 
        this.pasteurizado = pasteurizado;
    }

    @Override
    public String toString() {
        return super.toString() + " | pasteurizado: " + (pasteurizado ? "sim" : "nao");
    }
}
