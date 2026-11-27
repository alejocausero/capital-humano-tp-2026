package ar.edu.utn.frsf.capitalhumano.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos enviado a la interfaz del candidato durante el CU026
 * con las instrucciones, tiempos, estado y bloque actual de preguntas a responder.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see PreguntaCuestionarioDTO
 */
public class CandidatoCuestionarioDTO {

    private int idEvaluacion;
    private int idCuestionario;
    private int nroCandidato;
    private String nombre;
    private String apellido;
    private String puesto;
    private String empresa;
    private String instrucciones;
    private int tiempoLimite;
    private long tiempoRestanteSegundos;
    private int bloqueActual;
    private int totalBloques;
    private List<PreguntaCuestionarioDTO> preguntas;
    private String estadoCuestionario;
    private String tokenSesion;

    /**
     * Constructor por defecto que inicializa la lista de preguntas vacia.
     */
    public CandidatoCuestionarioDTO() {
        this.preguntas = new ArrayList<>();
    }

    /**
     * Obtiene el identificador de la evaluacion asociada.
     *
     * @return identificador de la evaluacion
     */
    public int getIdEvaluacion() {
        return idEvaluacion;
    }

    /**
     * Establece el identificador de la evaluacion asociada.
     *
     * @param idEvaluacion identificador de la evaluacion
     */
    public void setIdEvaluacion(int idEvaluacion) {
        this.idEvaluacion = idEvaluacion;
    }

    /**
     * Obtiene el identificador del cuestionario.
     *
     * @return identificador del cuestionario
     */
    public int getIdCuestionario() {
        return idCuestionario;
    }

    /**
     * Establece el identificador del cuestionario.
     *
     * @param idCuestionario identificador del cuestionario
     */
    public void setIdCuestionario(int idCuestionario) {
        this.idCuestionario = idCuestionario;
    }

    /**
     * Obtiene el numero de candidato.
     *
     * @return numero de candidato
     */
    public int getNroCandidato() {
        return nroCandidato;
    }

    /**
     * Establece el numero de candidato.
     *
     * @param nroCandidato numero de candidato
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
     * @param nombre nombre del candidato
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
     * @param apellido apellido del candidato
     */
    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    /**
     * Obtiene el nombre del puesto evaluado.
     *
     * @return nombre del puesto
     */
    public String getPuesto() {
        return puesto;
    }

    /**
     * Establece el nombre del puesto evaluado.
     *
     * @param puesto nombre del puesto
     */
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    /**
     * Obtiene el nombre de la empresa solicitante.
     *
     * @return nombre de la empresa
     */
    public String getEmpresa() {
        return empresa;
    }

    /**
     * Establece el nombre de la empresa solicitante.
     *
     * @param empresa nombre de la empresa
     */
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    /**
     * Obtiene las instrucciones del cuestionario.
     *
     * @return texto de instrucciones
     */
    public String getInstrucciones() {
        return instrucciones;
    }

    /**
     * Establece las instrucciones del cuestionario.
     *
     * @param instrucciones texto de instrucciones
     */
    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    /**
     * Obtiene el tiempo limite total configurado en minutos.
     *
     * @return tiempo limite en minutos
     */
    public int getTiempoLimite() {
        return tiempoLimite;
    }

    /**
     * Establece el tiempo limite total configurado en minutos.
     *
     * @param tiempoLimite tiempo limite en minutos
     */
    public void setTiempoLimite(int tiempoLimite) {
        this.tiempoLimite = tiempoLimite;
    }

    /**
     * Obtiene el tiempo restante disponible en segundos.
     *
     * @return segundos restantes para finalizar el cuestionario
     */
    public long getTiempoRestanteSegundos() {
        return tiempoRestanteSegundos;
    }

    /**
     * Establece el tiempo restante disponible en segundos.
     *
     * @param tiempoRestanteSegundos segundos restantes
     */
    public void setTiempoRestanteSegundos(long tiempoRestanteSegundos) {
        this.tiempoRestanteSegundos = tiempoRestanteSegundos;
    }

    /**
     * Obtiene el numero de bloque pendiente actual en el wizard.
     *
     * @return numero de bloque actual
     */
    public int getBloqueActual() {
        return bloqueActual;
    }

    /**
     * Establece el numero de bloque pendiente actual en el wizard.
     *
     * @param bloqueActual numero de bloque actual
     */
    public void setBloqueActual(int bloqueActual) {
        this.bloqueActual = bloqueActual;
    }

    /**
     * Obtiene la cantidad total de bloques del cuestionario.
     *
     * @return total de bloques
     */
    public int getTotalBloques() {
        return totalBloques;
    }

    /**
     * Establece la cantidad total de bloques del cuestionario.
     *
     * @param totalBloques total de bloques
     */
    public void setTotalBloques(int totalBloques) {
        this.totalBloques = totalBloques;
    }

    /**
     * Obtiene las preguntas correspondientes al bloque actual del wizard.
     *
     * @return lista de {@link PreguntaCuestionarioDTO}
     */
    public List<PreguntaCuestionarioDTO> getPreguntas() {
        return preguntas;
    }

    /**
     * Establece las preguntas correspondientes al bloque actual del wizard.
     *
     * @param preguntas lista de {@link PreguntaCuestionarioDTO}
     */
    public void setPreguntas(List<PreguntaCuestionarioDTO> preguntas) {
        this.preguntas = preguntas != null ? preguntas : new ArrayList<>();
    }

    /**
     * Obtiene el estado actual del cuestionario.
     *
     * @return estado del cuestionario
     */
    public String getEstadoCuestionario() {
        return estadoCuestionario;
    }

    /**
     * Establece el estado actual del cuestionario.
     *
     * @param estadoCuestionario estado del cuestionario
     */
    public void setEstadoCuestionario(String estadoCuestionario) {
        this.estadoCuestionario = estadoCuestionario;
    }

    /**
     * Obtiene el token de sesion del candidato. Solo viaja en la respuesta de la autenticacion;
     * el cliente lo envia en el encabezado {@code X-Token-Cuestionario} de los pedidos siguientes.
     *
     * @return token de sesion, o {@code null} fuera de la autenticacion
     */
    public String getTokenSesion() {
        return tokenSesion;
    }

    /**
     * Establece el token de sesion del candidato.
     *
     * @param tokenSesion token de sesion emitido al autenticar
     */
    public void setTokenSesion(String tokenSesion) {
        this.tokenSesion = tokenSesion;
    }
}
