package gui;

import dao.RelatorioDAO;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;

public class TelaRelatorios extends JFrame {

    private final RelatorioDAO dao = new RelatorioDAO();

    private final JComboBox<String> cbMes = new JComboBox<>(RelatorioDAO.MESES);
    private final JTextArea txtPrevia = new JTextArea();
    private final JLabel lblArquivo = new JLabel("Nenhum relatório gerado ainda.");
    private final JButton btnAbrir = new JButton("Abrir arquivo");

    private Path ultimoArquivo;

    public TelaRelatorios() {
        super("Relatórios");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(criarPainelOpcoes(), BorderLayout.NORTH);
        conteudo.add(criarPainelPrevia(), BorderLayout.CENTER);
        setContentPane(conteudo);

        cbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1); // mês atual
        btnAbrir.setEnabled(false);

        setSize(800, 600);
        setLocationRelativeTo(null);
    }

    private JPanel criarPainelOpcoes() {
        JPanel painel = new JPanel(new GridLayout(2, 1, 5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Gerar relatório (.txt)"));

        // Linha 1: relatório geral
        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnClientesAnimais = new JButton("Todos os clientes e seus animais");
        btnClientesAnimais.addActionListener(e ->
            gerar(dao.clientesEAnimais(), "clientes_e_animais.txt"));
        linha1.add(btnClientesAnimais);

        // Linha 2: aniversariantes do mês
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAnimais = new JButton("Animais aniversariantes");
        JButton btnClientes = new JButton("Clientes aniversariantes");
        btnAnimais.addActionListener(e -> {
            int mes = cbMes.getSelectedIndex() + 1;
            gerar(dao.animaisAniversariantes(mes), "animais_aniversariantes_" + nomeMes() + ".txt");
        });
        btnClientes.addActionListener(e -> {
            int mes = cbMes.getSelectedIndex() + 1;
            gerar(dao.clientesAniversariantes(mes), "clientes_aniversariantes_" + nomeMes() + ".txt");
        });
        linha2.add(new JLabel("Mês:"));
        linha2.add(cbMes);
        linha2.add(btnAnimais);
        linha2.add(btnClientes);

        painel.add(linha1);
        painel.add(linha2);
        return painel;
    }

    private JPanel criarPainelPrevia() {
        JPanel painel = new JPanel(new BorderLayout(5, 5));
        painel.setBorder(BorderFactory.createTitledBorder("Prévia do relatório"));

        txtPrevia.setEditable(false);
        txtPrevia.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); // colunas alinhadas

        btnAbrir.addActionListener(e -> abrirArquivo());

        JPanel rodape = new JPanel(new BorderLayout(5, 5));
        rodape.add(lblArquivo, BorderLayout.CENTER);
        rodape.add(btnAbrir, BorderLayout.EAST);

        painel.add(new JScrollPane(txtPrevia), BorderLayout.CENTER);
        painel.add(rodape, BorderLayout.SOUTH);
        return painel;
    }

    /** Mostra a prévia, salva o .txt e avisa onde ficou. */
    private void gerar(String conteudo, String nomeArquivo) {
        try {
            txtPrevia.setText(conteudo);
            txtPrevia.setCaretPosition(0);

            ultimoArquivo = dao.salvar(conteudo, nomeArquivo);
            lblArquivo.setText("Salvo em: " + ultimoArquivo);
            btnAbrir.setEnabled(true);

            JOptionPane.showMessageDialog(this, "Relatório gerado com sucesso!\n" + ultimoArquivo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirArquivo() {
        try {
            Desktop.getDesktop().open(ultimoArquivo.toFile()); // abre no Bloco de Notas
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Não foi possível abrir o arquivo: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Nome do mês sem acento, para usar no nome do arquivo (ex.: "marco"). */
    private String nomeMes() {
        return java.text.Normalizer.normalize((String) cbMes.getSelectedItem(), java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase();
    }

    // Para testar a tela sozinha
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaRelatorios().setVisible(true));
    }
}