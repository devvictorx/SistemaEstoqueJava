package modelo;

// Herança: ProdutoFisico é um Produto
public class ProdutoFisico extends Produto {
    private double peso; // Atributo específico

    public ProdutoFisico(int id, String nome, double precoCusto, int quantidadeEmEstoque, double peso) {
        super(id, nome, precoCusto, quantidadeEmEstoque);
        this.peso = peso;
    }
    
    public ProdutoFisico(String nome, double precoCusto, int quantidadeEmEstoque, double peso) {
        super(nome, precoCusto, quantidadeEmEstoque);
        this.peso = peso;
    }

    // Implementação de método abstrato (Polimorfismo)
    @Override
    public double calcularPrecoVenda() {
        // Regra de cálculo para Físico: Custo + 50% de margem + custo de peso
        return getPrecoCusto() * 1.50 + (peso * 10); // Exemplo: R$10 por kg
    }

    @Override
    public String getTipo() {
        return "FISICO";
    }
    
    @Override
    public String toString() {
        // Sobrescreve o toString para adicionar informações específicas
        return super.toString() + String.format(", Peso: %.2f kg", peso) + String.format(", Venda: R$%.2f", calcularPrecoVenda());
    }

    // Getter e Setter
    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }
}