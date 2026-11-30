package fazenda.model.animals;

import fazenda.model.products.Ovo;
import fazenda.exception.AnimalDoenteException;

public class Galinha extends Animal {
    private int ovos;

    public Galinha(String nome, double peso, int idade, double precoBase, int ovos) {
        super(nome, peso, idade, precoBase);
        this.ovos = ovos;
    }

    public int getOvos() {
        return ovos;
    }

    public Ovo botarOvo() throws AnimalDoenteException {
        registrarProducao();
        return new Ovo(ovos, "medio");
    }

    @Override
    public String toString() {
        return "Galinha " + super.toString() + " | " + ovos + " ovos por coleta";
    }
}
