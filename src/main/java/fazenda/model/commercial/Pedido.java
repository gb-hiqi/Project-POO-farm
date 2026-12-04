package fazenda.model.commercial;

import fazenda.model.Trator;
import fazenda.model.animals.Animal;
import fazenda.model.interfaces.Vendavel;
import fazenda.model.products.Produto;
import java.time.LocalDate;

public class Pedido {
    private LocalDate data;
    private Cliente cliente;
    private Vendavel item;
    private int quantidade;

    public Pedido(Cliente cliente, Vendavel item, int quantidade) {
        this.data = LocalDate.now();
        this.cliente = cliente;
        this.item = item;
        if(quantidade < 0) {
            throw new IllegalArgumentException("Digite uma quantidade valida.");
        }
        this.quantidade = quantidade;
    }

    public LocalDate getData() {
        return data;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Vendavel getItem() {
        return item;
    }

    public int getQuantidade() {
        return quantidade;
    }

    private String descreverItem() {
        if(item instanceof Produto) {
            return ((Produto) item).getNome();
        } else if(item instanceof Animal) {
            return "Animal " + ((Animal) item).getNome();
        } else if(item instanceof Trator) {
            return "Trator " + ((Trator) item).getModelo();
        }
        return "Item";
    }

    @Override
    public String toString() {
        double total = quantidade * item.getPreco();
        return data + " | " + cliente.getNome() + " | " + quantidade + " X " + descreverItem() + " | total: R$ " + String.format("%.2f", total);
    }
}
