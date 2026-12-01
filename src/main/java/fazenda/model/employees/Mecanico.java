package fazenda.model.employees;

import fazenda.exception.FazendaException;
import fazenda.model.ProblemaTecnico;
import fazenda.model.Trator;
import java.util.ArrayList;
import java.util.List;

public class Mecanico extends Funcionario {
    private List<String> ferramentas;

    public Mecanico(int cadastro, String nome, String cpf, String turno, double salario, String ferramentas) {
        super(cadastro, nome, cpf, turno, salario);
        this.ferramentas = new ArrayList<>();
    }

    public void adicionarFerramentas(String ferramenta) {
        ferramentas.add(ferramenta);
    }

    @Override
    public String getCargo() {
        return "Mecanico";
    }

    public void consertar(ProblemaTecnico p) throws FazendaException {
        if(ferramentas.isEmpty()) {
            throw new FazendaException(getNome() + " nao tem ferramentas para fazer o conserto.");
        }
        Trator trator = p.getTrator();
        trator.reparar();
    }

    @Override
    public String toString() {
        return super.toString() + " | ferramentas: " + ferramentas;
    }
}
