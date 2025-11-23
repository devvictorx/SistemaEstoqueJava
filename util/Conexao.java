package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Conexao {
    
    // URL de Conexão MySQL padrão (porta 3306)
    // estoque_db é o nome do banco de dados
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/estoque_db?useSSL=false&serverTimezone=UTC"; 
    
    // 🚨 ATENÇÃO: USUÁRIO E SENHA DO SEU MYSQL
    // Use 'root' se você estiver usando XAMPP/WAMP.
    // util/Conexao.java
private static final String USUARIO = "root";       
private static final String SENHA = ""; // 

    static {
        try {
            // Carrega o driver do MySQL
            Class.forName("com.mysql.cj.jdbc.Driver"); 
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver JDBC MySQL não encontrado. Verifique o JAR.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        // Tenta estabelecer a conexão com as credenciais
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
    
    // Métodos auxiliares para fechar recursos
    public static void close(AutoCloseable resource) {
        if (resource != null) {
            try {
                resource.close();
            } catch (Exception e) {
                // Silencia a exceção para não interromper o código
            }
        }
    }

    // Sobrecarga para compatibilidade com o DAO
    public static void close(Connection conn) { close((AutoCloseable) conn); }
    public static void close(PreparedStatement stmt) { close((AutoCloseable) stmt); }
    public static void close(ResultSet rs) { close((AutoCloseable) rs); }
}