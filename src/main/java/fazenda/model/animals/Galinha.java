package fazenda.model.animals;

import fazenda.exception.AnimalDoenteException;
import fazenda.model.products.Ovo;

public class Galinha extends Animal {
    private int ovos;

    public Galinha(String nome, double peso, int idade, double precoBase, int ovos) {
        super(nome, peso, idade, precoBase);
        if(peso < 0) {
            throw new IllegalArgumentException("Digite uma quantidade de ovos valida.");
        }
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
        return "Nome da galinha: " + super.toString() + " | " + ovos + " ovos por coleta";
    }
}
