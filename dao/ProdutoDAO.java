package dao;

import modelo.Produto;
import modelo.ProdutoFisico;
import modelo.ProdutoDigital;
import util.Conexao;
import util.LogThread;
import excecoes.EstoqueInsuficienteException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    // CREATE (Inserir Produto) - Usa Transação e Herança
    public void inserir(Produto produto) {
        String sqlProduto = "INSERT INTO Produto (nome, precoCusto, quantidadeEmEstoque, tipo) VALUES (?, ?, ?, ?)";
        String sqlFisico = "INSERT INTO ProdutoFisico (id_produto, peso) VALUES (?, ?)";

        Connection conn = null;
        PreparedStatement stmtProduto = null;
        PreparedStatement stmtFisico = null;
        ResultSet rs = null;

        try {
            conn = Conexao.getConnection(); 
            conn.setAutoCommit(false); // Inicia a transação

            // 1. Insere na tabela Produto (Superclasse)
            stmtProduto = conn.prepareStatement(sqlProduto, Statement.RETURN_GENERATED_KEYS);
            stmtProduto.setString(1, produto.getNome());
            stmtProduto.setDouble(2, produto.getPrecoCusto());
            stmtProduto.setInt(3, produto.getQuantidadeEmEstoque());

            String tipo = (produto instanceof ProdutoFisico) ? "FISICO" : "DIGITAL";
            stmtProduto.setString(4, tipo);
            
            stmtProduto.executeUpdate();

            // 2. Recupera o ID gerado e o associa ao objeto
            rs = stmtProduto.getGeneratedKeys();
            if (rs.next()) {
                int idGerado = rs.getInt(1);
                produto.setId(idGerado); 

                // 3. Insere na tabela específica (Subclasse)
                if (produto instanceof ProdutoFisico) {
                    ProdutoFisico pf = (ProdutoFisico) produto;
                    stmtFisico = conn.prepareStatement(sqlFisico);
                    stmtFisico.setInt(1, idGerado);
                    stmtFisico.setDouble(2, pf.getPeso());
                    stmtFisico.executeUpdate();
                } 

                // 4. Salva log em paralelo (Threads)
                new Thread(new LogThread("Produto Inserido: " + produto.getNome() + " (ID: " + idGerado + ")")).start();
            }

            conn.commit(); // Confirma a transação

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // Desfaz a transação
            } catch (SQLException ex) {
                System.err.println("Erro ao tentar rollback: " + ex.getMessage()); 
            }
            throw new RuntimeException("Erro ao inserir produto no banco de dados.", e); 
        } finally {
            Conexao.close(rs);
            Conexao.close(stmtProduto);
            Conexao.close(stmtFisico);
            Conexao.close(conn);
        }
    }

    // READ (Listar Todos) - Demonstra Polimorfismo na instanciação
    public List<Produto> listarTodos() {
        // LEFT JOIN para buscar atributos específicos (peso) de ProdutoFisico
        String sql = "SELECT p.*, pf.peso FROM Produto p LEFT JOIN ProdutoFisico pf ON p.id = pf.id_produto";
        List<Produto> produtos = new ArrayList<>();

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produto produto;
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                double precoCusto = rs.getDouble("precoCusto");
                int estoque = rs.getInt("quantidadeEmEstoque");
                String tipo = rs.getString("tipo");

                // Polimorfismo: instancia a subclasse correta com base no campo 'tipo'
                if ("FISICO".equals(tipo)) {
                    double peso = rs.getDouble("peso");
                    produto = new ProdutoFisico(id, nome, precoCusto, estoque, peso);
                } else {
                    produto = new ProdutoDigital(id, nome, precoCusto, estoque, "http://link.digital/" + id);
                }
                
                produtos.add(produto);
            }
            new Thread(new LogThread("Listagem de produtos executada.")).start();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar produtos.", e);
        }
        return produtos;
    }

    // UPDATE (Atualizar Estoque) - Demonstra Exceção Personalizada
    public void atualizarEstoque(int idProduto, int quantidade, boolean ehEntrada) throws EstoqueInsuficienteException {
        String sqlConsulta = "SELECT quantidadeEmEstoque FROM Produto WHERE id = ?";
        String sqlAtualiza = "UPDATE Produto SET quantidadeEmEstoque = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = Conexao.getConnection();
            conn.setAutoCommit(false); 

            // 1. Consulta o estoque atual
            int estoqueAtual = 0;
            try (PreparedStatement stmtConsulta = conn.prepareStatement(sqlConsulta)) {
                stmtConsulta.setInt(1, idProduto);
                try (ResultSet rs = stmtConsulta.executeQuery()) {
                    if (rs.next()) {
                        estoqueAtual = rs.getInt("quantidadeEmEstoque");
                    } else {
                        throw new RuntimeException("Produto com ID " + idProduto + " não encontrado.");
                    }
                }
            }

            int novoEstoque;
            if (ehEntrada) {
                novoEstoque = estoqueAtual + quantidade;
            } else {
                // Saída (Venda)
                if (estoqueAtual < quantidade) {
                    // Lança a exceção personalizada (Requisito)
                    throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para o produto ID " + idProduto + ". Necessário: " + quantidade + ", Disponível: " + estoqueAtual,
                        estoqueAtual
                    );
                }
                novoEstoque = estoqueAtual - quantidade;
            }

            // 2. Atualiza o estoque
            try (PreparedStatement stmtAtualiza = conn.prepareStatement(sqlAtualiza)) {
                stmtAtualiza.setInt(1, novoEstoque);
                stmtAtualiza.setInt(2, idProduto);
                stmtAtualiza.executeUpdate();
            }

            conn.commit(); 
            
            String operacao = ehEntrada ? "Entrada" : "Saída";
            new Thread(new LogThread(operacao + " de Estoque do ID " + idProduto + ": " + quantidade + " unidades. Novo estoque: " + novoEstoque)).start();

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Erro ao tentar rollback: " + ex.getMessage());
            }
            throw new RuntimeException("Erro de SQL ao atualizar estoque.", e);
        } finally {
            Conexao.close(conn);
        }
    }
    
    // DELETE (Remover Produto)
    public void deletar(int idProduto) {
        String sqlFisico = "DELETE FROM ProdutoFisico WHERE id_produto = ?";
        String sqlProduto = "DELETE FROM Produto WHERE id = ?";
        
        Connection conn = null;
        
        try {
            conn = Conexao.getConnection();
            conn.setAutoCommit(false);

            // 1. Remove ProdutoFisico (se existir)
            try(PreparedStatement stmtFisico = conn.prepareStatement(sqlFisico)){
                stmtFisico.setInt(1, idProduto);
                stmtFisico.executeUpdate();
            }
            
            // 2. Remove Produto
            try(PreparedStatement stmtProduto = conn.prepareStatement(sqlProduto)){
                stmtProduto.setInt(1, idProduto);
                stmtProduto.executeUpdate();
            }

            conn.commit();
            
            new Thread(new LogThread("Produto Deletado: ID " + idProduto)).start();

        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("Erro ao tentar rollback: " + ex.getMessage()); 
            }
            throw new RuntimeException("Erro ao deletar produto do banco de dados.", e);
        } finally {
            Conexao.close(conn);
        }
    }
}