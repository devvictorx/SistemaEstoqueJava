package excecoes;

public class EstoqueInsuficienteException extends Exception {
    private static final long serialVersionUID = 1L;
    private final int estoqueAtual;

    public EstoqueInsuficienteException(String mensagem, int estoqueAtual) {
        super(mensagem);
        this.estoqueAtual = estoqueAtual;
    }

    public int getEstoqueAtual() {
        return estoqueAtual;
    }
}