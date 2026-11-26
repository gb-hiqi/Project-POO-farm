package fazenda.model;

public class Gerente extends Funcionario implements Pagavel {
    private double bonus;
    private String setor;

    public Gerente(int cadastro, String nome, String cpf, double salario, double bonus, String setor) {
        super(cadastro, nome, cpf,  salario);
        this.bonus = bonus;
        this.setor = setor;
    }

    public double getBonus() {
        return bonus;
    }
    
    public String getSetor() {
        return setor;
    }

    @Override
    public void trabalhar() {
        System.out.println(getNome() + " está gerenciando o setor " + setor + ".");
    }

    @Override
    public double calcularSalario() {
        return getSalario() + bonus;
    }
}
