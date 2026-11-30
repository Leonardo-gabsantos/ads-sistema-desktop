package gui;

import javax.swing.*;
import java.awt.*;
import java.util.function.Supplier;

/** Tela inicial do sistema: abre as outras telas pelo menu ou pelos botões. */
public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        super("Sistema Pet - Menu Principal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setJMenuBar(criarMenu());
        setContentPane(criarPainelCentral());

        setSize(560, 420);
        setLocationRelativeTo(null);
    }

    private JMenuBar criarMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu cadastros = new JMenu("Cadastros");
        cadastros.add(itemMenu("Clientes", TelaCliente::new));
        cadastros.add(itemMenu("Raças", TelaRaca::new));
        cadastros.add(itemMenu("Animais", TelaAnimal::new));
        cadastros.addSeparator();
        JMenuItem sair = new JMenuItem("Sair");
        sair.addActionListener(e -> sair());
        cadastros.add(sair);

        JMenu relatorios = new JMenu("Relatórios");
        relatorios.add(itemMenu("Gerar relatórios", TelaRelatorios::new));

        barra.add(cadastros);
        barra.add(relatorios);
        return barra;
    }

    private JPanel criarPainelCentral() {
        JPanel painel = new JPanel(new BorderLayout(10, 20));
        painel.setBorder(BorderFactory.createEmptyBorder(25, 40, 30, 40));

        JLabel titulo = new JLabel("Sistema Pet", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));
        JLabel subtitulo = new JLabel("Cadastro de clientes, raças e animais", SwingConstants.CENTER);

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(titulo);
        topo.add(subtitulo);

        JPanel botoes = new JPanel(new GridLayout(2, 2, 15, 15));
        botoes.add(botao("Clientes", TelaCliente::new));
        botoes.add(botao("Raças", TelaRaca::new));
        botoes.add(botao("Animais", TelaAnimal::new));
        botoes.add(botao("Relatórios", TelaRelatorios::new));

        painel.add(topo, BorderLayout.NORTH);
        painel.add(botoes, BorderLayout.CENTER);
        return painel;
    }

    private JMenuItem itemMenu(String texto, Supplier<JFrame> tela) {
        JMenuItem item = new JMenuItem(texto);
        item.addActionListener(e -> abrir(tela));
        return item;
    }

    private JButton botao(String texto, Supplier<JFrame> tela) {
        JButton botao = new JButton(texto);
        botao.setFont(botao.getFont().deriveFont(Font.BOLD, 16f));
        botao.addActionListener(e -> abrir(tela));
        return botao;
    }

    /** Abre uma tela. Se o banco estiver fora do ar, mostra o erro em vez de travar. */
    private void abrir(Supplier<JFrame> tela) {
        try {
            tela.get().setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sair() {
        int resposta = JOptionPane.showConfirmDialog(this, "Deseja sair do sistema?",
            "Sair", JOptionPane.YES_NO_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // Ponto de entrada do sistema
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}