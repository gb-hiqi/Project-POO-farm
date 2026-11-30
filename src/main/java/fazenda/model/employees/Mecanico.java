package fazenda.model.employees;

public class Mecanico extends Funcionario {
    private String ferramentas;

    public Mecanico(int cadastro, String nome, String cpf, double salario, String ferramentas) {
        super(cadastro, nome, cpf, salario);
        this.ferramentas = ferramentas;
    }

    public String getFerramentas() {
        return ferramentas;
    }

    @Override public void trabalhar() {
        System.out.println(getNome() + " esta revisando as maquinas com " + ferramentas + ".");
    }

    // public void consertar(ProblemaTecnico p) {
    //     System.out.println(getNome() + " consertou: " + p);
    // }
}
