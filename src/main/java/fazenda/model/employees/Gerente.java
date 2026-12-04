package fazenda.model.employees;

public class Gerente extends Funcionario {
    private double bonus;
    private String setor;

    public Gerente(int cadastro, String nome, String cpf, String turno, double salario, double bonus, String setor) {
        super(cadastro, nome, cpf, turno,  salario);
        if(bonus < 0) {
            throw new IllegalArgumentException("O bonus nao deve ser negativo");
        }
        this.bonus = bonus;
        this.setor = setor;
    }

    public void alterarTurno(Funcionario f, String novoTurno) {
        f.setTurno(novoTurno);
    } 

    public double getBonus() {
        return bonus;
    }
    
    public String getSetor() {
        return setor;
    }

    @Override
    public String getCargo() {
        return "Gerente";
    }

    @Override
    public double getValorPagamento() {
        return super.getValorPagamento() + bonus;
    }

    @Override
    public String toString() {
        return super.toString() + " | setor: " + setor;
    }
}
