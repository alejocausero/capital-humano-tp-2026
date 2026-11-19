package ar.edu.utn.frsf.capitalhumano.model;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Representa el documento inmutable de Orden de Merito emitido para un {@link Puesto}
 * y una {@link Empresa}, clasificando a los candidatos en aprobados, no aprobados
 * e incompletos/pendientes.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see ResultadoEvaluacion
 * @see Puesto
 * @see Empresa
 */
public class OrdenMerito {

    private int idOrden;
    private Date fechaEmision;
    private LocalTime horaEmision;
    private String emisor;
    private Puesto puesto;
    private Empresa empresa;
    private List<ResultadoEvaluacion> candidatosAprobados;
    private List<ResultadoEvaluacion> candidatosNoAlcanzaron;
    private List<Candidato> candidatosIncompletos;
    private List<Evaluacion> evaluacionesIncluidas;

    /**
     * Constructor por defecto que inicializa las listas de clasificacion del orden de merito.
     */
    public OrdenMerito() {
        this.candidatosAprobados = new ArrayList<>();
        this.candidatosNoAlcanzaron = new ArrayList<>();
        this.candidatosIncompletos = new ArrayList<>();
        this.evaluacionesIncluidas = new ArrayList<>();
    }

    /**
     * Obtiene el identificador unico del orden de merito.
     *
     * @return identificador numerico
     */
    public int getIdOrden() {
        return idOrden;
    }

    /**
     * Establece el identificador unico del orden de merito.
     *
     * @param idOrden identificador numerico a asignar
     */
    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    /**
     * Obtiene la fecha de emision del orden de merito.
     *
     * @return fecha de emision
     */
    public Date getFechaEmision() {
        return fechaEmision;
    }

    /**
     * Establece la fecha de emision del orden de merito.
     *
     * @param fechaEmision fecha de emision a asignar
     */
    public void setFechaEmision(Date fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    /**
     * Obtiene la hora exacta de emision del orden de merito.
     *
     * @return hora de emision
     */
    public LocalTime getHoraEmision() {
        return horaEmision;
    }

    /**
     * Establece la hora exacta de emision del orden de merito.
     *
     * @param horaEmision hora de emision a asignar
     */
    public void setHoraEmision(LocalTime horaEmision) {
        this.horaEmision = horaEmision;
    }

    /**
     * Obtiene el nombre o identificador del consultor emisor.
     *
     * @return emisor del orden de merito
     */
    public String getEmisor() {
        return emisor;
    }

    /**
     * Establece el nombre o identificador del consultor emisor.
     *
     * @param emisor emisor del orden de merito
     */
    public void setEmisor(String emisor) {
        this.emisor = emisor;
    }

    /**
     * Obtiene el puesto evaluado.
     *
     * @return instancia de {@link Puesto}
     */
    public Puesto getPuesto() {
        return puesto;
    }

    /**
     * Establece el puesto evaluado.
     *
     * @param puesto instancia de {@link Puesto}
     */
    public void setPuesto(Puesto puesto) {
        this.puesto = puesto;
    }

    /**
     * Obtiene la empresa solicitante.
     *
     * @return instancia de {@link Empresa}
     */
    public Empresa getEmpresa() {
        return empresa;
    }

    /**
     * Establece la empresa solicitante.
     *
     * @param empresa instancia de {@link Empresa}
     */
    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    /**
     * Obtiene la lista ordenada descendentemente por puntaje de los candidatos aprobados.
     *
     * @return lista de {@link ResultadoEvaluacion} aprobados
     */
    public List<ResultadoEvaluacion> getCandidatosAprobados() {
        return candidatosAprobados;
    }

    /**
     * Establece la lista de candidatos aprobados.
     *
     * @param candidatosAprobados lista de {@link ResultadoEvaluacion} aprobados
     */
    public void setCandidatosAprobados(List<ResultadoEvaluacion> candidatosAprobados) {
        this.candidatosAprobados = candidatosAprobados != null ? candidatosAprobados : new ArrayList<>();
    }

    /**
     * Obtiene la lista de candidatos con cuestionario completo que no alcanzaron el minimo requerido.
     *
     * @return lista de {@link ResultadoEvaluacion} no aprobados
     */
    public List<ResultadoEvaluacion> getCandidatosNoAlcanzaron() {
        return candidatosNoAlcanzaron;
    }

    /**
     * Establece la lista de candidatos completos que no alcanzaron los puntajes minimos.
     *
     * @param candidatosNoAlcanzaron lista de {@link ResultadoEvaluacion} no aprobados
     */
    public void setCandidatosNoAlcanzaron(List<ResultadoEvaluacion> candidatosNoAlcanzaron) {
        this.candidatosNoAlcanzaron = candidatosNoAlcanzaron != null ? candidatosNoAlcanzaron : new ArrayList<>();
    }

    /**
     * Obtiene la lista de candidatos cuyos cuestionarios no fueron completados.
     *
     * @return lista de {@link Candidato} con evaluacion no completa
     */
    public List<Candidato> getCandidatosIncompletos() {
        return candidatosIncompletos;
    }

    /**
     * Establece la lista de candidatos con cuestionarios no completados.
     *
     * @param candidatosIncompletos lista de {@link Candidato}
     */
    public void setCandidatosIncompletos(List<Candidato> candidatosIncompletos) {
        this.candidatosIncompletos = candidatosIncompletos != null ? candidatosIncompletos : new ArrayList<>();
    }

    /**
     * Obtiene todas las evaluaciones incluidas en este orden de merito.
     *
     * @return lista de {@link Evaluacion}
     */
    public List<Evaluacion> getEvaluacionesIncluidas() {
        return evaluacionesIncluidas;
    }

    /**
     * Establece todas las evaluaciones incluidas en este orden de merito.
     *
     * @param evaluacionesIncluidas lista de {@link Evaluacion}
     */
    public void setEvaluacionesIncluidas(List<Evaluacion> evaluacionesIncluidas) {
        this.evaluacionesIncluidas = evaluacionesIncluidas != null ? evaluacionesIncluidas : new ArrayList<>();
    }
}