package modelo;

// Classe abstrata: não pode ser instanciada diretamente
public abstract class Produto {
    private int id;
    private String nome;
    private double precoCusto;
    private int quantidadeEmEstoque; // Encapsulamento

    public Produto(int id, String nome, double precoCusto, int quantidadeEmEstoque) {
        this.id = id;
        this.nome = nome;
        this.precoCusto = precoCusto;
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }
    
    // Construtor sem ID (para novos produtos a serem inseridos)
    public Produto(String nome, double precoCusto, int quantidadeEmEstoque) {
        this(-1, nome, precoCusto, quantidadeEmEstoque);
    }
    
    // Métodos abstratos para Polimorfismo: devem ser implementados nas subclasses
    public abstract double calcularPrecoVenda();
    public abstract String getTipo();

    // Sobrescrita de toString para base
    @Override
    public String toString() {
        return "ID: " + id + 
               ", Nome: " + nome + 
               ", Tipo: " + getTipo() +
               ", Custo: R$" + String.format("%.2f", precoCusto) +
               ", Estoque: " + quantidadeEmEstoque;
    }

    // Getters e Setters (Encapsulamento)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getPrecoCusto() { return precoCusto; }
    
    public void setPrecoCusto(double precoCusto) { 
        if (precoCusto < 0) {
            // Validação de dados no setter
            throw new IllegalArgumentException("Preço de custo não pode ser negativo.");
        }
        this.precoCusto = precoCusto; 
    }
    
    public int getQuantidadeEmEstoque() { return quantidadeEmEstoque; }
    public void setQuantidadeEmEstoque(int quantidadeEmEstoque) { this.quantidadeEmEstoque = quantidadeEmEstoque; }
}