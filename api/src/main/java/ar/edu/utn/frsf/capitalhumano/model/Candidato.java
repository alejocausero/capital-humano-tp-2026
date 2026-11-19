package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa a un postulante registrado en el sistema que puede ser convocado
 * a rendir cuestionarios de evaluacion de competencias.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Evaluacion
 */
public class Candidato {

    private int nroCandidato;
    private String nombre;
    private String apellido;
    private String tipoDocumento;
    private String nroDocumento;
    private String claveIngreso;
    private String email;

    /**
     * Constructor por defecto de la entidad Candidato.
     */
    public Candidato() {
    }

    /**
     * Constructor parametrizado de la entidad Candidato.
     *
     * @param nroCandidato numero identificador unico del candidato
     * @param nombre nombre de pila del candidato
     * @param apellido apellido del candidato
     * @param tipoDocumento tipo de documento (DNI, LE, LC, PP)
     * @param nroDocumento numero de documento del candidato
     * @param claveIngreso clave alfanumerica asignada para ingresar al cuestionario
     * @param email correo electronico de contacto del candidato
     */
    public Candidato(int nroCandidato, String nombre, String apellido, String tipoDocumento,
                     String nroDocumento, String claveIngreso, String email) {
        this.nroCandidato = nroCandidato;
        this.nombre = nombre;
        this.apellido = apellido;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.claveIngreso = claveIngreso;
        this.email = email;
    }

    /**
     * Obtiene el numero identificador del candidato.
     *
     * @return numero unico del candidato
     */
    public int getNroCandidato() {
        return nroCandidato;
    }

    /**
     * Establece el numero identificador del candidato.
     *
     * @param nroCandidato numero unico a asignar
     */
    public void setNroCandidato(int nroCandidato) {
        this.nroCandidato = nroCandidato;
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
     * @param nombre nuevo nombre del candidato
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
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
     * @param apellido nuevo apellido del candidato
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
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
     * @param tipoDocumento tipo de documento a asignar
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
     * @param nroDocumento numero de documento a asignar
     */
    public void setNroDocumento(String nroDocumento) {
        this.nroDocumento = nroDocumento;
    }

    /**
     * Obtiene la clave de ingreso activa del candidato.
     *
     * @return clave de ingreso alfanumerica
     */
    public String getClaveIngreso() {
        return claveIngreso;
    }

    /**
     * Establece la clave de ingreso del candidato.
     *
     * @param claveIngreso clave de ingreso alfanumerica de 8 caracteres
     */
    public void setClaveIngreso(String claveIngreso) {
        this.claveIngreso = claveIngreso;
    }

    /**
     * Obtiene el correo electronico del candidato.
     *
     * @return direccion de correo electronico
     */
    public String getEmail() {
        return email;
    }

    /**
     * Establece el correo electronico del candidato.
     *
     * @param email direccion de correo electronico a asignar
     */
    public void setEmail(String email) {
        this.email = email;
    }
}