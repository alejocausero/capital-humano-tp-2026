package ar.edu.utn.frsf.capitalhumano.dto;

/**
 * Objeto de transferencia de datos que expone cada competencia requerida por un puesto
 * junto con su ponderacion minima exigida (CU025).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see PuestoDTO
 */
public class CaracteristicaPuestoDTO {

    private int idCompetencia;
    private String nombreCompetencia;
    private double ponderacionRequerida;

    /**
     * Constructor por defecto de CaracteristicaPuestoDTO.
     */
    public CaracteristicaPuestoDTO() {
    }

    /**
     * Constructor parametrizado de CaracteristicaPuestoDTO.
     *
     * @param idCompetencia identificador de la competencia
     * @param nombreCompetencia nombre de la competencia
     * @param ponderacionRequerida ponderacion minima requerida
     */
    public CaracteristicaPuestoDTO(int idCompetencia, String nombreCompetencia, double ponderacionRequerida) {
        this.idCompetencia = idCompetencia;
        this.nombreCompetencia = nombreCompetencia;
        this.ponderacionRequerida = ponderacionRequerida;
    }

    /**
     * Obtiene el identificador de la competencia.
     *
     * @return identificador de competencia
     */
    public int getIdCompetencia() {
        return idCompetencia;
    }

    /**
     * Establece el identificador de la competencia.
     *
     * @param idCompetencia identificador de competencia
     */
    public void setIdCompetencia(int idCompetencia) {
        this.idCompetencia = idCompetencia;
    }

    /**
     * Obtiene el nombre de la competencia.
     *
     * @return nombre de la competencia
     */
    public String getNombreCompetencia() {
        return nombreCompetencia;
    }

    /**
     * Establece el nombre de la competencia.
     *
     * @param nombreCompetencia nombre de la competencia
     */
    public void setNombreCompetencia(String nombreCompetencia) {
        this.nombreCompetencia = nombreCompetencia;
    }

    /**
     * Obtiene la ponderacion minima requerida.
     *
     * @return ponderacion requerida
     */
    public double getPonderacionRequerida() {
        return ponderacionRequerida;
    }

    /**
     * Establece la ponderacion minima requerida.
     *
     * @param ponderacionRequerida ponderacion requerida
     */
    public void setPonderacionRequerida(double ponderacionRequerida) {
        this.ponderacionRequerida = ponderacionRequerida;
    }
}