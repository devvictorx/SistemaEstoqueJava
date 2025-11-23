-- CRIAÇÃO DO BANCO DE DADOS
CREATE DATABASE IF NOT EXISTS estoque_db;
USE estoque_db;

-- 1. TABELA PRODUTO (Superclasse)
-- AUTO_INCREMENT é a chave primária auto-gerada no MySQL
CREATE TABLE IF NOT EXISTS Produto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    precoCusto DOUBLE NOT NULL,
    quantidadeEmEstoque INT NOT NULL,
    -- Tipo para demonstrar polimorfismo (FISICO ou DIGITAL)
    tipo VARCHAR(10) NOT NULL
);

-- 2. TABELA PRODUTOFISICO (Subclasse - Relação 1:1 com Produto)
CREATE TABLE IF NOT EXISTS ProdutoFisico (
    id_produto INT PRIMARY KEY,
    peso DOUBLE NOT NULL,
    -- Chave estrangeira que referencia a tabela Produto
    FOREIGN KEY (id_produto) REFERENCES Produto(id) ON DELETE CASCADE
);

-- 3. INSERÇÕES INICIAIS (Opcional, mas útil para testes)
INSERT INTO Produto (nome, precoCusto, quantidadeEmEstoque, tipo) VALUES
('Livro Java Avancado', 35.00, 100, 'FISICO'),
('Licenca Software X', 150.00, 500, 'DIGITAL');

INSERT INTO ProdutoFisico (id_produto, peso) VALUES
(1, 0.5); -- Peso do Livro Java Avancado