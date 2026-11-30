package dao;

import factory.ConnectionFactory;
import modelo.Raca;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RacaDAO {

    // ===================== INSERIR =====================

    public void inserir(Raca r) {
        // Regra: não permitir a mesma raça para o mesmo tipo de animal
        if (existeRaca(r.getNomeRaca(), r.getTipoAnimal(), 0)) {
            throw new IllegalArgumentException("Já existe a raça \"" + r.getNomeRaca()
                + "\" para " + r.getTipoAnimal() + ". Se ela estiver inativa, habilite-a.");
        }

        String sql = "INSERT INTO raca (nome_raca, tipo_animal, status) VALUES (?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, r.getNomeRaca());
            stmt.setString(2, r.getTipoAnimal());
            stmt.setBoolean(3, r.isStatus());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    r.setIdRaca(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir raça: " + e.getMessage(), e);
        }
    }

    // ===================== ALTERAR =====================

    /** Altera nome e tipo. O ID não é alterado: ele só é usado no WHERE. */
    public void alterar(Raca r) {
        if (existeRaca(r.getNomeRaca(), r.getTipoAnimal(), r.getIdRaca())) {
            throw new IllegalArgumentException("Já existe outra raça \"" + r.getNomeRaca()
                + "\" para " + r.getTipoAnimal() + ".");
        }

        String sql = "UPDATE raca SET nome_raca = ?, tipo_animal = ? WHERE id_raca = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, r.getNomeRaca());
            stmt.setString(2, r.getTipoAnimal());
            stmt.setInt(3, r.getIdRaca());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar raça: " + e.getMessage(), e);
        }
    }

    // ===================== EXCLUSÃO LÓGICA =====================

    public void desabilitar(int idRaca) {
        alterarStatus(idRaca, false);
    }

    public void habilitar(int idRaca) {
        alterarStatus(idRaca, true);
    }

    private void alterarStatus(int idRaca, boolean status) {
        String sql = "UPDATE raca SET status = ? WHERE id_raca = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, status);
            stmt.setInt(2, idRaca);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar status da raça: " + e.getMessage(), e);
        }
    }

    // ===================== CONSULTAS =====================

    /** Consulta padrão: só raças ativas. */
    public List<Raca> listarAtivos() {
        return pesquisar("", null, false);
    }

    /** Raças ativas de um tipo (usado na tela de animal). */
    public List<Raca> listarAtivosPorTipo(String tipoAnimal) {
        return pesquisar("", tipoAnimal, false);
    }

    /**
     * Pesquisa com filtros opcionais.
     * nome: parte do nome ("" = qualquer); tipo: "Cachorro", "Gato" ou null (= todos);
     * incluirInativos: false = só ativos (consulta padrão).
     */
    public List<Raca> pesquisar(String nome, String tipo, boolean incluirInativos) {
        StringBuilder sql = new StringBuilder("SELECT * FROM raca WHERE nome_raca LIKE ?");
        List<Object> parametros = new ArrayList<>();
        parametros.add("%" + (nome == null ? "" : nome.trim()) + "%");

        if (tipo != null) {
            sql.append(" AND tipo_animal = ?");
            parametros.add(tipo);
        }
        if (!incluirInativos) {
            sql.append(" AND status = TRUE");
        }
        sql.append(" ORDER BY tipo_animal, nome_raca");

        return listar(sql.toString(), parametros.toArray());
    }

    /** Busca pelo ID (ativa ou não). Retorna null se não achar. */
    public Raca buscarPorId(int idRaca) {
        List<Raca> lista = listar("SELECT * FROM raca WHERE id_raca = ?", idRaca);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Verifica se já existe a raça para o tipo (ativa ou inativa).
     * idIgnorar: ID da própria raça ao alterar (use 0 ao inserir).
     */
    public boolean existeRaca(String nomeRaca, String tipoAnimal, int idIgnorar) {
        String sql = "SELECT COUNT(*) FROM raca WHERE nome_raca = ? AND tipo_animal = ? AND id_raca <> ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nomeRaca.trim());
            stmt.setString(2, tipoAnimal);
            stmt.setInt(3, idIgnorar);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar raça: " + e.getMessage(), e);
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    private List<Raca> listar(String sql, Object... parametros) {
        List<Raca> racas = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                stmt.setObject(i + 1, parametros[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Raca r = new Raca();
                    r.setIdRaca(rs.getInt("id_raca"));
                    r.setNomeRaca(rs.getString("nome_raca"));
                    r.setTipoAnimal(rs.getString("tipo_animal"));
                    r.setStatus(rs.getBoolean("status"));
                    racas.add(r);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar raças: " + e.getMessage(), e);
        }
        return racas;
    }
}