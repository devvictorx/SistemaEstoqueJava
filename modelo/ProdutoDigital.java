package modelo;

// Herança: ProdutoDigital é um Produto
public class ProdutoDigital extends Produto {
    private String linkDownload; // Atributo específico

    public ProdutoDigital(int id, String nome, double precoCusto, int quantidadeEmEstoque, String linkDownload) {
        super(id, nome, precoCusto, quantidadeEmEstoque);
        this.linkDownload = linkDownload;
    }
    
    public ProdutoDigital(String nome, double precoCusto, int quantidadeEmEstoque, String linkDownload) {
        super(nome, precoCusto, quantidadeEmEstoque);
        this.linkDownload = linkDownload;
    }

    // Implementação de método abstrato (Polimorfismo)
    @Override
    public double calcularPrecoVenda() {
        // Regra de cálculo para Digital: Custo + 75% de margem (sem custo de envio)
        return getPrecoCusto() * 1.75;
    }

    @Override
    public String getTipo() {
        return "DIGITAL";
    }
    
    @Override
    public String toString() {
        // Sobrescreve o toString para adicionar informações específicas
        return super.toString() + ", Download: " + linkDownload + String.format(", Venda: R$%.2f", calcularPrecoVenda());
    }

    // Getter e Setter
    public String getLinkDownload() { return linkDownload; }
    public void setLinkDownload(String linkDownload) { this.linkDownload = linkDownload; }
}