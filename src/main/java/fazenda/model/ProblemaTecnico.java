package fazenda.model;

public class ProblemaTecnico implements Comparable<ProblemaTecnico> {
    private Trator trator;
    private String descricao;
    private int prioridade;

    public ProblemaTecnico(Trator t, String descricao, int prioridade) {
        this.trator = t;
        this.descricao = descricao;
        if(prioridade < 1 || prioridade > 5) {
            throw new IllegalArgumentException("Digite uma prioridade valida.");
        }
        this.prioridade = prioridade;
    }

    public Trator getTrator() {
        return trator;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getPrioridade() {
        return prioridade;
    }

    @Override
    public int compareTo(ProblemaTecnico outro) {
        if(this.prioridade > outro.prioridade) {
            return -1;
        } else if(this.prioridade < outro.prioridade) {
            return 1;
        }
        return 0;
    }

    @Override
    public String toString() {
        return "[prioridade " + prioridade + "] " + trator.getModelo() + ": " + descricao;
    }
}
