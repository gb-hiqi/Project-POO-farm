package fazenda.data;

import fazenda.connection.*;
import fazenda.exception.*;
import fazenda.model.*;
import fazenda.model.animals.*;
import fazenda.model.commercial.*;
import fazenda.model.employees.*;
import fazenda.model.products.*;
import java.util.List;

public class BancoDados {

    // Dados de todos os modulos juntos, usado pelo Main e pelo Inspetor.
    // Cada funcionario tem um numero de cadastro diferente.
    public static void carregarTudo(Fazenda fazenda) throws FazendaException {
        // Funcionarios
        fazenda.getFuncionarios().adicionar(new Gerente(1, "Ana Souza", "111.111.111-11", "Manha", 6000, 1500, "Administracao"));
        fazenda.getFuncionarios().adicionar(new Agricultor(2, "Joao Lima", "222.222.222-22", "Manha", 2500, "Soja"));

        Mecanico mecanico = new Mecanico(3, "Carlos Dias", "333.333.333-33", "Tarde", 3000);
        mecanico.adicionarFerramentas("Chave inglesa");
        mecanico.adicionarFerramentas("Macaco hidraulico");
        fazenda.getFuncionarios().adicionar(mecanico);

        fazenda.getFuncionarios().adicionar(new Veterinario(4, "Beatriz Rocha", "444.444.444-44", "Manha", 4500, "CRMV-SP 12345"));
        fazenda.getFuncionarios().adicionar(new Motorista(5, "Pedro Alves", "555.555.555-55", "Tarde", 2800, "12345678900"));
        fazenda.getFuncionarios().adicionar(new Agricultor(6, "Marcos Silva", "666.666.666-66", "Tarde", 2500, "Milho"));

        // Fornecedores
        fazenda.getFornecedores().adicionar(new Fornecedor("Agro Insumos Ltda", "12.345.678/0001-90", 3500));
        fazenda.getFornecedores().adicionar(new Fornecedor("Racoes Boa Vista", "98.765.432/0001-10", 2000));

        // Animais
        fazenda.getAnimal().adicionar(new Vaca("Mimosa", 450, 5, 3500, 12.5));
        fazenda.getAnimal().adicionar(new Vaca("Estrela", 480, 6, 3800, 10.0));
        fazenda.getAnimal().adicionar(new Vaca("Malhada", 430, 4, 3200, 11.0));
        fazenda.getAnimal().adicionar(new Galinha("Pintadinha", 2.1, 1, 35, 6));
        fazenda.getAnimal().adicionar(new Galinha("Carijo", 2.3, 2, 40, 5));
        fazenda.getAnimal().adicionar(new Galinha("Penosa", 2.0, 1, 30, 5));

        // Tratores
        Trator massey = new Trator("MF4275", 2015, 120000);
        Trator valtra = new Trator("A950", 2020, 180000);
        fazenda.getTratores().adicionar(massey);
        fazenda.getTratores().adicionar(valtra);
        fazenda.getTratores().adicionar(new Trator("MF265", 1998, 45000));
        fazenda.reportarProblema(new ProblemaTecnico(valtra, "Farol queimado", 2));

        // Clientes e estoque
        Cliente maria = new Cliente("Maria Oliveira", "111");
        Cliente jose = new Cliente("Jose Santos", "222");
        fazenda.getClientes().adicionar(maria);
        fazenda.getClientes().adicionar(jose);

        fazenda.armazenarProduto(new Leite(60, false));
        fazenda.armazenarProduto(new Ovo(150, "medio"));
        fazenda.armazenarProduto(new Saca(20, "Soja", 60));
        fazenda.armazenarProduto(new Saca(8, "Milho", 60));

        List<Produto> estoque = fazenda.getEstoque().listarTodos();
        fazenda.registrarPedido(new Pedido(maria, estoque.get(0), 20));
    }

