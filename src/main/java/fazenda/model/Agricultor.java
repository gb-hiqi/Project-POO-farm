package fazenda.model;

public class Agricultor extends Funcionario implements Pagavel {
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
        System.out.println(getNome() + " está cultivando " + cultura + ".");
    }

    public void colher() {
        System.out.println(getNome() + " está colhendo " + cultura + ".");
    }
}
