package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa una empresa cliente que solicita la evaluacion de candidatos
 * para cubrir determinados puestos o funciones.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Puesto
 */
public class Empresa {

    private int idEmpresa;
    private String nombre;

    /**
     * Constructor por defecto de la entidad Empresa.
     */
    public Empresa() {
    }

    /**
     * Constructor parametrizado de la entidad Empresa.
     *
     * @param idEmpresa identificador unico de la empresa
     * @param nombre razon social o nombre de la empresa
     */
    public Empresa(int idEmpresa, String nombre) {
        this.idEmpresa = idEmpresa;
        this.nombre = nombre;
    }

    /**
     * Obtiene el identificador unico de la empresa.
     *
     * @return identificador numerico de la empresa
     */
    public int getIdEmpresa() {
        return idEmpresa;
    }

    /**
     * Establece el identificador unico de la empresa.
     *
     * @param idEmpresa identificador numerico a asignar
     */
    public void setIdEmpresa(int idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    /**
     * Obtiene el nombre de la empresa.
     *
     * @return nombre de la empresa
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre de la empresa.
     *
     * @param nombre nuevo nombre de la empresa
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}