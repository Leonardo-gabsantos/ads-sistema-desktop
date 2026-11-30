package gui;

import dao.ClienteDAO;
import modelo.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class TelaCliente extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String[] UFS = {
        "", "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
        "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
    };

    private final ClienteDAO dao = new ClienteDAO();

    // Cliente que está sendo editado (null = novo cadastro)
    private Cliente clienteAtual;

    // Lista exibida na tabela (mesma ordem das linhas)
    private List<Cliente> clientesNaTabela = new ArrayList<>();

    // ---------- Campos do formulário ----------
    private final JTextField txtId = new JTextField(6);
    private final JTextField txtNome = new JTextField(30);
    private final JFormattedTextField txtCpf = campoComMascara("###.###.###-##");
    private final JFormattedTextField txtDataNasc = campoComMascara("##/##/####");
    private final JTextField txtTelefone = new JTextField(15);
    private final JTextField txtEndereco = new JTextField(30);
    private final JTextField txtBairro = new JTextField(15);
    private final JTextField txtCidade = new JTextField(15);
    private final JComboBox<String> cbEstado = new JComboBox<>(UFS);
    private final JFormattedTextField txtCep = campoComMascara("#####-###");
    private final JLabel lblStatus = new JLabel("Novo cadastro");

    // ---------- Botões ----------
    private final JButton btnNovo = new JButton("Novo");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnStatus = new JButton("Desabilitar");

    // ---------- Pesquisa e tabela ----------
    private final JTextField txtPesquisa = new JTextField(20);
    private final JCheckBox chkInativos = new JCheckBox("Mostrar inativos");
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
        new String[]{"ID", "Nome", "CPF", "Nascimento", "Telefone", "Cidade", "UF", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false; // tabela só para visualização
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public TelaCliente() {
        super("Cadastro de Clientes");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(criarPainelFormulario(), BorderLayout.NORTH);
        conteudo.add(criarPainelTabela(), BorderLayout.CENTER);
        setContentPane(conteudo);

        configurarEventos();
        limparFormulario();
        carregarTabela();

        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    // Montagem da tela
    // =====================================================================

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados do cliente"));

        txtId.setEditable(false); // regra: não permitir alterar o ID
        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));

        // Linha 0
        adicionar(painel, "ID:", txtId, 0, 0, 1);
        adicionar(painel, "Status:", lblStatus, 2, 0, 1);
        // Linha 1
        adicionar(painel, "Nome*:", txtNome, 0, 1, 3);
        adicionar(painel, "CPF*:", txtCpf, 4, 1, 1);
        // Linha 2
        adicionar(painel, "Nascimento:", txtDataNasc, 0, 2, 1);
        adicionar(painel, "Telefone:", txtTelefone, 2, 2, 1);
        adicionar(painel, "CEP:", txtCep, 4, 2, 1);
        // Linha 3
        adicionar(painel, "Endereço:", txtEndereco, 0, 3, 3);
        adicionar(painel, "Bairro:", txtBairro, 4, 3, 1);
        // Linha 4
        adicionar(painel, "Cidade:", txtCidade, 0, 4, 3);
        adicionar(painel, "UF:", cbEstado, 4, 4, 1);

        // Botões
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnStatus);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 6;
        gbc.anchor = GridBagConstraints.EAST;
        painel.add(botoes, gbc);

        return painel;
    }

    /** Adiciona um rótulo e um campo lado a lado no GridBagLayout. */
    private void adicionar(JPanel painel, String rotulo, JComponent campo, int x, int y, int largura) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.gridy = y;

        gbc.gridx = x;
        gbc.anchor = GridBagConstraints.EAST;
        painel.add(new JLabel(rotulo), gbc);

        gbc.gridx = x + 1;
        gbc.gridwidth = largura;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        painel.add(campo, gbc);
    }

    private JPanel criarPainelTabela() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Clientes cadastrados"));

        JButton btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.addActionListener(e -> carregarTabela());
        txtPesquisa.addActionListener(e -> carregarTabela()); // Enter também pesquisa

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Nome ou CPF:"));
        barra.add(txtPesquisa);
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
        chkInativos.addActionListener(e -> carregarTabela());

        // Ao clicar numa linha, carrega o cliente no formulário
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                preencherFormulario(clientesNaTabela.get(tabela.getSelectedRow()));
            }
        });
    }

    // =====================================================================
    // Ações dos botões
    // =====================================================================

    private void salvar() {
        try {
            Cliente c = (clienteAtual == null) ? new Cliente() : clienteAtual;

            // Os setters do Cliente validam nome obrigatório e CPF válido
            c.setNome(txtNome.getText());
            c.setCpf(txtCpf.getText());
            c.setDataNascimento(lerData());
            c.setTelefone(textoOuNull(txtTelefone.getText()));
            c.setEndereco(textoOuNull(txtEndereco.getText()));
            c.setBairro(textoOuNull(txtBairro.getText()));
            c.setCidade(textoOuNull(txtCidade.getText()));
            c.setEstado(textoOuNull((String) cbEstado.getSelectedItem()));
            c.setCep(valorMascara(txtCep));

            if (clienteAtual == null) {
                dao.inserir(c);
                JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso!");
            } else {
                dao.alterar(c);
                JOptionPane.showMessageDialog(this, "Cliente alterado com sucesso!");
            }

            limparFormulario();
            carregarTabela();

        } catch (IllegalArgumentException ex) {
            // Erros de validação (nome vazio, CPF inválido/duplicado, data inválida)
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            // Se era uma alteração, recarrega o original para não deixar o objeto pela metade
            if (clienteAtual != null) {
                clienteAtual = dao.buscarPorId(clienteAtual.getIdCliente());
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void alternarStatus() {
        if (clienteAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela primeiro.");
            return;
        }

        boolean ativo = clienteAtual.isStatus();
        String acao = ativo ? "desabilitar" : "habilitar";
        int resposta = JOptionPane.showConfirmDialog(this,
            "Deseja " + acao + " o cliente " + clienteAtual.getNome() + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) return;

        try {
            if (ativo) {
                dao.desabilitar(clienteAtual.getIdCliente());
            } else {
                dao.habilitar(clienteAtual.getIdCliente());
            }
            limparFormulario();
            carregarTabela();
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    // =====================================================================
    // Tabela
    // =====================================================================

    private void carregarTabela() {
        try {
            String filtro = txtPesquisa.getText().trim();
            String apenasNumeros = filtro.replaceAll("\\D", "");

            List<Cliente> lista;
            if (filtro.isEmpty()) {
                lista = chkInativos.isSelected() ? dao.listarTodos() : dao.listarAtivos();
            } else if (apenasNumeros.length() == 11 && filtro.matches("[\\d.\\- ]+")) {
                // Digitou um CPF
                Cliente c = dao.buscarPorCpf(filtro);
                lista = new ArrayList<>();
                if (c != null) lista.add(c);
            } else {
                lista = dao.buscarPorNome(filtro);
            }

            clientesNaTabela = lista;
            modeloTabela.setRowCount(0);
            for (Cliente c : lista) {
                modeloTabela.addRow(new Object[]{
                    c.getIdCliente(),
                    c.getNome(),
                    c.getCpfFormatado(),
                    c.getDataNascimento() == null ? "" : c.getDataNascimento().format(FORMATO_DATA),
                    c.getTelefone(),
                    c.getCidade(),
                    c.getEstado(),
                    c.isStatus() ? "Ativo" : "Inativo"
                });
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    // =====================================================================
    // Formulário
    // =====================================================================

    private void preencherFormulario(Cliente c) {
        clienteAtual = c;
        txtId.setText(String.valueOf(c.getIdCliente()));
        txtNome.setText(c.getNome());
        txtCpf.setText(c.getCpfFormatado());
        txtDataNasc.setText(c.getDataNascimento() == null ? "" : c.getDataNascimento().format(FORMATO_DATA));
        txtTelefone.setText(c.getTelefone());
        txtEndereco.setText(c.getEndereco());
        txtBairro.setText(c.getBairro());
        txtCidade.setText(c.getCidade());
        cbEstado.setSelectedItem(c.getEstado() == null ? "" : c.getEstado());
        txtCep.setText(c.getCep());

        lblStatus.setText(c.isStatus() ? "Ativo" : "Inativo");
        lblStatus.setForeground(c.isStatus() ? new Color(0, 128, 0) : Color.RED);
        btnStatus.setText(c.isStatus() ? "Desabilitar" : "Habilitar");
        btnStatus.setEnabled(true);
    }

    private void limparFormulario() {
        clienteAtual = null;
        txtId.setText("");
        txtNome.setText("");
        txtCpf.setValue(null);
        txtDataNasc.setValue(null);
        txtTelefone.setText("");
        txtEndereco.setText("");
        txtBairro.setText("");
        txtCidade.setText("");
        cbEstado.setSelectedIndex(0);
        txtCep.setValue(null);

        lblStatus.setText("Novo cadastro");
        lblStatus.setForeground(Color.DARK_GRAY);
        btnStatus.setText("Desabilitar");
        btnStatus.setEnabled(false);
        tabela.clearSelection();
        txtNome.requestFocus();
    }

    // =====================================================================
    // Auxiliares
    // =====================================================================

    /** Cria um campo com máscara (ex.: ###.###.###-##). */
    private static JFormattedTextField campoComMascara(String mascara) {
        try {
            MaskFormatter formatter = new MaskFormatter(mascara);
            formatter.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(formatter);
            campo.setFocusLostBehavior(JFormattedTextField.PERSIST); // não apaga o que foi digitado
            campo.setColumns(mascara.length());
            return campo;
        } catch (ParseException e) {
            throw new IllegalStateException("Máscara inválida: " + mascara, e);
        }
    }

    /** Lê a data do campo. Vazio = null. Data inexistente (ex.: 31/02) gera erro. */
    private LocalDate lerData() {
        if (valorMascara(txtDataNasc) == null) return null;
        try {
            LocalDate data = LocalDate.parse(txtDataNasc.getText(), FORMATO_DATA);
            if (data.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("A data de nascimento não pode estar no futuro.");
            }
            return data;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data de nascimento inválida. Use dd/mm/aaaa.");
        }
    }

    /** Retorna o texto do campo com máscara, ou null se nada foi digitado. */
    private static String valorMascara(JFormattedTextField campo) {
        String digitos = campo.getText().replaceAll("\\D", "");
        return digitos.isEmpty() ? null : campo.getText();
    }

    private static String textoOuNull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }

    private void mostrarErro(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // Para testar a tela sozinha
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaCliente().setVisible(true));
    }
}