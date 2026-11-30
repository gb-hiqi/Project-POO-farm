package fazenda.model.employees;

import fazenda.model.Pagavel;

public abstract class Funcionario implements Pagavel {
    private int cadastro;
    private String nome;
    private double salario;
    private String cpf;

    public Funcionario(int cadastro, String nome, String cpf, double salario) {
        this.cadastro = cadastro;
        this.nome = nome;
        this.salario = salario;
        this.cpf = cpf;
    }

    public int getCadastro() {
        return cadastro;
    }

    public String getNome() {
        return nome;
    }

    public double getSalario() {
        return salario;
    }

    public String getCPF() {
        return cpf;
    }

    @Override
    public double getValorPagamento() {
        return salario;
}

    public abstract void trabalhar();
    
    public double calcularSalario() {
        return salario;
    }

    @Override
    public String toString() {
        return String.format("%s #%d - %s (salário R$ %.2f)", getClass().getSimpleName(), cadastro, nome, calcularSalario());
    }

}