    public static void carregarComercio(Fazenda fazenda) throws FazendaException {
        fazenda.getFuncionarios().adicionar(new Motorista(1, "Pedro Alves", "555.555.555-55", "Tarde", 2800, "12345678900"));

        Cliente maria = new Cliente("Maria Oliveira", "111");
        Cliente jose = new Cliente("Jose Santos", "222");
        fazenda.getClientes().adicionar(maria);
        fazenda.getClientes().adicionar(jose);

        fazenda.armazenarProduto(new Leite(60, false));
        fazenda.armazenarProduto(new Ovo(150, "medio"));
        fazenda.armazenarProduto(new Saca(20, "Soja", 60));
        fazenda.armazenarProduto(new Saca(8, "Milho", 60));

        fazenda.getAnimal().adicionar(new Vaca("Malhada", 430, 4, 3200, 11.0));
        fazenda.getAnimal().adicionar(new Galinha("Penosa", 2.0, 1, 30, 5));
        fazenda.getTratores().adicionar(new Trator("MF265", 1998, 45000));

        List<Produto> estoque = fazenda.getEstoque().listarTodos();
        fazenda.registrarPedido(new Pedido(maria, estoque.get(0), 20));
        
    }

    public static void carregarOperacional(Fazenda fazenda) throws FazendaException {
        fazenda.getFuncionarios().adicionar(new Agricultor(1, "Joao Lima", "222.222.222-22", "Manha", 2500, "Soja"));
        fazenda.getFuncionarios().adicionar(new Agricultor(2, "Marcos Silva", "666.666.666-66", "Tarde", 2500, "Milho"));

        Mecanico mecanico = new Mecanico(3, "Carlos Dias", "333.333.333-33", "Tarde", 3000);
        mecanico.adicionarFerramentas("Chave inglesa");
        mecanico.adicionarFerramentas("Macaco hidraulico");
        fazenda.getFuncionarios().adicionar(mecanico);

        fazenda.getFuncionarios().adicionar(new Veterinario(4, "Beatriz Rocha", "444.444.444-44", "Manha", 4500, "CRMV-SP 12345"));

        fazenda.getAnimal().adicionar(new Vaca("Mimosa", 450, 5, 3500, 12.5));
        fazenda.getAnimal().adicionar(new Vaca("Estrela", 480, 6, 3800, 10.0));
        fazenda.getAnimal().adicionar(new Galinha("Pintadinha", 2.1, 1, 35, 6));
        fazenda.getAnimal().adicionar(new Galinha("Carijo", 2.3, 2, 40, 5));

        Trator massey = new Trator("MF4275", 2015, 120000);
        Trator valtra = new Trator("A950", 2020, 180000);
        fazenda.getTratores().adicionar(massey);
        fazenda.getTratores().adicionar(valtra);

        fazenda.reportarProblema(new ProblemaTecnico(valtra, "Farol queimado", 2));      
    }

    public static void carregarRH(Fazenda fazenda) throws FazendaException {
        fazenda.getFuncionarios().adicionar(new Gerente(1, "Ana Souza", "111.111.111-11", "Manha", 6000, 1500, "Administracao"));
        fazenda.getFuncionarios().adicionar(new Agricultor(2, "Joao Lima", "222.222.222-22", "Manha", 2500, "Soja"));

        Mecanico mecanico = new Mecanico(3, "Carlos Dias", "333.333.333-33", "Tarde", 3000);
        mecanico.adicionarFerramentas("Chave inglesa");
        mecanico.adicionarFerramentas("Macaco hidraulico");
        fazenda.getFuncionarios().adicionar(mecanico);

        fazenda.getFuncionarios().adicionar(new Veterinario(4, "Beatriz Rocha", "444.444.444-44", "Manha", 4500, "CRMV-SP 12345"));
        fazenda.getFuncionarios().adicionar(new Motorista(5, "Pedro Alves", "555.555.555-55", "Tarde", 2800, "12345678900"));

        fazenda.getFornecedores().adicionar(new Fornecedor("Agro Insumos Ltda", "12.345.678/0001-90", 3500));
        fazenda.getFornecedores().adicionar(new Fornecedor("Racoes Boa Vista", "98.765.432/0001-10", 2000));
    }
}