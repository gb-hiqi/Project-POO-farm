package fazenda.model.animals;

import fazenda.exception.AnimalDoenteException;
import fazenda.model.products.Leite;

    public class Vaca extends Animal {
    private double litrosPorOrdenha;

    public Vaca(String nome, double peso, int idade, double precoBase, double litrosPorOrdenha) {
        super(nome, peso, idade, precoBase);
        this.litrosPorOrdenha = litrosPorOrdenha;
    }

    public Leite ordenhar() throws AnimalDoenteException {
        registrarProducao();
        int litros = (int) Math.round(litrosPorOrdenha); //Entender melhor
        return new Leite(litros, false);
    }
    
    @Override
    public String toString() {
        return "Vaca " + super.toString() + " | " + litrosPorOrdenha + " L por ordenha";
    }
}
