import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    // Nome do arquivo onde os dados da oficina vão ficar trancados
    private static final String URL = "jdbc:sqlite:oficina.db";

    // Método que abre a porta de comunicação com o banco de dados
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Cria a tabela de stock
    public static void inicializarBanco() {
        String sql = "CREATE TABLE IF NOT EXISTS pecas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nome TEXT NOT NULL, " +
                "categoria TEXT NOT NULL, " +
                "quantidade INTEGER NOT NULL, " +
                "preco REAL NOT NULL, " +
                "fornecedor TEXT NOT NULL" +
                ");";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);
            System.out.println("[SQLite] Base de dados e tabela ligadas com sucesso!");

        } catch (SQLException e) {
            System.out.println("[SQLite] Erro ao criar a tabela: " + e.getMessage());
        }
    }

    // Verifica se existe uma peça com este ID
    public static boolean pecaExiste(int id) {
        String sql = "SELECT COUNT(*) FROM pecas WHERE id = ?;";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("[Database] Erro ao verificar peça: " + e.getMessage());
        }
        return false;
    }

    // Verifica se já existe uma peça com o mesmo nome, categoria e fornecedor
// LOWER() garante que "Filtro" e "filtro" são tratados como iguais
    public static boolean pecaDuplicada(String nome, String categoria, String fornecedor) {
        String sql = "SELECT COUNT(*) FROM pecas WHERE LOWER(nome) = LOWER(?) " +
                "AND LOWER(categoria) = LOWER(?) " +
                "AND LOWER(fornecedor) = LOWER(?);";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);
            pstmt.setString(2, categoria);
            pstmt.setString(3, fornecedor);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0; // true = já existe
            }

        } catch (SQLException e) {
            System.out.println("[Database] Erro ao verificar duplicado: " + e.getMessage());
        }
        return false;
    }

    // Versão para EDIÇÃO — exclui o próprio ID da verificação
// Sem isto, ao editar uma peça o sistema encontrava ela própria e recusava
    public static boolean pecaDuplicada(String nome, String categoria, String fornecedor, int excluirId) {
        String sql = "SELECT COUNT(*) FROM pecas WHERE LOWER(nome) = LOWER(?) " +
                "AND LOWER(categoria) = LOWER(?) " +
                "AND LOWER(fornecedor) = LOWER(?) " +
                "AND id != ?;"; // ignora a peça que está a ser editada

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);
            pstmt.setString(2, categoria);
            pstmt.setString(3, fornecedor);
            pstmt.setInt(4, excluirId);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("[Database] Erro ao verificar duplicado na edição: " + e.getMessage());
        }
        return false;
    }
}