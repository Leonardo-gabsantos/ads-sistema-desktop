package dao;

import factory.ConnectionFactory;
import modelo.Animal;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO {

    // SELECT base: traz o animal junto com os dados do dono e da raça baseado no id
    private static final String SELECT_BASE =
        "SELECT a.*, c.nome AS nome_cliente, c.cpf AS cpf_cliente, c.telefone AS telefone_cliente, "
      + "r.nome_raca, r.tipo_animal "
      + "FROM animal a "
      + "JOIN cliente c ON c.id_cliente = a.id_cliente "
      + "JOIN raca r ON r.id_raca = a.id_raca ";

    // ===================== INSERIR =====================

    public void inserir(Animal a) {
        String sql = "INSERT INTO animal (nome, data_nascimento, sexo, cor, observacoes, "
                   + "id_cliente, id_raca, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preencherCampos(stmt, a);
            stmt.setBoolean(8, a.isStatus());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setIdAnimal(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir animal: " + e.getMessage(), e);
        }
    }

    // ===================== ALTERAR =====================

    /** Altera os dados do animal. O ID não é alterado: ele só é usado no WHERE. */
    public void alterar(Animal a) {
        String sql = "UPDATE animal SET nome = ?, data_nascimento = ?, sexo = ?, cor = ?, "
                   + "observacoes = ?, id_cliente = ?, id_raca = ? WHERE id_animal = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            preencherCampos(stmt, a);
            stmt.setInt(8, a.getIdAnimal());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar animal: " + e.getMessage(), e);
        }
    }

    // ===================== EXCLUSÃO LÓGICA =====================

    public void desabilitar(int idAnimal) {
        alterarStatus(idAnimal, false);
    }

    public void habilitar(int idAnimal) {
        alterarStatus(idAnimal, true);
    }

    private void alterarStatus(int idAnimal, boolean status) {
        String sql = "UPDATE animal SET status = ? WHERE id_animal = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, status);
            stmt.setInt(2, idAnimal);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar status do animal: " + e.getMessage(), e);
        }
    }

    // ===================== CONSULTAS =====================

    /**
     * Consulta de animais por cliente (item 4 do enunciado).
     * filtro: parte do nome do cliente OU CPF completo ("" = todos).
     * incluirInativos: false = só animais ativos de clientes ativos (consulta padrão).
     */
    public List<Animal> pesquisarPorCliente(String filtro, boolean incluirInativos) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();

        String texto = (filtro == null) ? "" : filtro.trim();
        String apenasNumeros = texto.replaceAll("\\D", "");

        if (apenasNumeros.length() == 11 && texto.matches("[\\d.\\- ]+")) {
            sql.append(" AND c.cpf = ?");          // digitou um CPF
            parametros.add(apenasNumeros);
        } else if (!texto.isEmpty()) {
            sql.append(" AND c.nome LIKE ?");      // digitou parte do nome
            parametros.add("%" + texto + "%");
        }

        if (!incluirInativos) {
            sql.append(" AND a.status = TRUE AND c.status = TRUE");
        }
        sql.append(" ORDER BY c.nome, a.nome");

        return listar(sql.toString(), parametros.toArray());
    }

    /** Busca pelo ID (ativo ou não). Retorna null se não achar. */
    public Animal buscarPorId(int idAnimal) {
        List<Animal> lista = listar(SELECT_BASE + "WHERE a.id_animal = ?", idAnimal);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Animais ativos de um cliente (usado no relatório 7.1). */
    public List<Animal> listarAtivosPorCliente(int idCliente) {
        return listar(SELECT_BASE + "WHERE a.status = TRUE AND a.id_cliente = ? ORDER BY a.nome", idCliente);
    }

    /** Relatório 7.2: animais ativos que fazem aniversário no mês informado (1 a 12). */
    public List<Animal> aniversariantesDoMes(int mes) {
        return listar(SELECT_BASE
            + "WHERE a.status = TRUE AND c.status = TRUE AND MONTH(a.data_nascimento) = ? "
            + "ORDER BY DAY(a.data_nascimento), a.nome", mes);
    }

    // ===================== MÉTODOS AUXILIARES =====================

    /** Preenche os parâmetros 1 a 7 (iguais no INSERT e no UPDATE). */
    private void preencherCampos(PreparedStatement stmt, Animal a) throws SQLException {
        stmt.setString(1, a.getNome());
        stmt.setDate(2, a.getDataNascimento() == null ? null : Date.valueOf(a.getDataNascimento()));
        stmt.setString(3, a.getSexo());
        stmt.setString(4, a.getCor());
        stmt.setString(5, a.getObservacoes());
        stmt.setInt(6, a.getIdCliente());
        stmt.setInt(7, a.getIdRaca());
    }

    private List<Animal> listar(String sql, Object... parametros) {
        List<Animal> animais = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                stmt.setObject(i + 1, parametros[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    animais.add(montarAnimal(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar animais: " + e.getMessage(), e);
        }
        return animais;
    }

    private Animal montarAnimal(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setIdAnimal(rs.getInt("id_animal"));
        a.setNome(rs.getString("nome"));

        Date data = rs.getDate("data_nascimento");
        a.setDataNascimento(data == null ? null : data.toLocalDate());

        a.setSexo(rs.getString("sexo"));
        a.setCor(rs.getString("cor"));
        a.setObservacoes(rs.getString("observacoes"));
        a.setIdCliente(rs.getInt("id_cliente"));
        a.setIdRaca(rs.getInt("id_raca"));
        a.setStatus(rs.getBoolean("status"));

        a.setNomeCliente(rs.getString("nome_cliente"));
        a.setCpfCliente(rs.getString("cpf_cliente"));
        a.setTelefoneCliente(rs.getString("telefone_cliente"));
        a.setNomeRaca(rs.getString("nome_raca"));
        a.setTipoAnimal(rs.getString("tipo_animal"));
        return a;
    }
}