package ar.edu.utn.frsf.capitalhumano.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Representa el cuestionario individual generado para un candidato dentro de una
 * {@link Evaluacion}, conteniendo las preguntas asignadas, los bloques del wizard,
 * el control de tiempos y las respuestas registradas.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Evaluacion
 * @see Pregunta
 * @see RespuestaCompletada
 */
public class Cuestionario {

    private int idCuestionario;
    private String instrucciones;
    private int tiempoLimite;
    private String estado;
    private String claveIngreso;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private LocalDateTime ultimoIngreso;
    private int cantidadAccesos;
    private LocalDateTime fechaCambioEstado;
    private String hashTokenSesion;
    private List<Pregunta> preguntas;
    private Map<Integer, Integer> bloquePorPregunta;
    private List<RespuestaCompletada> respuestas;

    /**
     * Constructor por defecto que inicializa las colecciones internas del cuestionario.
     */
    public Cuestionario() {
        this.preguntas = new ArrayList<>();
        this.bloquePorPregunta = new HashMap<>();
        this.respuestas = new ArrayList<>();
    }

    /**
     * Obtiene el identificador unico del cuestionario.
     *
     * @return identificador numerico del cuestionario
     */
    public int getIdCuestionario() {
        return idCuestionario;
    }

    /**
     * Establece el identificador unico del cuestionario.
     *
     * @param idCuestionario identificador numerico a asignar
     */
    public void setIdCuestionario(int idCuestionario) {
        this.idCuestionario = idCuestionario;
    }

    /**
     * Obtiene el texto de instrucciones mostrado al iniciar el cuestionario.
     *
     * @return instrucciones del cuestionario
     */
    public String getInstrucciones() {
        return instrucciones;
    }

    /**
     * Establece el texto de instrucciones del cuestionario.
     *
     * @param instrucciones texto de instrucciones a asignar
     */
    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    /**
     * Obtiene el tiempo limite maximo expresado en minutos.
     *
     * @return duracion maxima en minutos
     */
    public int getTiempoLimite() {
        return tiempoLimite;
    }

    /**
     * Establece el tiempo limite maximo expresado en minutos.
     *
     * @param tiempoLimite duracion maxima en minutos
     */
    public void setTiempoLimite(int tiempoLimite) {
        this.tiempoLimite = tiempoLimite;
    }

    /**
     * Obtiene el estado actual del cuestionario (Activo, En Proceso, Completo, Incompleto, Sin Contestar).
     *
     * @return estado del cuestionario
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado actual del cuestionario.
     *
     * @param estado nuevo estado del cuestionario
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * Obtiene la clave de ingreso asociada al cuestionario.
     *
     * @return clave de ingreso alfanumerica
     */
    public String getClaveIngreso() {
        return claveIngreso;
    }

    /**
     * Establece la clave de ingreso asociada al cuestionario.
     *
     * @param claveIngreso clave de ingreso alfanumerica
     */
    public void setClaveIngreso(String claveIngreso) {
        this.claveIngreso = claveIngreso;
    }

    /**
     * Obtiene la fecha y hora de creacion del cuestionario.
     *
     * @return marca temporal de creacion
     */
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    /**
     * Establece la fecha y hora de creacion del cuestionario.
     *
     * @param fechaCreacion marca temporal de creacion
     */
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    /**
     * Obtiene la fecha y hora del primer ingreso efectivo a responder preguntas.
     *
     * @return marca temporal de inicio
     */
    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    /**
     * Establece la fecha y hora de inicio del cuestionario.
     *
     * @param fechaInicio marca temporal de inicio
     */
    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    /**
     * Obtiene la fecha y hora de finalizacion del cuestionario.
     *
     * @return marca temporal de finalizacion
     */
    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    /**
     * Establece la fecha y hora de finalizacion del cuestionario.
     *
     * @param fechaFin marca temporal de finalizacion
     */
    public void setFechaFin(LocalDateTime fechaFin) {
        this.fechaFin = fechaFin;
    }

    /**
     * Obtiene la fecha y hora del ultimo acceso del candidato.
     *
     * @return marca temporal del ultimo ingreso
     */
    public LocalDateTime getUltimoIngreso() {
        return ultimoIngreso;
    }

    /**
     * Establece la fecha y hora del ultimo acceso del candidato.
     *
     * @param ultimoIngreso marca temporal del ultimo ingreso
     */
    public void setUltimoIngreso(LocalDateTime ultimoIngreso) {
        this.ultimoIngreso = ultimoIngreso;
    }

