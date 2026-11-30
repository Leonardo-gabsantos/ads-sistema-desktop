package gui;

import dao.AnimalDAO;
import dao.ClienteDAO;
import dao.RacaDAO;
import modelo.Animal;
import modelo.Cliente;
import modelo.Raca;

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

public class TelaAnimal extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String SEXO_NAO_INFORMADO = "Não informado";
    private static final String SEXO_MACHO = "M - Macho";
    private static final String SEXO_FEMEA = "F - Fêmea";

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final RacaDAO racaDAO = new RacaDAO();

    // Animal que está sendo editado (null = novo cadastro)
    private Animal animalAtual;

    // Lista exibida na tabela (mesma ordem das linhas)
    private List<Animal> animaisNaTabela = new ArrayList<>();

    // ---------- Campos do formulário ----------
    private final JTextField txtId = new JTextField(6);
    private final JTextField txtNome = new JTextField(20);
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{Raca.CACHORRO, Raca.GATO});
    private final JComboBox<Raca> cbRaca = new JComboBox<>();
    private final JFormattedTextField txtDataNasc = campoComMascara("##/##/####");
    private final JComboBox<String> cbSexo =
        new JComboBox<>(new String[]{SEXO_NAO_INFORMADO, SEXO_MACHO, SEXO_FEMEA});
    private final JTextField txtCor = new JTextField(15);
    private final JTextField txtObservacoes = new JTextField(30);
    private final JLabel lblStatus = new JLabel("Novo cadastro");

    // ---------- Botões ----------
    private final JButton btnNovo = new JButton("Novo");
    private final JButton btnSalvar = new JButton("Salvar");
    private final JButton btnStatus = new JButton("Desabilitar");

    // ---------- Pesquisa e tabela ----------
    private final JTextField txtPesquisa = new JTextField(20);
    private final JCheckBox chkInativos = new JCheckBox("Mostrar inativos");
    private final DefaultTableModel modeloTabela = new DefaultTableModel(
        new String[]{"ID", "Animal", "Raça", "Idade", "Sexo", "Cliente", "CPF do cliente", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);

    public TelaAnimal() {
        super("Cadastro de Animais");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(criarPainelFormulario(), BorderLayout.NORTH);
        conteudo.add(criarPainelTabela(), BorderLayout.CENTER);
        setContentPane(conteudo);

        carregarClientes();
        carregarRacas();
        configurarEventos();
        limparFormulario();
        carregarTabela();

        setSize(950, 620);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    // Montagem da tela
    // =====================================================================

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados do animal"));

        txtId.setEditable(false); // regra: não permitir alterar o ID
        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));

        adicionar(painel, "ID:", txtId, 0, 0, 1);
        adicionar(painel, "Status:", lblStatus, 2, 0, 1);
        adicionar(painel, "Cliente*:", cbCliente, 0, 1, 3);
        adicionar(painel, "Nome*:", txtNome, 0, 2, 1);
        adicionar(painel, "Nascimento:", txtDataNasc, 2, 2, 1);
        adicionar(painel, "Tipo*:", cbTipo, 0, 3, 1);
        adicionar(painel, "Raça*:", cbRaca, 2, 3, 1);
        adicionar(painel, "Sexo:", cbSexo, 0, 4, 1);
        adicionar(painel, "Cor:", txtCor, 2, 4, 1);
        adicionar(painel, "Observações:", txtObservacoes, 0, 5, 3);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnStatus);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.EAST;
        painel.add(botoes, gbc);

        return painel;
    }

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
        painel.setBorder(BorderFactory.createTitledBorder("Consultar animais por cliente"));

        JButton btnPesquisar = new JButton("Pesquisar");
        btnPesquisar.addActionListener(e -> carregarTabela());
        txtPesquisa.addActionListener(e -> carregarTabela()); // Enter também pesquisa

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Nome ou CPF do cliente:"));
        barra.add(txtPesquisa);
        barra.add(btnPesquisar);
        barra.add(chkInativos);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);

        painel.add(barra, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        return painel;
    }

    private void configurarEventos() {
        btnNovo.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvar());
        btnStatus.addActionListener(e -> alternarStatus());
        chkInativos.addActionListener(e -> carregarTabela());
        cbTipo.addActionListener(e -> carregarRacas()); // muda o tipo -> mostra só as raças dele

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                preencherFormulario(animaisNaTabela.get(tabela.getSelectedRow()));
            }
        });
    }

    // =====================================================================
    // Listas de cliente e raça
    // =====================================================================

    private void carregarClientes() {
        try {
            cbCliente.removeAllItems();
            for (Cliente c : clienteDAO.listarAtivos()) {
                cbCliente.addItem(c);
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    /** Carrega no combo só as raças ativas do tipo escolhido (Cachorro ou Gato). */
    private void carregarRacas() {
        try {
            cbRaca.removeAllItems();
            for (Raca r : racaDAO.listarAtivosPorTipo((String) cbTipo.getSelectedItem())) {
                cbRaca.addItem(r);
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    // =====================================================================
    // Ações dos botões
    // =====================================================================

    private void salvar() {
        try {
            Animal a = new Animal();
            if (animalAtual != null) {
                a.setIdAnimal(animalAtual.getIdAnimal());
            }

            Cliente cliente = (Cliente) cbCliente.getSelectedItem();
            Raca raca = (Raca) cbRaca.getSelectedItem();

            // Os setters do Animal validam nome, cliente e raça obrigatórios
            a.setNome(txtNome.getText());
            a.setIdCliente(cliente == null ? 0 : cliente.getIdCliente());
            a.setIdRaca(raca == null ? 0 : raca.getIdRaca());
            a.setDataNascimento(lerData());
            a.setSexo(lerSexo());
            a.setCor(textoOuNull(txtCor.getText()));
            a.setObservacoes(textoOuNull(txtObservacoes.getText()));

            if (animalAtual == null) {
                animalDAO.inserir(a);
                JOptionPane.showMessageDialog(this, "Animal cadastrado com sucesso!");
            } else {
                animalDAO.alterar(a);
                JOptionPane.showMessageDialog(this, "Animal alterado com sucesso!");
            }

            limparFormulario();
            txtPesquisa.setText(""); // limpa a pesquisa para o animal aparecer na lista
            carregarTabela();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void alternarStatus() {
        if (animalAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione um animal na tabela primeiro.");
            return;
        }

        boolean ativo = animalAtual.isStatus();
        String acao = ativo ? "desabilitar" : "habilitar";
        int resposta = JOptionPane.showConfirmDialog(this,
            "Deseja " + acao + " o animal " + animalAtual.getNome() + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);

        if (resposta != JOptionPane.YES_OPTION) return;

        try {
            if (ativo) {
                animalDAO.desabilitar(animalAtual.getIdAnimal());
            } else {
                animalDAO.habilitar(animalAtual.getIdAnimal());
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
            animaisNaTabela = animalDAO.pesquisarPorCliente(txtPesquisa.getText(), chkInativos.isSelected());

            modeloTabela.setRowCount(0);
            for (Animal a : animaisNaTabela) {
                modeloTabela.addRow(new Object[]{
                    a.getIdAnimal(),
                    a.getNome(),
                    a.getNomeRaca() + " (" + a.getTipoAnimal() + ")",
                    a.getIdade(),
                    a.getSexoDescricao(),
                    a.getNomeCliente(),
                    formatarCpf(a.getCpfCliente()),
                    a.isStatus() ? "Ativo" : "Inativo"
                });
            }
        } catch (Exception ex) {
            mostrarErro(ex);
        }
    }

    private void preencherFormulario(Animal a) {
        animalAtual = a;
        txtId.setText(String.valueOf(a.getIdAnimal()));
        txtNome.setText(a.getNome());
        txtDataNasc.setText(a.getDataNascimento() == null ? "" : a.getDataNascimento().format(FORMATO_DATA));
        txtCor.setText(a.getCor());
        txtObservacoes.setText(a.getObservacoes());

        if ("M".equals(a.getSexo())) cbSexo.setSelectedItem(SEXO_MACHO);
        else if ("F".equals(a.getSexo())) cbSexo.setSelectedItem(SEXO_FEMEA);
        else cbSexo.setSelectedItem(SEXO_NAO_INFORMADO);

        selecionarCliente(a);
        cbTipo.setSelectedItem(a.getTipoAnimal()); // recarrega as raças desse tipo
        selecionarRaca(a);

        lblStatus.setText(a.isStatus() ? "Ativo" : "Inativo");
        lblStatus.setForeground(a.isStatus() ? new Color(0, 128, 0) : Color.RED);
        btnStatus.setText(a.isStatus() ? "Desabilitar" : "Habilitar");
        btnStatus.setEnabled(true);
    }

    /** Seleciona o dono no combo. Se ele estiver inativo (fora da lista), adiciona temporariamente. */
    private void selecionarCliente(Animal a) {
        for (int i = 0; i < cbCliente.getItemCount(); i++) {
            if (cbCliente.getItemAt(i).getIdCliente() == a.getIdCliente()) {
                cbCliente.setSelectedIndex(i);
                return;
            }
        }
        Cliente inativo = clienteDAO.buscarPorId(a.getIdCliente());
        if (inativo != null) {
            cbCliente.addItem(inativo);
            cbCliente.setSelectedItem(inativo);
        }
    }

    /** Seleciona a raça no combo. Se ela estiver inativa (fora da lista), adiciona temporariamente. */
    private void selecionarRaca(Animal a) {
        for (int i = 0; i < cbRaca.getItemCount(); i++) {
            if (cbRaca.getItemAt(i).getIdRaca() == a.getIdRaca()) {
                cbRaca.setSelectedIndex(i);
                return;
            }
        }
        Raca inativa = racaDAO.buscarPorId(a.getIdRaca());
        if (inativa != null) {
            cbRaca.addItem(inativa);
            cbRaca.setSelectedItem(inativa);
        }
    }

    private void limparFormulario() {
        animalAtual = null;
        carregarClientes(); // atualiza caso tenham cadastrado clientes/raças em outra tela
        cbTipo.setSelectedIndex(0);
        carregarRacas();

        txtId.setText("");
        txtNome.setText("");
        txtDataNasc.setValue(null);
        cbSexo.setSelectedIndex(0);
        txtCor.setText("");
        txtObservacoes.setText("");
        cbCliente.setSelectedIndex(cbCliente.getItemCount() > 0 ? 0 : -1);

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

    private static JFormattedTextField campoComMascara(String mascara) {
        try {
            MaskFormatter formatter = new MaskFormatter(mascara);
            formatter.setPlaceholderCharacter('_');
            JFormattedTextField campo = new JFormattedTextField(formatter);
            campo.setFocusLostBehavior(JFormattedTextField.PERSIST);
            campo.setColumns(mascara.length());
            return campo;
        } catch (ParseException e) {
            throw new IllegalStateException("Máscara inválida: " + mascara, e);
        }
    }

    private LocalDate lerData() {
        if (txtDataNasc.getText().replaceAll("\\D", "").isEmpty()) return null;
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

    private String lerSexo() {
        Object item = cbSexo.getSelectedItem();
        if (SEXO_MACHO.equals(item)) return "M";
        if (SEXO_FEMEA.equals(item)) return "F";
        return null;
    }

    private static String formatarCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) return cpf;
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    private static String textoOuNull(String texto) {
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }

    private void mostrarErro(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // Para testar a tela sozinha
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaAnimal().setVisible(true));
    }
}