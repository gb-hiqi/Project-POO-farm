package fazenda.connection;

import fazenda.exception.SaldoInsuficienteException;
import fazenda.model.ProblemaTecnico;
import fazenda.model.Trator;
import fazenda.model.animals.Animal;
import fazenda.model.commercial.Cliente;
import fazenda.model.commercial.Estoque;
import fazenda.model.commercial.Fornecedor;
import fazenda.model.commercial.Pedido;
import fazenda.model.commercial.Venda;
import fazenda.model.employees.Funcionario;
import fazenda.model.interfaces.Pagavel;
import fazenda.model.products.Produto;
import fazenda.repository.Repositorio;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class Fazenda {
    private double caixa;
    private Repositorio<Funcionario> funcionarios;
    private Repositorio<Fornecedor> fornecedores;
    private Repositorio<Animal> animals;
    private Repositorio<Trator> tratores;
    private Repositorio<Cliente> clientes;
    private Repositorio<Venda> vendas;
    private Estoque<Produto> estoque;
    private Queue<Pedido> filaEntregas;
    private PriorityQueue<ProblemaTecnico> filaManutencao;

    public Fazenda(double caixaInicial) {
        this.caixa = caixaInicial;
        this.funcionarios = new Repositorio<>();
        this.fornecedores = new Repositorio<>();
        this.animals = new Repositorio<>();
        this.tratores = new Repositorio<>();
        this.clientes = new Repositorio<>();
        this.vendas = new Repositorio<>();
        this.estoque = new Estoque<>();
        this.filaEntregas = new ArrayDeque<>();
        this.filaManutencao = new PriorityQueue<>();
    }

    public double getCaixa() {
        return caixa;
    }

    public Repositorio<Funcionario> getFuncionarios() {
        return funcionarios;
    }

    public Repositorio<Fornecedor> getFornecedores() {
        return fornecedores;
    }

    public Repositorio<Animal> getAnimal() {
        return animals;
    }

    public Repositorio<Trator> getTratores() {
        return tratores;
    }

    public Repositorio<Cliente> getClientes() {
        return clientes;
    }

    public Repositorio<Venda> getVendas() {
        return vendas;
    }

    public Estoque<Produto> getEstoque() {
        return estoque;
    }

    public List<Pedido> getPedidosPendentes() {
        return new ArrayList<>(filaEntregas);
    }

    public void pagar(Pagavel p) throws SaldoInsuficienteException {
        double valor = p.getValorPagamento();
        if(valor > caixa) {
            throw new SaldoInsuficienteException("Saldo insuficiente para pagar, pagamento de : " + String.format("%.2f", valor) + " R$, caixa atual de: " + String.format("%.2f",caixa) + " R$.");
        }
        caixa -= valor;
    }

    public double calcularTotalPagamentos() {
        double total = 0;
        for(Funcionario f : funcionarios.listarTodos()) {
            total += f.getValorPagamento();
        }
        for(Fornecedor f : fornecedores.listarTodos()) {
            total += f.getValorPagamento();
        }
        return total;
    }

    public void pagarTodos() throws SaldoInsuficienteException {
        double total = calcularTotalPagamentos();
        if(total > caixa) {
            throw new SaldoInsuficienteException("Saldo insuficiente para a folha completa, total a pagar: " + String.format("%.2f", total) + " R$, caixa atual de: " + String.format("%.2f",caixa) + " R$.");
        }
        caixa -= total;
    }

    public void armazenarProduto(Produto p) {
        estoque.armazenar(p);
    }

    public void armazenarPedido(Pedido p) {
        filaEntregas.add(p);
    }

    public void reportarProblema(ProblemaTecnico p) {
        filaManutencao.add(p);
    }
}
