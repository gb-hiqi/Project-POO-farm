package fazenda.model.employees;

import fazenda.model.commercial.Pedido;
import fazenda.model.commercial.Venda;

public class Motorista extends Funcionario {
    private static final double KM_POR_ENTREGA = 20.0; 

    private String cnh;
    private double kmRodados;

    public Motorista(int cadastro, String nome, String cpf, String turno, double salario, String cnh) {
        super(cadastro, nome, cpf, turno, salario);
        this.cnh = cnh;
        this.kmRodados = 0;
    }

    public String getCnh() {
        return cnh;
    }

    public double getKmRodados() {
        return kmRodados;
    }

    @Override
    public String getCargo() {
        return "Motorista";
    }

    public Venda realizarEntrega(Pedido p) {
        Venda venda = new Venda(p.getCliente());
        for(int i = 0; i < p.getQuantidade(); i++) {
            venda.adicionarItem(p.getItem());
        }
        kmRodados += KM_POR_ENTREGA;
        return venda;
    }

    @Override
    public String toString() {
        return super.toString() + " | CNH: " + cnh + " | km rodados: " + kmRodados;
    }
}
