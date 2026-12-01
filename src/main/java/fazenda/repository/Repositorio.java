package fazenda.repository;

import fazenda.exception.ItemNaoEncontradoException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Repositorio<T> {
    private List<T> itens;

    public Repositorio() {
        this.itens = new ArrayList<>();
    }

    public void adicionar(T item) {
        itens.add(item);
    }

    public void remover(T item) throws ItemNaoEncontradoException {
        boolean removeu = itens.remove(item);
        if(!removeu) {
            throw new ItemNaoEncontradoException("Item nao encontrado: ja foi removido ou nunca foi cadastrado.");
        }
    }

    public T buscar(Predicate<T> filtro) throws ItemNaoEncontradoException {
        for(T item : itens) {
            if(filtro.test(item)) {
                return item;
            }
        }
        throw new ItemNaoEncontradoException("Nenhum item encontrado com os dados informados.");
    }

    public List<T> listarTodos() {
        return new ArrayList<>(itens);
    }
}
