package fazenda.model.commercial;

import fazenda.model.interfaces.Vendavel;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Venda {
    private LocalDate data;
    private Cliente cliente;
    private List<Vendavel> itens;

    public Venda(Cliente cliente) {
        this.data = LocalDate.now();
        this.cliente = cliente;
        this.itens = new ArrayList<>();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void adicionarItem(Vendavel item) {
        itens.add(item);
    }

    public double calcularTotal() {
        double total = 0;
        for(Vendavel item : itens) {
            total += item.getPreco();
        }
        return total;
    }

    @Override
    public String toString() {
        return data + " | cliente: " + cliente.getNome() + " | " + itens.size() + " item(ns) | total: R$ " + String.format("%.2f", calcularTotal());
    }
}
