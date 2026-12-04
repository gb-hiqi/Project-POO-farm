package fazenda.model.employees;

import fazenda.exception.*;
import fazenda.model.*;
import fazenda.model.products.*;

public class Agricultor extends Funcionario {
    private static final int HORAS_POR_COLHEITA = 8;
    private static final int SACAS_POR_COLHEITA = 10;
    private static final double PESO_SACA_KG = 60.0;

    private String cultura;

    public Agricultor(int cadastro, String nome, String cpf, String turno, double salario, String cultura) {
        super(cadastro, nome, cpf, turno, salario);
        this.cultura = cultura;
    }

    public String getCultura() {
        return cultura;
    }

    public Saca colher(Trator t) throws FazendaException {
        if(t.estaQuebrado()) {
            throw new FazendaException("O trator " + t.getModelo() + " esta quebrado. Reporte o problema para o mecanico.");
        }
        t.usar(HORAS_POR_COLHEITA);
        return new Saca(SACAS_POR_COLHEITA, cultura, PESO_SACA_KG);
    }

    @Override
    public String getCargo() {
        return "Agricultor";
    }

    @Override
    public String toString() {
        return super.toString() + " | cultura: " + cultura;
    }
}
