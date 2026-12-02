package Shoppe.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexaoDB {

    private static ConexaoDB instancia;
    private Connection conexao;

    private static final String URL = "jdbc:postgresql://localhost:5432/shoppe_db";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "1234";

    private ConexaoDB() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver JDBC do PostgreSQL nao encontrado nas Libraries!", e);
        }
    }

    public static synchronized ConexaoDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexaoDB();
        }
        return instancia;
    }

    public Connection getConexao() throws SQLException {
        if (conexao == null || conexao.isClosed()) {
            conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
        }
        return conexao;
    }
}