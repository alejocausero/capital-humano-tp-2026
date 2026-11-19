package ar.edu.utn.frsf.capitalhumano.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos que consolida el resultado completo de la emision
 * de un Orden de Merito (CU028), agrupando candidatos aprobados, no aprobados y pendientes.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OrdenMeritoItemDTO
 */
public class OrdenMeritoDTO {

    private int idOrden;
    private String fechaEmision;
    private String horaEmision;
    private String emisor;
    private String codigoPuesto;
    private String puesto;
    private String empresa;
    private List<OrdenMeritoItemDTO> aprobados;
    private List<OrdenMeritoItemDTO> noAlcanzaron;
    private List<OrdenMeritoItemDTO> restoPorEstado;

    /**
     * Constructor por defecto que inicializa las listas del reporte vacias.
     */
    public OrdenMeritoDTO() {
        this.aprobados = new ArrayList<>();
        this.noAlcanzaron = new ArrayList<>();
        this.restoPorEstado = new ArrayList<>();
    }

    /**
     * Obtiene el identificador unico del orden de merito generado.
     *
     * @return identificador del orden de merito
     */
    public int getIdOrden() {
        return idOrden;
    }

    /**
     * Establece el identificador unico del orden de merito generado.
     *
     * @param idOrden identificador del orden de merito
     */
    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    /**
     * Obtiene la fecha de emision del reporte.
     *
     * @return fecha de emision formateada
     */
    public String getFechaEmision() {
        return fechaEmision;
    }

    /**
     * Establece la fecha de emision del reporte.
     *
     * @param fechaEmision fecha de emision
     */
    public void setFechaEmision(String fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    /**
     * Obtiene la hora de emision del reporte.
     *
     * @return hora de emision formateada
     */
    public String getHoraEmision() {
        return horaEmision;
    }

    /**
     * Establece la hora de emision del reporte.
     *
     * @param horaEmision hora de emision
     */
    public void setHoraEmision(String horaEmision) {
        this.horaEmision = horaEmision;
    }

    /**
     * Obtiene el nombre del consultor que emitio el orden de merito.
     *
     * @return nombre del emisor
     */
    public String getEmisor() {
        return emisor;
    }

    /**
     * Establece el nombre del consultor que emitio el orden de merito.
     *
     * @param emisor nombre del emisor
     */
    public void setEmisor(String emisor) {
        this.emisor = emisor;
    }

    /**
     * Obtiene el codigo del puesto evaluado.
     *
     * @return codigo del puesto
     */
    public String getCodigoPuesto() {
        return codigoPuesto;
    }

    /**
     * Establece el codigo del puesto evaluado.
     *
     * @param codigoPuesto codigo del puesto
     */
    public void setCodigoPuesto(String codigoPuesto) {
        this.codigoPuesto = codigoPuesto;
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
     * Obtiene la lista de candidatos aprobados ordenados descendentemente por puntaje.
     *
     * @return lista de {@link OrdenMeritoItemDTO} aprobados
     */
    public List<OrdenMeritoItemDTO> getAprobados() {
        return aprobados;
    }

    /**
     * Establece la lista de candidatos aprobados.
     *
     * @param aprobados lista de {@link OrdenMeritoItemDTO} aprobados
     */
    public void setAprobados(List<OrdenMeritoItemDTO> aprobados) {
        this.aprobados = aprobados != null ? aprobados : new ArrayList<>();
    }

    /**
     * Obtiene la lista de candidatos completos que no alcanzaron el minimo requerido.
     *
     * @return lista de {@link OrdenMeritoItemDTO} no aprobados
     */
    public List<OrdenMeritoItemDTO> getNoAlcanzaron() {
        return noAlcanzaron;
    }

    /**
     * Establece la lista de candidatos completos que no alcanzaron el minimo requerido.
     *
     * @param noAlcanzaron lista de {@link OrdenMeritoItemDTO} no aprobados
     */
    public void setNoAlcanzaron(List<OrdenMeritoItemDTO> noAlcanzaron) {
        this.noAlcanzaron = noAlcanzaron != null ? noAlcanzaron : new ArrayList<>();
    }

    /**
     * Obtiene el resto de candidatos agrupados por el estado de su cuestionario.
     *
     * @return lista de {@link OrdenMeritoItemDTO} con cuestionarios no completos
     */
    public List<OrdenMeritoItemDTO> getRestoPorEstado() {
        return restoPorEstado;
    }

    /**
     * Establece el resto de candidatos agrupados por el estado de su cuestionario.
     *
     * @param restoPorEstado lista de {@link OrdenMeritoItemDTO}
     */
    public void setRestoPorEstado(List<OrdenMeritoItemDTO> restoPorEstado) {
        this.restoPorEstado = restoPorEstado != null ? restoPorEstado : new ArrayList<>();
    }
}