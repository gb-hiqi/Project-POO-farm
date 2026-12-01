package fazenda.model.employees;

import fazenda.model.animals.Animal;

public class Veterinario extends Funcionario {
    private String crmv;

    public Veterinario(int cadastro, String nome, String cpf, String turno, double salario, String crmv) {
        super(cadastro, nome, cpf, turno, salario);
        this.crmv = crmv;
    }

    public String getCrmv() {
        return crmv;
    }

    @Override
    public String getCargo() {
        return "Veterinario";
    }

    public void tratar(Animal a) {
        if(a.estaDoente()) {
            a.curar();
        }
    }

    @Override
    public String toString() {
        return super.toString() + " | CRMV: " + crmv;
    }
    
}