    /**
     * Obtiene la fecha y hora del ultimo cambio de estado del cuestionario
     * (por ejemplo, el paso a "Incompleto" o "Sin Contestar" de los CU026 y CU032).
     *
     * @return marca temporal del ultimo cambio de estado
     */
    public LocalDateTime getFechaCambioEstado() {
        return fechaCambioEstado;
    }

    /**
     * Establece la fecha y hora del ultimo cambio de estado del cuestionario.
     *
     * @param fechaCambioEstado marca temporal del cambio de estado
     */
    public void setFechaCambioEstado(LocalDateTime fechaCambioEstado) {
        this.fechaCambioEstado = fechaCambioEstado;
    }

    /**
     * Obtiene el hash SHA-256 del token de sesion vigente del candidato (CU026).
     * Solo se guarda el hash: el token en claro lo conoce unicamente el navegador del candidato.
     *
     * @return hash hexadecimal del token de sesion, o {@code null} si nadie se autentico
     */
    public String getHashTokenSesion() {
        return hashTokenSesion;
    }

    /**
     * Establece el hash SHA-256 del token de sesion vigente del candidato.
     *
     * @param hashTokenSesion hash hexadecimal del token de sesion
     */
    public void setHashTokenSesion(String hashTokenSesion) {
        this.hashTokenSesion = hashTokenSesion;
    }

    /**
     * Cambia el estado del cuestionario y registra la fecha y hora en que se produjo el cambio.
     *
     * @param nuevoEstado estado al que pasa el cuestionario
     * @param momento fecha y hora del cambio
     */
    public void cambiarEstado(String nuevoEstado, LocalDateTime momento) {
        this.estado = nuevoEstado;
        this.fechaCambioEstado = momento;
    }

    /**
     * Obtiene la cantidad de accesos registrados por el candidato.
     *
     * @return numero de accesos realizados
     */
    public int getCantidadAccesos() {
        return cantidadAccesos;
    }

    /**
     * Establece la cantidad de accesos registrados por el candidato.
     *
     * @param cantidadAccesos numero de accesos
     */
    public void setCantidadAccesos(int cantidadAccesos) {
        this.cantidadAccesos = cantidadAccesos;
    }

    /**
     * Obtiene la lista ordenada de preguntas asignadas al cuestionario.
     *
     * @return lista de {@link Pregunta}
     */
    public List<Pregunta> getPreguntas() {
        return preguntas;
    }

    /**
     * Establece la lista ordenada de preguntas asignadas al cuestionario.
     *
     * @param preguntas lista de {@link Pregunta}
     */
    public void setPreguntas(List<Pregunta> preguntas) {
        this.preguntas = preguntas != null ? preguntas : new ArrayList<>();
    }

    /**
     * Obtiene el mapa que relaciona cada identificador de pregunta con su numero de bloque.
     *
     * @return mapa de idPregunta hacia numero de bloque
     */
    public Map<Integer, Integer> getBloquePorPregunta() {
        return bloquePorPregunta;
    }

    /**
     * Establece el mapa de asignacion de bloques por pregunta.
     *
     * @param bloquePorPregunta mapa de idPregunta hacia numero de bloque
     */
    public void setBloquePorPregunta(Map<Integer, Integer> bloquePorPregunta) {
        this.bloquePorPregunta = bloquePorPregunta != null ? bloquePorPregunta : new HashMap<>();
    }

    /**
     * Obtiene las respuestas registradas hasta el momento por el candidato.
     *
     * @return lista de {@link RespuestaCompletada}
     */
    public List<RespuestaCompletada> getRespuestas() {
        return respuestas;
    }

    /**
     * Establece las respuestas registradas en el cuestionario.
     *
     * @param respuestas lista de {@link RespuestaCompletada}
     */
    public void setRespuestas(List<RespuestaCompletada> respuestas) {
        this.respuestas = respuestas != null ? respuestas : new ArrayList<>();
    }

    /**
     * Registra o actualiza una respuesta completada dentro del cuestionario.
     *
     * @param r instancia de {@link RespuestaCompletada} a incorporar
     */
    public void agregarRespuesta(RespuestaCompletada r) {
        if (r == null || r.getPregunta() == null) {
            return;
        }
        this.respuestas.removeIf(existente ->
                existente.getPregunta() != null
                        && existente.getPregunta().getIdPregunta() == r.getPregunta().getIdPregunta());
        this.respuestas.add(r);
    }

    /**
     * Indica si todas las preguntas asignadas al cuestionario ya cuentan con una respuesta.
     *
     * @return {@code true} si el cuestionario tiene todas sus preguntas respondidas; {@code false} en caso contrario
     */
    public boolean estaCompleto() {
        return !preguntas.isEmpty() && respuestas.size() >= preguntas.size();
    }
}