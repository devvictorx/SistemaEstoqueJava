package principal;

import dao.ProdutoDAO;
import modelo.Produto;
import modelo.ProdutoDigital;
import modelo.ProdutoFisico;
import excecoes.EstoqueInsuficienteException;

import java.util.List;

public class SistemaEstoque {

    public static void main(String[] args) {
        ProdutoDAO dao = new ProdutoDAO();

        System.out.println("--- INICIANDO TESTE DO SISTEMA ---");
        System.out.println("Atenção: A primeira operação de banco pode falhar se o MySQL estiver desligado ou credenciais erradas!");

        try {
            // ----------------------------------------------------
            // 1. CREATE (Inserção) - Demonstra Herança e persistência
            // ----------------------------------------------------
            Produto livro = new ProdutoFisico("Livro Java Master", 50.00, 10, 0.8);
            Produto curso = new ProdutoDigital("Curso POO Completo", 120.00, 50, "http://curso.online/poo");
            
            System.out.println("\n--- 1. INSERINDO PRODUTOS (CREATE) ---");
            dao.inserir(livro); 
            dao.inserir(curso);

            // ----------------------------------------------------
            // 2. READ (Listagem com Polimorfismo)
            // ----------------------------------------------------
            System.out.println("\n--- 2. LISTAGEM ATUAL (READ) ---");
            List<Produto> produtos = dao.listarTodos();
            for (Produto p : produtos) {
                // Polimorfismo: o método toString() correto de ProdutoFisico ou ProdutoDigital é chamado.
                System.out.println(p);
            }
            
            // ----------------------------------------------------
            // 3. UPDATE (Saída e Teste de Exceção)
            // ----------------------------------------------------
            int idLivro = livro.getId(); 
            try {
                // 3.1 Venda válida
                dao.atualizarEstoque(idLivro, 5, false); 
                System.out.println("\n3.1 Saída de 5 unidades para o Livro ID " + idLivro + " realizada.");

                // 3.2 Teste de Exceção Personalizada (Deve falhar)
                System.out.println("\n--- 3.2 TESTE DE EXCEÇÃO (Saída de 500) ---");
                dao.atualizarEstoque(idLivro, 500, false);
                
            } catch (EstoqueInsuficienteException e) {
                // Captura a exceção personalizada (Requisito)
                System.err.println("🚨 EXCEÇÃO CAPTURADA: " + e.getMessage());
            }

            // ----------------------------------------------------
            // 4. DELETE (Remoção)
            // ----------------------------------------------------
            int idCurso = curso.getId();
            dao.deletar(idCurso);
            System.out.println("\n--- 4. DELETANDO PRODUTO (DELETE) ---");
            System.out.println("Produto ID " + idCurso + " (Curso POO) deletado.");
            
            // Confirma a listagem final (o item deletado não deve aparecer)
            System.out.println("\n--- LISTAGEM FINAL ---");
            dao.listarTodos().forEach(System.out::println);

        } catch (RuntimeException e) {
            // Este bloco captura erros lançados pelo DAO, como a falha de conexão SQL.
            System.err.println("\n---------------------------------------------------------");
            System.err.println("🚨 ERRO CRÍTICO: Falha na operação de Banco de Dados!");
            System.err.println("Mensagem: " + e.getMessage());
            System.err.println("CAUSA: " + e.getCause().getMessage());
            System.err.println("Ação: Verifique se o MySQL Server está LIGADO e se o USUARIO/SENHA em util/Conexao.java estão corretos.");
            System.err.println("---------------------------------------------------------");
        }
        
        System.out.println("\nSistema encerrado. (Verifique o arquivo 'sistema_estoque.log').");
    }
}