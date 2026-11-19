package ar.edu.utn.frsf.capitalhumano.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos para representar un puesto o funcion laboral,
 * sus competencias requeridas y las estadisticas de evaluaciones para el CU025 y CU028.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see CaracteristicaPuestoDTO
 */
public class PuestoDTO {

    private String codigo;
    private String nombre;
    private String descripcion;
    private int idEmpresa;
    private String empresa;
    private int cantidadCandidatos;
    private int evaluacionesCompletas;
    private List<CaracteristicaPuestoDTO> competencias;

    /**
     * Constructor por defecto que inicializa la lista de competencias vacia.
     */
    public PuestoDTO() {
        this.competencias = new ArrayList<>();
    }

    /**
     * Obtiene el codigo del puesto.
     *
     * @return codigo unico del puesto
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Establece el codigo del puesto.
     *
     * @param codigo codigo unico del puesto
     */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /**
     * Obtiene el nombre del puesto.
     *
     * @return nombre del puesto
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del puesto.
     *
     * @param nombre nombre del puesto
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene la descripcion del puesto.
     *
     * @return descripcion del puesto
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripcion del puesto.
     *
     * @param descripcion descripcion del puesto
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene el identificador de la empresa asociada.
     *
     * @return identificador de la empresa
     */
    public int getIdEmpresa() {
        return idEmpresa;
    }

    /**
     * Establece el identificador de la empresa asociada.
     *
     * @param idEmpresa identificador de la empresa
     */
    public void setIdEmpresa(int idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    /**
     * Obtiene el nombre de la empresa asociada.
     *
     * @return nombre de la empresa
     */
    public String getEmpresa() {
        return empresa;
    }

    /**
     * Establece el nombre de la empresa asociada.
     *
     * @param empresa nombre de la empresa
     */
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    /**
     * Obtiene la cantidad total de candidatos con evaluaciones en el puesto.
     *
     * @return total de candidatos evaluados o en proceso
     */
    public int getCantidadCandidatos() {
        return cantidadCandidatos;
    }

    /**
     * Establece la cantidad total de candidatos asociados al puesto.
     *
     * @param cantidadCandidatos total de candidatos
     */
    public void setCantidadCandidatos(int cantidadCandidatos) {
        this.cantidadCandidatos = cantidadCandidatos;
    }

    /**
     * Obtiene la cantidad de evaluaciones en estado Completo para el puesto.
     *
     * @return cantidad de evaluaciones completas
     */
    public int getEvaluacionesCompletas() {
        return evaluacionesCompletas;
    }

    /**
     * Establece la cantidad de evaluaciones en estado Completo para el puesto.
     *
     * @param evaluacionesCompletas cantidad de evaluaciones completas
     */
    public void setEvaluacionesCompletas(int evaluacionesCompletas) {
        this.evaluacionesCompletas = evaluacionesCompletas;
    }

    /**
     * Obtiene el detalle de competencias y ponderaciones minimas del puesto.
     *
     * @return lista de {@link CaracteristicaPuestoDTO}
     */
    public List<CaracteristicaPuestoDTO> getCompetencias() {
        return competencias;
    }

    /**
     * Establece el detalle de competencias y ponderaciones minimas del puesto.
     *
     * @param competencias lista de {@link CaracteristicaPuestoDTO}
     */
    public void setCompetencias(List<CaracteristicaPuestoDTO> competencias) {
        this.competencias = competencias != null ? competencias : new ArrayList<>();
    }
}