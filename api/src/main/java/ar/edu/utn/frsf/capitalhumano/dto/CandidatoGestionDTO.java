package ar.edu.utn.frsf.capitalhumano.dto;

/**
 * Objeto de transferencia de datos utilizado en la gestion y seleccion de candidatos
 * a evaluar durante el caso de uso CU025.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 */
public class CandidatoGestionDTO {

    private int nroCandidato;
    private String apellido;
    private String nombre;
    private String tipoDocumento;
    private String nroDocumento;
    private String email;
    private String estadoCuestionario;
    private String claveIngreso;

    /**
     * Constructor por defecto de CandidatoGestionDTO.
     */
    public CandidatoGestionDTO() {
    }

    /**
     * Obtiene el numero identificador del candidato.
     *
     * @return numero de candidato
     */
    public int getNroCandidato() {
        return nroCandidato;
    }

    /**
     * Establece el numero identificador del candidato.
     *
     * @param nroCandidato numero de candidato
     */
    public void setNroCandidato(int nroCandidato) {
        this.nroCandidato = nroCandidato;
    }

    /**
     * Obtiene el apellido del candidato.
     *
     * @return apellido del candidato
     */
    public String getApellido() {
        return apellido;
    }

    /**
     * Establece el apellido del candidato.
     *
     * @param apellido apellido del candidato
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /**
     * Obtiene el nombre del candidato.
     *
     * @return nombre del candidato
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del candidato.
     *
     * @param nombre nombre del candidato
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el tipo de documento del candidato.
     *
     * @return tipo de documento
     */
    public String getTipoDocumento() {
        return tipoDocumento;
    }

    /**
     * Establece el tipo de documento del candidato.
     *
     * @param tipoDocumento tipo de documento
     */
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    /**
     * Obtiene el numero de documento del candidato.
     *
     * @return numero de documento
     */
    public String getNroDocumento() {
        return nroDocumento;
    }

    /**
     * Establece el numero de documento del candidato.
     *
     * @param nroDocumento numero de documento
     */
    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    /**
     * Obtiene el correo electronico del candidato.
     *
     * @return correo electronico
     */
    public String getEmail() {
        return email;
    }

    /**
     * Establece el correo electronico del candidato.
     *
     * @param email correo electronico
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Obtiene el estado actual del cuestionario del candidato (si posee uno).
     *
     * @return estado del cuestionario o {@code "Disponible"}
     */
    public String getEstadoCuestionario() {
        return estadoCuestionario;
    }

    /**
     * Establece el estado actual del cuestionario del candidato.
     *
     * @param estadoCuestionario estado del cuestionario
     */
    public void setEstadoCuestionario(String estadoCuestionario) {
        this.estadoCuestionario = estadoCuestionario;
    }

    /**
     * Obtiene la clave de ingreso generada para el cuestionario del candidato.
     *
     * @return clave de ingreso alfanumerica de 8 caracteres
     */
    public String getClaveIngreso() {
        return claveIngreso;
    }

    /**
     * Establece la clave de ingreso generada para el cuestionario.
     *
     * @param claveIngreso clave de ingreso alfanumerica
     */
    public void setClaveIngreso(String claveIngreso) {
        this.claveIngreso = claveIngreso;
    }
}