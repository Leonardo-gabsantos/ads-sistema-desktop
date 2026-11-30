package gui;

import dao.RacaDAO;
import modelo.Raca;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TelaRaca extends JFrame {

    private static final String SELECIONE = "Selecione...";
    private static final String TODOS = "Todos";

    private final RacaDAO dao = new RacaDAO();

    // Raça que está sendo editada (null = novo cadastro)
    private Raca racaAtual;

    // Lista exibida na tabela (mesma ordem das linhas)
    private List<Raca> racasNaTabela = new ArrayList<>();

    // ---------- Campos do formulário ----------
    private final JTextField txtId = new JTextField(6);
    private final JTextField txtNome = new JTextField(25);
    private final JComboBox<String> cbTipo =
        new JComboBox<>(new String[]{SELECIONE, Raca.CACHORRO, Raca.GATO});
    private final JLabel lblStatus = new JLabel("Novo cadastro");

    // ---------- Botões ----------
    private final JButton btnNovo = new JButton("Novo");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnStatus = new JButton("Desabilitar");

    // ---------- Pesquisa e tabela ----------
    private final JTextField txtPesquisa = new JTextField(15);
    private final JComboBox<String> cbFiltroTipo =
        new JComboBox<>(new String[]{TODOS, Raca.CACHORRO, Raca.GATO});
    private final JCheckBox chkInativos = new JCheckBox("Mostrar inativos");
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
        new String[]{"ID", "Raça", "Tipo de animal", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public TelaRaca() {
        super("Cadastro de Raças");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(criarPainelFormulario(), BorderLayout.NORTH);
        conteudo.add(criarPainelTabela(), BorderLayout.CENTER);
        setContentPane(conteudo);

        configurarEventos();
        limparFormulario();
        carregarTabela();

        setSize(650, 520);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    // Montagem da tela
    // =====================================================================

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados da raça"));

        txtId.setEditable(false); // regra: não permitir alterar o ID
        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));

        adicionar(painel, "ID:", txtId, 0, 0);
        adicionar(painel, "Status:", lblStatus, 2, 0);
        adicionar(painel, "Raça*:", txtNome, 0, 1);
        adicionar(painel, "Tipo*:", cbTipo, 2, 1);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnStatus);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.EAST;
        painel.add(botoes, gbc);

        return painel;
    }

    private void adicionar(JPanel painel, String rotulo, JComponent campo, int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.gridy = y;

        gbc.gridx = x;
        gbc.anchor = GridBagConstraints.EAST;
        painel.add(new JLabel(rotulo), gbc);

        gbc.gridx = x + 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        painel.add(campo, gbc);
    }

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Raças cadastradas"));

        JButton btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.addActionListener(e -> carregarTabela());
        txtPesquisa.addActionListener(e -> carregarTabela()); // Enter também pesquisa

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Raça:"));
        barra.add(txtPesquisa);
        barra.add(new JLabel("Tipo:"));
        barra.add(cbFiltroTipo);
        barra.add(btnPesquisar);
        barra.add(chkInativos);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);

        painel.add(barra, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private void configurarEventos() {
        btnNovo.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvar());
        btnStatus.addActionListener(e -> alternarStatus());
        cbFiltroTipo.addActionListener(e -> carregarTabela());
        chkInativos.addActionListener(e -> carregarTabela());

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                preencherFormulario(racasNaTabela.get(tabela.getSelectedRow()));
            }
        });
    }

    // =====================================================================
    // Ações dos botões
    // =====================================================================

    private void salvar() {
        try {
            Raca r = (racaAtual == null) ? new Raca() : racaAtual;

            // Os setters da Raca validam nome obrigatório e tipo válido
            r.setNomeRaca(txtNome.getText());
            r.setTipoAnimal((String) cbTipo.getSelectedItem());

            if (racaAtual == null) {
                dao.inserir(r);
                JOptionPane.showMessageDialog(this, "Raça cadastrada com sucesso!");
            } else {
                dao.alterar(r);
                JOptionPane.showMessageDialog(this, "Raça alterada com sucesso!");
            }

            limparFormulario();
            txtPesquisa.setText(""); // limpa a pesquisa para a raça nova aparecer na lista
            carregarTabela();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            if (racaAtual != null) {
                racaAtual = dao.buscarPorId(racaAtual.getIdRaca());
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void alternarStatus() {
        if (racaAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma raça na tabela primeiro.");
            return;
        }

        boolean ativa = racaAtual.isStatus();
        String acao = ativa ? "desabilitar" : "habilitar";
        int resposta = JOptionPane.showConfirmDialog(this,
            "Deseja " + acao + " a raça " + racaAtual + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) return;

        try {
            if (ativa) {
                dao.desabilitar(racaAtual.getIdRaca());
            } else {
                dao.habilitar(racaAtual.getIdRaca());
            }
            limparFormulario();
            carregarTabela();
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    // =====================================================================
    // Tabela e formulário
    // =====================================================================

    private void carregarTabela() {
        try {
            String filtroTipo = (String) cbFiltroTipo.getSelectedItem();
            String tipo = TODOS.equals(filtroTipo) ? null : filtroTipo;

            racasNaTabela = dao.pesquisar(txtPesquisa.getText(), tipo, chkInativos.isSelected());

            modeloTabela.setRowCount(0);
            for (Raca r : racasNaTabela) {
                modeloTabela.addRow(new Object[]{
                    r.getIdRaca(),
                    r.getNomeRaca(),
                    r.getTipoAnimal(),
                    r.isStatus() ? "Ativo" : "Inativo"
                });
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void preencherFormulario(Raca r) {
        racaAtual = r;
        txtId.setText(String.valueOf(r.getIdRaca()));
        txtNome.setText(r.getNomeRaca());
        cbTipo.setSelectedItem(r.getTipoAnimal());

        lblStatus.setText(r.isStatus() ? "Ativo" : "Inativo");
        lblStatus.setForeground(r.isStatus() ? new Color(0, 128, 0) : Color.RED);
        btnStatus.setText(r.isStatus() ? "Desabilitar" : "Habilitar");
        btnStatus.setEnabled(true);
    }

    private void limparFormulario() {
        racaAtual = null;
        txtId.setText("");
        txtNome.setText("");
        cbTipo.setSelectedIndex(0);

        lblStatus.setText("Novo cadastro");
        lblStatus.setForeground(Color.DARK_GRAY);
        btnStatus.setText("Desabilitar");
        btnStatus.setEnabled(false);
        tabela.clearSelection();
        txtNome.requestFocus();
    }

    private void mostrarErro(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // Para testar a tela sozinha
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaRaca().setVisible(true));
    }
}