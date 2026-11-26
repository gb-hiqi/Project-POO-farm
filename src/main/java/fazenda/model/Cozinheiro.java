package fazenda.model;

public class Cozinheiro extends Funcionario {
    private String turno;

    public Cozinheiro(int cadastro, String nome, String cpf, double salario, String turno) {
        super(cadastro, nome, cpf, salario);
        this.turno = turno;
    }

    public String getTurno() {
        return turno;
    }

    @Override
    public void trabalhar() {
        System.out.println(getNome() + " esta na cozinha no turno da " + turno + ".");
    }

    public void cozinhar() {
        System.out.println(getNome() + " preparou o almoco da equipe.");
    }
}
