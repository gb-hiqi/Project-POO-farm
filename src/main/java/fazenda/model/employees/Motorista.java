package fazenda.model.employees;

public class Motorista extends Funcionario {
    private static final double VALOR_POR_KM = 0.5; 

    private String cnh;

    public Motorista(int cadastro, String nome, String cpf, double salario, String cnh) {
        super(cadastro, nome, cpf, salario);
        this.cnh = cnh;
    }

    public String getCnh() {
        return cnh;
    }

    @Override
    public void trabalhar() {
        System.out.println(getNome() + " está dirigindo um veículo com CNH " + cnh + ".");
    }
}
