import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class StockService {

    // 1. INSERIR PEÇA NO SQLITE
    public boolean inserir(String nome, String categoria, int quantidade, double preco, String fornecedor) {
        if (nome == null || nome.isBlank()) return false;
        if (categoria == null || categoria.isBlank()) return false;
        if (fornecedor == null || fornecedor.isBlank()) return false;
        if (quantidade < 0) return false;
        if (preco <= 0) return false;

        // Verifica nomes iguais antes de mandar pro banco
        if (Database.pecaDuplicada(nome, categoria, fornecedor)) {
            System.out.println("[StockService] Duplicado rejeitado: " + nome);
            return false;
        }
        String sql = "INSERT INTO pecas (nome, categoria, quantidade, preco, fornecedor) VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = Database.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);
            pstmt.setString(2, categoria);
            pstmt.setInt(3, quantidade);
            pstmt.setDouble(4, preco);
            pstmt.setString(5, fornecedor);

            pstmt.executeUpdate();
            System.out.println("[StockService] Peça inserida com sucesso!");
            return true;

        } catch (SQLException e) {
            System.out.println("[StockService] Erro ao inserir: " + e.getMessage());
            return false;
        }
    }

    // LISTAR TODAS AS PEÇAS DO SQLITE
    public List<Peca> listar() {
        List<Peca> lista = new ArrayList<>();
        String sql = "SELECT * FROM pecas;";

        try (Connection conn = Database.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Peca p = new Peca(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("categoria"),
                        rs.getInt("quantidade"),
                        rs.getDouble("preco"),
                        rs.getString("fornecedor")
                );
                lista.add(p);
            }

        } catch (SQLException e) {
            System.out.println("[StockService] Erro ao listar: " + e.getMessage());
        }
        return lista;
    }

    // ELIMINAR PEÇA POR ID
    public boolean eliminar(int id) {
        if (!Database.pecaExiste(id)) {
            System.out.println("[StockService] Peça #" + id + " não existe.");
            return false;
        }

        String sql = "DELETE FROM pecas WHERE id = ?;";

        try (Connection conn = Database.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("[StockService] Peça #" + id + " eliminada.");
            return true;

        } catch (SQLException e) {
            System.out.println("[StockService] Erro ao eliminar: " + e.getMessage());
            return false;
        }
    }

    // EDITAR PEÇA EXISTENTE
    public boolean editar(int id, String nome, String categoria, int quantidade, double preco, String fornecedor) {
        if (!Database.pecaExiste(id)) return false;
        if (nome == null || nome.isBlank()) return false;
        if (categoria == null || categoria.isBlank()) return false;
        if (fornecedor == null || fornecedor.isBlank()) return false;
        if (quantidade < 0) return false;
        if (preco <= 0) return false;

        // Exclui o próprio ID da verificação de duplicado
        if (Database.pecaDuplicada(nome, categoria, fornecedor, id)) {
            System.out.println("[StockService] Edição rejeitada — já existe outra peça igual.");
            return false;
        }

        String sql = "UPDATE pecas SET nome = ?, categoria = ?, quantidade = ?, preco = ?, fornecedor = ? WHERE id = ?;";

        try (Connection conn = Database.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);
            pstmt.setString(2, categoria);
            pstmt.setInt(3, quantidade);
            pstmt.setDouble(4, preco);
            pstmt.setString(5, fornecedor);
            pstmt.setInt(6, id);

            pstmt.executeUpdate();
            System.out.println("[StockService] Peça #" + id + " atualizada.");
            return true;

        } catch (SQLException e) {
            System.out.println("[StockService] Erro ao editar: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> obterResumo() {
        Map<String, Object> resumo = new HashMap<>();

        // Consulta SQL que faz a soma e contagem diretamente no SQLite
        String sql = "SELECT COUNT(*) as total_itens, " +
                "SUM(quantidade * preco) as valor_total, " +
                "SUM(CASE WHEN quantidade < 5 THEN 1 ELSE 0 END) as stock_baixo " +
                "FROM pecas;";

        try (Connection conn = Database.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                resumo.put("totalPecas", rs.getInt("total_itens"));
                resumo.put("valorTotal", rs.getDouble("valor_total"));
                resumo.put("stockBaixo", rs.getInt("stock_baixo"));
            }

        } catch (SQLException e) {
            System.out.println("[StockService] Erro ao calcular resumo: " + e.getMessage());
        }
        return resumo;
    }
}