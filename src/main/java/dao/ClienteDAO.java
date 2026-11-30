package dao;

import factory.ConnectionFactory;
import modelo.Cliente;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    // ===================== INSERIR =====================

    public void inserir(Cliente c) {
        // Regra: CPF não pode ser duplicado
        if (existeCpf(c.getCpf(), 0)) {
            throw new IllegalArgumentException("Já existe um cliente com este CPF.");
        }

        String sql = "INSERT INTO cliente (nome, cpf, data_nascimento, telefone, endereco, "
                   + "bairro, cidade, estado, cep, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            preencherCampos(stmt, c);
            stmt.setBoolean(10, c.isStatus());
            stmt.executeUpdate();

            // Pega o ID gerado pelo auto incremento e guarda no objeto
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    c.setIdCliente(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir cliente: " + e.getMessage(), e);
        }
    }

    // ===================== ALTERAR =====================

    /** Altera os dados do cliente. O ID não é alterado: ele só é usado no WHERE. */
    public void alterar(Cliente c) {
        // Regra: ao alterar, o CPF não pode ser igual ao de OUTRO cliente
        if (existeCpf(c.getCpf(), c.getIdCliente())) {
            throw new IllegalArgumentException("Já existe outro cliente com este CPF.");
        }

        String sql = "UPDATE cliente SET nome = ?, cpf = ?, data_nascimento = ?, telefone = ?, "
                   + "endereco = ?, bairro = ?, cidade = ?, estado = ?, cep = ? "
                   + "WHERE id_cliente = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            preencherCampos(stmt, c);
            stmt.setInt(10, c.getIdCliente());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar cliente: " + e.getMessage(), e);
        }
    }

    // ===================== EXCLUSÃO LÓGICA =====================

    public void desabilitar(int idCliente) {
        alterarStatus(idCliente, false);
    }

    public void habilitar(int idCliente) {
        alterarStatus(idCliente, true);
    }

    private void alterarStatus(int idCliente, boolean status) {
        String sql = "UPDATE cliente SET status = ? WHERE id_cliente = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, status);
            stmt.setInt(2, idCliente);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alterar status do cliente: " + e.getMessage(), e);
        }
    }

    // ===================== CONSULTAS =====================

    /** Consulta padrão: só clientes ativos. */
    public List<Cliente> listarAtivos() {
        return listar("SELECT * FROM cliente WHERE status = TRUE ORDER BY nome");
    }

    /** Todos, inclusive inativos (útil numa tela para reabilitar clientes). */
    public List<Cliente> listarTodos() {
        return listar("SELECT * FROM cliente ORDER BY nome");
    }

    /** Busca por parte do nome, só entre os ativos. */
    public List<Cliente> buscarPorNome(String nome) {
        return listar("SELECT * FROM cliente WHERE status = TRUE AND nome LIKE ? ORDER BY nome",
                      "%" + nome.trim() + "%");
    }

    /** Busca pelo CPF (com ou sem máscara), só entre os ativos. Retorna null se não achar. */
    public Cliente buscarPorCpf(String cpf) {
        String numeros = cpf.replaceAll("\\D", "");
        List<Cliente> lista = listar("SELECT * FROM cliente WHERE status = TRUE AND cpf = ?", numeros);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Busca pelo ID (ativo ou não). Retorna null se não achar. */
    public Cliente buscarPorId(int idCliente) {
        List<Cliente> lista = listar("SELECT * FROM cliente WHERE id_cliente = ?", idCliente);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /** Relatório 7.3: clientes ativos que fazem aniversário no mês informado (1 a 12). */
    public List<Cliente> aniversariantesDoMes(int mes) {
        return listar("SELECT * FROM cliente WHERE status = TRUE AND MONTH(data_nascimento) = ? "
                    + "ORDER BY DAY(data_nascimento), nome", mes);
    }

    /**
     * Verifica se o CPF já está cadastrado (ativo ou inativo).
     * idIgnorar: ID do próprio cliente ao alterar (use 0 ao inserir).
     */
    public boolean existeCpf(String cpf, int idIgnorar) {
        String sql = "SELECT COUNT(*) FROM cliente WHERE cpf = ? AND id_cliente <> ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cpf.replaceAll("\\D", ""));
            stmt.setInt(2, idIgnorar);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar CPF: " + e.getMessage(), e);
        }
    }

    // ===================== MÉTODOS AUXILIARES =====================

    /** Preenche os parâmetros 1 a 9 (iguais no INSERT e no UPDATE). */
    private void preencherCampos(PreparedStatement stmt, Cliente c) throws SQLException {
        stmt.setString(1, c.getNome());
        stmt.setString(2, c.getCpf());
        stmt.setDate(3, c.getDataNascimento() == null ? null : Date.valueOf(c.getDataNascimento()));
        stmt.setString(4, c.getTelefone());
        stmt.setString(5, c.getEndereco());
        stmt.setString(6, c.getBairro());
        stmt.setString(7, c.getCidade());
        stmt.setString(8, c.getEstado());
        stmt.setString(9, c.getCep());
    }

    /** Executa um SELECT com parâmetros e transforma cada linha em um Cliente. */
    private List<Cliente> listar(String sql, Object... parametros) {
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parametros.length; i++) {
                stmt.setObject(i + 1, parametros[i]);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    clientes.add(montarCliente(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    /** Converte a linha atual do ResultSet em um objeto Cliente. */
    private Cliente montarCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNome(rs.getString("nome"));
        c.setCpf(rs.getString("cpf"));

        Date data = rs.getDate("data_nascimento");
        c.setDataNascimento(data == null ? null : data.toLocalDate());

        c.setTelefone(rs.getString("telefone"));
        c.setEndereco(rs.getString("endereco"));
        c.setBairro(rs.getString("bairro"));
        c.setCidade(rs.getString("cidade"));
        c.setEstado(rs.getString("estado"));
        c.setCep(rs.getString("cep"));
        c.setStatus(rs.getBoolean("status"));
        return c;
    }
}