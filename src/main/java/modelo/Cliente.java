package modelo;

import java.time.LocalDate;

public class Cliente {

    private int idCliente;
    private String nome;
    private String cpf;
    private LocalDate dataNascimento;
    private String telefone;
    private String endereco;
    private String bairro;
    private String cidade;
    private String estado; 
    private String cep;
    private boolean status = true; 

    
    public Cliente() {
    }

    // Construtor para novos cadastros (sem ID, pois é auto incremento)
    public Cliente(String nome, String cpf, LocalDate dataNascimento, String telefone,
                   String endereco, String bairro, String cidade, String estado, String cep) {
        setNome(nome);
        setCpf(cpf);
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
        this.endereco = endereco;
        this.bairro = bairro;
        this.cidade = cidade;
        setEstado(estado);
        this.cep = cep;
        this.status = true;
    }

    // ===================== Regras de negócio =====================

    /** Valida um CPF pelos dígitos verificadores. Aceita com ou sem máscara. */
    public static boolean validarCpf(String cpf) {
        if (cpf == null) return false;
        String numeros = cpf.replaceAll("\\D", "");

        if (numeros.length() != 11) return false;
        // CPFs com todos os dígitos iguais (111.111.111-11 etc.) são inválidos
        if (numeros.matches("(\\d)\\1{10}")) return false;

        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += (numeros.charAt(i) - '0') * (10 - i);
        }
        int digito1 = 11 - (soma % 11);
        if (digito1 >= 10) digito1 = 0;

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += (numeros.charAt(i) - '0') * (11 - i);
        }
        int digito2 = 11 - (soma % 11);
        if (digito2 >= 10) digito2 = 0;

        return digito1 == (numeros.charAt(9) - '0')
            && digito2 == (numeros.charAt(10) - '0');
    }

    /* Retorna o CPF formatado */
    public String getCpfFormatado() {
        if (cpf == null || cpf.length() != 11) return cpf;
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "."
             + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    // ===================== Getters e Setters =====================

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    /** Guarda apenas os números do CPF, após validar. */
    public void setCpf(String cpf) {
        if (!validarCpf(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        this.cpf = cpf.replaceAll("\\D", "");
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = (estado == null) ? null : estado.trim().toUpperCase();
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    // Útil para exibir o cliente em JComboBox / JList
    @Override
    public String toString() {
        return nome + " - " + getCpfFormatado();
    }
}