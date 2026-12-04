package fazenda.model.commercial;

import fazenda.model.interfaces.Pagavel;

public class Fornecedor implements Pagavel {
    private String nome;
    private String cnpj;
    private double valorContrato;

    public Fornecedor(String nome, String cnpj, double valorContrato) {
        this.nome = nome;
        this.cnpj = cnpj;
        if(valorContrato < 0) {
            throw new IllegalArgumentException("Digite um valor de contrato valido.");
        }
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
        return "Fornecedor - " + nome + " | CNPJ: " + cnpj;
    }
}
