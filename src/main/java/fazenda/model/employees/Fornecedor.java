package fazenda.model.employees;

import fazenda.model.Pagavel;

public class Fornecedor implements Pagavel {
    private String nome;
    private String cnpj;
    private double valorContrato;

    public Fornecedor(String nome, String cnpj, double valorContrato) {
        this.nome = nome;
        this.cnpj = cnpj;
        this.valorContrato = valorContrato;
    }

    @Override
    public double getValorPagamento() {
        return valorContrato;
    }

    public String getNome() {
        return nome;
    }
    public String getCnpj() {
        return cnpj;
    }

    @Override
    public String toString() {
        return String.format("Fornecedor %s (contrato R$ %.2f)", nome, valorContrato);
    }
}
