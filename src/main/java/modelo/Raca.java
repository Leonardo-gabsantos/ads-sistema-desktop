package modelo;

public class Raca {

    public static final String CACHORRO = "Cachorro";
    public static final String GATO = "Gato";

    private int idRaca;
    private String nomeRaca;
    private String tipoAnimal; // "Cachorro" ou "Gato"
    private boolean status = true; // padrão = ativo

    // Construtor vazio (usado pelo DAO)
    public Raca() {
    }

    // Construtor para novos cadastros (sem ID, pois é auto incremento)
    public Raca(String nomeRaca, String tipoAnimal) {
        setNomeRaca(nomeRaca);
        setTipoAnimal(tipoAnimal);
        this.status = true;
    }

    // ===================== Getters e Setters =====================

    public int getIdRaca() {
        return idRaca;
    }

    public void setIdRaca(int idRaca) {
        this.idRaca = idRaca;
    }

    public String getNomeRaca() {
        return nomeRaca;
    }

    public void setNomeRaca(String nomeRaca) {
        if (nomeRaca == null || nomeRaca.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da raça é obrigatório.");
        }
        this.nomeRaca = nomeRaca.trim();
    }

    public String getTipoAnimal() {
        return tipoAnimal;
    }

    /** Aceita apenas "Cachorro" ou "Gato". */
    public void setTipoAnimal(String tipoAnimal) {
        if (!CACHORRO.equals(tipoAnimal) && !GATO.equals(tipoAnimal)) {
            throw new IllegalArgumentException("Selecione o tipo de animal: Cachorro ou Gato.");
        }
        this.tipoAnimal = tipoAnimal;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    // Útil para exibir a raça em JComboBox (tela de animal)
    @Override
    public String toString() {
        return nomeRaca + " (" + tipoAnimal + ")";
    }
}