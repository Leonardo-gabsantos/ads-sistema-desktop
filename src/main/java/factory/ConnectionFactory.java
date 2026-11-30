package factory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnectionFactory {

    // Arquivo com URL, usuário e senha (fica na raiz do projeto e NÃO vai para o GitHub)
    private static final String ARQUIVO_CONFIG = "db.properties";

    private static String url;
    private static String usuario;
    private static String senha;

    // Construtor privado: ninguém precisa criar objetos desta classe
    private ConnectionFactory() {
    }

    /**
     * Abre e devolve uma nova conexão com o banco.
     * Quem chamar deve fechar a conexão (use try-with-resources no DAO).
     */
    public static Connection getConnection() {
        carregarConfiguracao();
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados: " + e.getMessage(), e);
        }
    }

    /** Lê o db.properties uma única vez (na primeira conexão). */
    private static synchronized void carregarConfiguracao() {
        if (url != null) return;

        Path arquivo = Paths.get(ARQUIVO_CONFIG);
        if (!Files.exists(arquivo)) {
            throw new RuntimeException("Arquivo " + ARQUIVO_CONFIG + " não encontrado em "
                + arquivo.toAbsolutePath().getParent()
                + ".\nCopie o db.properties.example, renomeie para db.properties e preencha a senha.");
        }

        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(arquivo)) {
            props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler " + ARQUIVO_CONFIG + ": " + e.getMessage(), e);
        }

        url = props.getProperty("db.url");
        usuario = props.getProperty("db.usuario");
        senha = props.getProperty("db.senha", "");

        if (url == null || usuario == null) {
            url = null; // força nova leitura depois de corrigir o arquivo
            throw new RuntimeException("O " + ARQUIVO_CONFIG + " precisa ter db.url e db.usuario preenchidos.");
        }
    }

    // Teste rápido: rode este main para conferir se a conexão funciona
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Conexão realizada com sucesso!");
        } catch (Exception e) {
            System.out.println("Falha na conexão: " + e.getMessage());
        }
    }
}