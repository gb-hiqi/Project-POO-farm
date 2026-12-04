package fazenda.connection;

import fazenda.exception.*;
import fazenda.model.*;
import fazenda.model.animals.*;
import fazenda.model.commercial.*;
import fazenda.model.employees.*;
import fazenda.model.interfaces.*;
import fazenda.model.products.*;
import fazenda.repository.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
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

    public List<ProblemaTecnico> getProblemasTecnicos() {
        List<ProblemaTecnico> lista = new ArrayList<>(filaManutencao);
        Collections.sort(lista);
        return lista;
    }

    public List<Vendavel> listarItensVendavels() {
        List<Vendavel> itens = new ArrayList<>();
        itens.addAll(estoque.listarTodos());
        itens.addAll(animals.listarTodos());
        itens.addAll(tratores.listarTodos());
        return itens;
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

    public void registrarPedido(Pedido p) throws FazendaException {
        // Animal e trator sao itens unicos: nao podem estar em dois pedidos ao mesmo tempo
        Vendavel item = p.getItem();
        if(item instanceof Animal || item instanceof Trator) {
            for(Pedido pendente : filaEntregas) {
                if(pendente.getItem() == item) {
                    throw new FazendaException("Esse item ja esta reservado em outro pedido da fila de entregas.");
                }
            }
        }
        filaEntregas.add(p);
    }

    public void reportarProblema(ProblemaTecnico p) {
        filaManutencao.add(p);
    }

    public Venda despacharProximaEntrega(Motorista m) throws FazendaException {
        if(filaEntregas.isEmpty()) {
            throw new FazendaException("Nao ha pedidos na fila para serem entregues.");
        }
        Pedido pedido = filaEntregas.poll();
        darBaixaNoItem(pedido);

        Venda venda = m.realizarEntrega(pedido);
        vendas.adicionar(venda);
        caixa += venda.calcularTotal();
        return venda;
    }

    public void darBaixaNoItem(Pedido p) throws FazendaException {
        Vendavel item = p.getItem();
        if(item instanceof Produto) {
            Produto produto = (Produto) item;
            estoque.retirar(produto.getNome(), p.getQuantidade());
        } else if(item instanceof Animal) {
            Animal animal = (Animal) item;
            if(animal.estaVendido()) {
                throw new FazendaException("O animal " + animal.getNome() + " ja esta vendido em outro pedido.");
            }
            animal.vender();
            animals.remover(animal);
        } else if(item instanceof Trator) {
            Trator trator = (Trator) item;
            tratores.remover(trator);
            // trator vendido sai tambem da fila de manutencao
            filaManutencao.removeIf(problema -> problema.getTrator() == trator);
        }
    }

    public void atenderProximoReparo(Mecanico m) throws FazendaException {
        if(filaManutencao.isEmpty()) {
            throw new FazendaException("Nao ha problemas atualmente na fila de manutencao.");
        }
        ProblemaTecnico problema = filaManutencao.peek();
        m.consertar(problema);
        filaManutencao.poll();
    }
}
