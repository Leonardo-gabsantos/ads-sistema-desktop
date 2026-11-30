package modelo;

import java.time.LocalDate;
import java.time.Period;

public class Animal {

    private int idAnimal;
    private String nome;
    private LocalDate dataNascimento;
    private String sexo;          
    private String cor;
    private String observacoes;
    private int idCliente;        // FK
    private int idRaca;           // FK
    private boolean status = true; // padrão = ativo

    // Dados vindos do JOIN com cliente e raça (só para exibição)
    private String nomeCliente;
    private String cpfCliente;
    private String telefoneCliente;
    private String nomeRaca;
    private String tipoAnimal;

    public Animal() {
    }

    // ===================== Regras de negócio =====================

    /** Idade calculada a partir da data de nascimento (ex.: "3 anos", "5 meses"). */
    public String getIdade() {
        if (dataNascimento == null) return "";
        Period p = Period.between(dataNascimento, LocalDate.now());

        if (p.getYears() > 0) {
            return p.getYears() + (p.getYears() == 1 ? " ano" : " anos");
        }
        if (p.getMonths() > 0) {
            return p.getMonths() + (p.getMonths() == 1 ? " mês" : " meses");
        }
        return "menos de 1 mês";
    }

    /** Sexo por extenso para exibir na tela. */
    public String getSexoDescricao() {
        if ("M".equals(sexo)) return "Macho";
        if ("F".equals(sexo)) return "Fêmea";
        return "";
    }

    // ===================== Getters e Setters =====================

    public int getIdAnimal() {
        return idAnimal;
    }

    public void setIdAnimal(int idAnimal) {
        this.idAnimal = idAnimal;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do animal é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getSexo() {
        return sexo;
    }

    /** Aceita "M", "F" ou null (não informado). */
    public void setSexo(String sexo) {
        if (sexo != null && !sexo.equals("M") && !sexo.equals("F")) {
            throw new IllegalArgumentException("Sexo deve ser M ou F.");
        }
        this.sexo = sexo;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public int getIdCliente() {
        return idCliente;
    }

    /** Regra: o animal deve estar vinculado a um cliente. */
    public void setIdCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Selecione o cliente (dono) do animal.");
        }
        this.idCliente = idCliente;
    }

    public int getIdRaca() {
        return idRaca;
    }

    /** Regra: o animal deve possuir uma raça cadastrada. */
    public void setIdRaca(int idRaca) {
        if (idRaca <= 0) {
            throw new IllegalArgumentException("Selecione a raça do animal.");
        }
        this.idRaca = idRaca;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getNomeCliente() {
        return nomeCliente;
    }

    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }

    public String getCpfCliente() {
        return cpfCliente;
    }

    public void setCpfCliente(String cpfCliente) {
        this.cpfCliente = cpfCliente;
    }

    public String getTelefoneCliente() {
        return telefoneCliente;
    }

    public void setTelefoneCliente(String telefoneCliente) {
        this.telefoneCliente = telefoneCliente;
    }

    public String getNomeRaca() {
        return nomeRaca;
    }

    public void setNomeRaca(String nomeRaca) {
        this.nomeRaca = nomeRaca;
    }

    public String getTipoAnimal() {
        return tipoAnimal;
    }

    public void setTipoAnimal(String tipoAnimal) {
        this.tipoAnimal = tipoAnimal;
    }

    @Override
    public String toString() {
        return nome;
    }
}