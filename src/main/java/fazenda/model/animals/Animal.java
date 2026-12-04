package fazenda.model.animals;

import fazenda.exception.AnimalDoenteException;
import fazenda.model.interfaces.Vendavel;

public abstract class Animal implements Vendavel {
    protected static final int LIMITE_PRODUCAO = 5;

    private String nome;
    private double peso;
    private int idade;
    private double precoBase;
    private boolean vendido;
    private boolean doente;
    private int producaoAcumulada;
    
    public Animal(String nome, double peso, int idade, double precoBase) {
        this.nome = nome;
        if(idade < 0) {
            throw new IllegalArgumentException("Digite uma idade valida.");
        }
        if(peso < 0) {
            throw new IllegalArgumentException("Digite um peso valido.");
        }
        if(precoBase < 0) {
            throw new IllegalArgumentException("Digite uma preco positivo.");
        }
        this.peso = peso;
        this.idade = idade;
        this.precoBase = precoBase;
        this.vendido = false;
        this.doente = false;
        this.producaoAcumulada = 0;
    }

    public String getNome() {
        return nome;
    }

    public double getPeso() {
        return peso;
    }

    public int getIdade() {
        return idade;
    }

    public boolean estaVendido() {
        return vendido;
    }

    public boolean estaDoente() {
        return doente;
    }

    public void vender() {
        vendido = true;
    }

    public void curar() {
        doente = false;
        producaoAcumulada = 0;
    }


    @Override 
    public double getPreco() {
        return precoBase;
    }

    public void registrarProducao() throws AnimalDoenteException {
        if(doente) {
            throw new AnimalDoenteException(nome + " esta doente e nao pode produzir. Chame o veterinario.");
        }
        producaoAcumulada++;
        if(producaoAcumulada >= LIMITE_PRODUCAO) {
            doente = true;
        }
    }

    @Override
    public String toString() {
        return  nome + " | idade: " + idade + " | peso: " + peso + " kg | saude: " + (doente ? "DOENTE" : "saudavel") + " | producao: " + producaoAcumulada + "/" + LIMITE_PRODUCAO + " | R$ " + String.format("%.2f", precoBase);
    }

}
