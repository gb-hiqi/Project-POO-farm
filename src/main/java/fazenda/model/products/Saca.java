package fazenda.model.products;

public class Saca extends Produto {
    private static final double PRECO_SACA = 130.00;
    
    private String tipoGrao;
    private double pesoKg;

    public Saca(int quantidade, String tipoGrao, double pesoKg) {
        super("Saca de " + tipoGrao, PRECO_SACA, quantidade);
        this.tipoGrao = tipoGrao;
        if(pesoKg < 0) {
            throw new IllegalArgumentException("Digite um peso valido.");
        }
        this.pesoKg = pesoKg;
    }

    @Override
    public String toString() {
        return super.toString() + " | grao: " + tipoGrao + " | " + pesoKg + " kg por saca";
    }
}
