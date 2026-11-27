package ar.edu.utn.frsf.capitalhumano.model;

import java.time.LocalDateTime;

/**
 * Registro de auditoria de una operacion sobre una entidad del sistema. Lo exigen los
 * requerimientos especiales de las bajas (CU011, CU015, CU019, CU023 y CU031): se debe
 * registrar el usuario que elimino el dato y la fecha y hora de la eliminacion.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 */
public class RegistroAuditoria {

    /** Accion registrada al dar de baja (eliminacion logica) una entidad. */
    public static final String ACCION_BAJA = "BAJA";

    private int idAuditoria;
    private LocalDateTime fechaHora;
    private String usuario;
    private String accion;
    private String entidad;
    private String idEntidad;
    private String detalle;

    /**
     * Constructor por defecto.
     */
    public RegistroAuditoria() {
    }

    /**
     * Construye un registro de auditoria con la fecha y hora actuales.
     *
     * @param usuario usuario que realizo la operacion
     * @param accion accion realizada (por ejemplo {@link #ACCION_BAJA})
     * @param entidad nombre de la entidad afectada (por ejemplo "PREGUNTA")
     * @param idEntidad identificador de la entidad afectada
     * @param detalle descripcion legible de la operacion
     */
    public RegistroAuditoria(String usuario, String accion, String entidad, String idEntidad, String detalle) {
        this.fechaHora = LocalDateTime.now();
        this.usuario = usuario;
        this.accion = accion;
        this.entidad = entidad;
        this.idEntidad = idEntidad;
        this.detalle = detalle;
    }

    /** @return identificador del registro */
    public int getIdAuditoria() {
        return idAuditoria;
    }

    /** @param idAuditoria identificador del registro */
    public void setIdAuditoria(int idAuditoria) {
        this.idAuditoria = idAuditoria;
    }

    /** @return fecha y hora de la operacion */
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    /** @param fechaHora fecha y hora de la operacion */
    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    /** @return usuario que realizo la operacion */
    public String getUsuario() {
        return usuario;
    }

    /** @param usuario usuario que realizo la operacion */
    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    /** @return accion realizada */
    public String getAccion() {
        return accion;
    }

    /** @param accion accion realizada */
    public void setAccion(String accion) {
        this.accion = accion;
    }

    /** @return entidad afectada */
    public String getEntidad() {
        return entidad;
    }

    /** @param entidad entidad afectada */
    public void setEntidad(String entidad) {
        this.entidad = entidad;
    }

    /** @return identificador de la entidad afectada */
    public String getIdEntidad() {
        return idEntidad;
    }

    /** @param idEntidad identificador de la entidad afectada */
    public void setIdEntidad(String idEntidad) {
        this.idEntidad = idEntidad;
    }

    /** @return descripcion de la operacion */
    public String getDetalle() {
        return detalle;
    }

    /** @param detalle descripcion de la operacion */
    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}
