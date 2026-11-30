package fazenda.model.products;

public class Ovo extends Produto {
    private static final double PRECO_UNIDADE = 0.80;
    
    private String tamanho;

    public Ovo(int quantidade, String tamanho) {
        super("Ovo", PRECO_UNIDADE, quantidade);
        this.tamanho = tamanho;
    }

    public String getTamanho() {
        return tamanho;
    }

    @Override
    public String toString() {
        return super.toString() + " | tamanho: " + tamanho;
    }

}
