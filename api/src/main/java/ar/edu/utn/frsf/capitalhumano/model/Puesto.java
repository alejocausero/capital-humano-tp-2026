package ar.edu.utn.frsf.capitalhumano.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa un puesto o funcion laboral requerido por una {@link Empresa},
 * junto con las caracteristicas y competencias minimas exigidas a los candidatos.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Empresa
 * @see CaracteristicaPuesto
 */
public class Puesto {

    private String codigo;
    private String nombre;
    private String descripcion;
    private Empresa empresa;
    private List<CaracteristicaPuesto> caracteristicas;

    /**
     * Constructor por defecto que inicializa la lista de caracteristicas vacia.
     */
    public Puesto() {
        this.caracteristicas = new ArrayList<>();
    }

    /**
     * Constructor parametrizado de la entidad Puesto.
     *
     * @param codigo codigo identificador unico del puesto
     * @param nombre nombre del puesto o funcion
     * @param descripcion descripcion detallada del perfil buscado
     * @param empresa empresa solicitante del puesto
     */
    public Puesto(String codigo, String nombre, String descripcion, Empresa empresa) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.empresa = empresa;
        this.caracteristicas = new ArrayList<>();
    }

    /**
     * Obtiene el codigo identificador unico del puesto.
     *
     * @return codigo del puesto
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Establece el codigo identificador unico del puesto.
     *
     * @param codigo nuevo codigo del puesto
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
     * @param nombre nuevo nombre del puesto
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
     * @param desc nueva descripcion del puesto
     */
    public void setDescripcion(String desc) {
        this.descripcion = desc;
    }

    /**
     * Obtiene la empresa a la cual pertenece el puesto.
     *
     * @return instancia de {@link Empresa} asociada
     */
    public Empresa getEmpresa() {
        return empresa;
    }

    /**
     * Establece la empresa a la cual pertenece el puesto.
     *
     * @param e instancia de {@link Empresa} a asociar
     */
    public void setEmpresa(Empresa e) {
        this.empresa = e;
    }

    /**
     * Obtiene la lista de caracteristicas (competencias y ponderaciones) del puesto.
     *
     * @return lista de {@link CaracteristicaPuesto}
     */
    public List<CaracteristicaPuesto> getCaracteristicas() {
        return caracteristicas;
    }

    /**
     * Agrega una caracteristica de competencia al puesto.
     *
     * @param c caracteristica a incorporar
     */
    public void agregarCaracteristica(CaracteristicaPuesto c) {
        if (c != null) {
            this.caracteristicas.add(c);
        }
    }

    /**
     * Quita una caracteristica de competencia del puesto.
     *
     * @param c caracteristica a remover
     */
    public void quitarCaracteristica(CaracteristicaPuesto c) {
        this.caracteristicas.remove(c);
    }
}