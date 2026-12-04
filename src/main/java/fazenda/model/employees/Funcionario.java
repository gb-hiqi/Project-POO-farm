package fazenda.model.employees;

import fazenda.model.interfaces.Pagavel;

public abstract class Funcionario implements Pagavel {
    private int cadastro;
    private String nome;
    private String turno;
    private double salario;
    private String cpf;

    public Funcionario(int cadastro, String nome, String cpf, String turno, double salario) {
        this.cadastro = cadastro;
        this.nome = nome;
        if(salario < 0) {
            throw new IllegalArgumentException("O salario nao deve ser negativo.");
        }
        this.salario = salario;
        this.cpf = cpf;
        this.turno = turno;
    }

    public abstract String getCargo();

    public int getCadastro() {
        return cadastro;
    }

    public String getNome() {
        return nome;
    }

    public String getCPF() {
        return cpf;
    }

    @Override
    public double getValorPagamento() {
        return salario;
}

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    @Override
    public String toString() {
        return "[" + cadastro + "] " + getCargo() + " - " + nome + " | CPF: " + cpf + " | turno: " + turno;
    }

}
