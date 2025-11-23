package util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogThread implements Runnable {
    private final String mensagem;
    private static final String ARQUIVO_LOG = "sistema_estoque.log";

    public LogThread(String mensagem) {
        // Inclui o nome da thread na mensagem para melhor rastreamento
        this.mensagem = "[" + Thread.currentThread().getName() + "] " + mensagem;
    }

    @Override
    public void run() {
        // Formato para data e hora
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String timestamp = LocalDateTime.now().format(dtf);

        try (FileWriter fw = new FileWriter(ARQUIVO_LOG, true);
             PrintWriter pw = new PrintWriter(fw)) {
            
            // Escreve o log no arquivo
            pw.println(timestamp + " - " + this.mensagem);
            
            // Opcional: Imprimir no console para feedback imediato
            // System.out.println("LOG: " + this.mensagem); 
            
        } catch (IOException e) {
            System.err.println("Erro ao escrever no arquivo de log: " + e.getMessage());
        }
    }
}