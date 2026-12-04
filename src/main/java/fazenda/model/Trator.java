package fazenda.model;
import fazenda.model.interfaces.Vendavel;

public class Trator implements Vendavel {
    private static final int LIMITE_HORAS = 40;

    private String modelo;
    private int ano;
    private double valor;
    private boolean quebrado;
    private int horasUso;

    public Trator(String modelo, int ano, double valor) {
        this.modelo = modelo;
        if(ano < 0) {
            throw new IllegalArgumentException("Digite um ano valido.");
        }
        if(valor < 0) {
            throw new IllegalArgumentException("Digite um valor valido.");
        }
        this.ano = ano;
        this.valor = valor;
        this.quebrado = false;
        this.horasUso = 0;
    }

    @Override
    public double getPreco() {
        return valor;
    }

    public String getModelo() {
        return modelo;
    }

    public boolean estaQuebrado() {
        return quebrado;
    }

    public void usar(int horas) {
        if(horas < 0) {
            throw new IllegalArgumentException("Digite uma quantidade de horas valida.");
        }
        horasUso+= horas;
        if(horasUso >= LIMITE_HORAS) {
            quebrado = true;
        }
    }

    public void reparar() {
        quebrado = false;
        horasUso = 0;
    }

    @Override
    public String toString() {
        return "Trator " + modelo + " (" + ano + ") | uso: " + horasUso + "/" + LIMITE_HORAS + " h | situacao: " + (quebrado ? "QUEBRADO" : "funcionando") + " | R$ " + String.format("%.2f", valor);
    }
}
