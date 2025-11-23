-- CRIAÇÃO DA TABELA PRODUTO (Superclasse)
CREATE TABLE Produto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    precoCusto DOUBLE NOT NULL,
    quantidadeEmEstoque INT NOT NULL,
    tipo VARCHAR(50) NOT NULL -- Campo para Polimorfismo ("FISICO" ou "DIGITAL")
);

-- CRIAÇÃO DA TABELA PRODUTOFISICO (Subclasse - Relação 1:1)
CREATE TABLE ProdutoFisico (
    id_produto INT PRIMARY KEY,
    peso DOUBLE,
    -- Chave estrangeira que garante o relacionamento com a tabela Produto
    FOREIGN KEY (id_produto) REFERENCES Produto(id) ON DELETE CASCADE
);