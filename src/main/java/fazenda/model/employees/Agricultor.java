package fazenda.model.employees;

public class Agricultor extends Funcionario {
    private String cultura;

    public Agricultor(int cadastro, String nome, String cpf, double salario, String cultura) {
        super(cadastro, nome, cpf, salario);
        this.cultura = cultura;
    }

    public String getCultura() {
        return cultura;
    }

    @Override
    public void trabalhar() {
        System.out.println(getNome() + " esta cultivando " + cultura + ".");
    }

    public void colher() {
        System.out.println(getNome() + " esta colhendo " + cultura + ".");
    }
}
