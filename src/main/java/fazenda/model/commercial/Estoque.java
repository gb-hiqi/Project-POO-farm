package fazenda.model.commercial;

import fazenda.exception.EstoqueInsuficienteException;
import fazenda.model.products.Produto;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Estoque<T extends Produto> {
    private List<T> itens;

    public Estoque() {
        this.itens = new ArrayList<>();
    }

    public void armazenar(T produto) {
        for(T existente: itens) {
            if(existente.getNome().equals(produto.getNome())) {
                existente.setQuantidade(existente.getQuantidade() + produto.getQuantidade());
                return;
            }
        }
        itens.add(produto);
    }

    public void retirar(String nome, int quantidade) throws EstoqueInsuficienteException {
        int disponivel = consultar(nome);
        if(quantidade > disponivel) {
            throw new EstoqueInsuficienteException("Estoque insuficiente de " + nome + ": pedido de " + quantidade + ", disponivel " + disponivel);
        }
        Iterator<T> it = itens.iterator();
        while(it.hasNext()) {
            T produto = it.next();
            if(produto.getNome().equals(nome)) {
                produto.setQuantidade(produto.getQuantidade() - quantidade);
                if(produto.getQuantidade() == 0) {
                    it.remove();
                }
                return;
            }
        }
    }

    public int consultar(String nome) {
        for(T produto : itens) {
            if(produto.getNome().equals(nome)) {
                return produto.getQuantidade();
            }
        }
        return 0;
    }

    public List<T> listarTodos() {
        return new ArrayList<>(itens);
    }
}
