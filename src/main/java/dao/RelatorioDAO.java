package dao;

import modelo.Animal;
import modelo.Cliente;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Monta os relatórios do item 7 (a partir dos dados do banco)
 * e salva em arquivos .txt na pasta "relatorios" do projeto.
 */
public class RelatorioDAO {

    public static final String[] MESES = {
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String NL = System.lineSeparator();
    private static final String LINHA_DUPLA = "=".repeat(80);
    private static final String LINHA_SIMPLES = "-".repeat(80);

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();

    // ===================== 7.1 Todos os clientes e seus animais =====================

    public String clientesEAnimais() {
        StringBuilder sb = new StringBuilder();
        cabecalho(sb, "TODOS OS CLIENTES E SEUS ANIMAIS");

        List<Cliente> clientes = clienteDAO.listarAtivos();
        int totalAnimais = 0;

        for (Cliente c : clientes) {
            sb.append("Cliente: ").append(c.getNome())
              .append("   |   CPF: ").append(c.getCpfFormatado()).append(NL);

            List<Animal> animais = animalDAO.listarAtivosPorCliente(c.getIdCliente());
            if (animais.isEmpty()) {
                sb.append("    (nenhum animal cadastrado)").append(NL);
            } else {
                sb.append("    ").append(col("Animal", 20)).append(col("Raça", 28))
                  .append("Nascimento").append(NL);
                for (Animal a : animais) {
                    sb.append("    ").append(col(a.getNome(), 20))
                      .append(col(a.getNomeRaca() + " (" + a.getTipoAnimal() + ")", 28))
                      .append(data(a.getDataNascimento())).append(NL);
                }
                totalAnimais += animais.size();
            }
            sb.append(LINHA_SIMPLES).append(NL);
        }

        sb.append("Total de clientes: ").append(clientes.size())
          .append("   |   Total de animais: ").append(totalAnimais).append(NL);
        return sb.toString();
    }

    // ===================== 7.2 Animais aniversariantes do mês =====================

    public String animaisAniversariantes(int mes) {
        StringBuilder sb = new StringBuilder();
        cabecalho(sb, "ANIMAIS ANIVERSARIANTES DE " + MESES[mes - 1].toUpperCase());

        List<Animal> animais = animalDAO.aniversariantesDoMes(mes);
        if (animais.isEmpty()) {
            sb.append("Nenhum animal faz aniversário neste mês.").append(NL);
            return sb.toString();
        }

        sb.append(col("Animal", 18)).append(col("Cliente", 26))
          .append(col("Telefone", 20)).append("Nascimento").append(NL);
        sb.append(LINHA_SIMPLES).append(NL);
        for (Animal a : animais) {
            sb.append(col(a.getNome(), 18))
              .append(col(a.getNomeCliente(), 26))
              .append(col(a.getTelefoneCliente(), 20))
              .append(data(a.getDataNascimento())).append(NL);
        }
        sb.append(LINHA_SIMPLES).append(NL);
        sb.append("Total: ").append(animais.size()).append(" animal(is)").append(NL);
        return sb.toString();
    }

    // ===================== 7.3 Clientes aniversariantes do mês =====================

    public String clientesAniversariantes(int mes) {
        StringBuilder sb = new StringBuilder();
        cabecalho(sb, "CLIENTES ANIVERSARIANTES DE " + MESES[mes - 1].toUpperCase());

        List<Cliente> clientes = clienteDAO.aniversariantesDoMes(mes);
        if (clientes.isEmpty()) {
            sb.append("Nenhum cliente faz aniversário neste mês.").append(NL);
            return sb.toString();
        }

        sb.append(col("Nome", 28)).append(col("CPF", 18))
          .append(col("Nascimento", 14)).append("Telefone").append(NL);
        sb.append(LINHA_SIMPLES).append(NL);
        for (Cliente c : clientes) {
            sb.append(col(c.getNome(), 28))
              .append(col(c.getCpfFormatado(), 18))
              .append(col(data(c.getDataNascimento()), 14))
              .append(c.getTelefone() == null ? "" : c.getTelefone()).append(NL);
        }
        sb.append(LINHA_SIMPLES).append(NL);
        sb.append("Total: ").append(clientes.size()).append(" cliente(s)").append(NL);
        return sb.toString();
    }

    // ===================== Salvar em .txt =====================

    /** Salva o texto em relatorios/nomeArquivo e devolve o caminho completo do arquivo. */
    public Path salvar(String conteudo, String nomeArquivo) {
        try {
            Path pasta = Paths.get("relatorios");
            Files.createDirectories(pasta);
            Path arquivo = pasta.resolve(nomeArquivo);
            Files.writeString(arquivo, conteudo, StandardCharsets.UTF_8);
            return arquivo.toAbsolutePath();
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar o relatório: " + e.getMessage(), e);
        }
    }

    // ===================== Auxiliares =====================

    private void cabecalho(StringBuilder sb, String titulo) {
        sb.append(LINHA_DUPLA).append(NL);
        sb.append("SISTEMA PET - RELATÓRIO: ").append(titulo).append(NL);
        sb.append("Gerado em: ").append(LocalDateTime.now().format(DATA_HORA)).append(NL);
        sb.append(LINHA_DUPLA).append(NL).append(NL);
    }

    /** Ajusta o texto para uma coluna de largura fixa (corta se for maior). */
    private static String col(String texto, int largura) {
        String t = (texto == null) ? "" : texto;
        if (t.length() >= largura) {
            t = t.substring(0, largura - 2) + "…";
        }
        return String.format("%-" + largura + "s", t);
    }

    private static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }
}