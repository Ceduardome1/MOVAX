//Estructura para representar el agrupamiento de operaciones
package com.interaction.graficable;

import com.vm.logic.code.Etiqueta;
import com.interaction.contextual.ExpresionContext;
import com.compiler.models.traduccion.Instruccion;
import com.compiler.models.traduccion.Operacion;
import com.core.dsa.ListaDoble;

public class Bloque extends Instruccion {

    private final ListaDoble<Operacion> operaciones;
    private final Etiqueta etiquetaInicio, etiquetaFin;
    private Bloque superior;

    public Bloque( Etiqueta etiqueta ) {
        this( etiqueta, ExpresionContext.BLOQUE_GENERICO);
    }
    public Bloque( Etiqueta etiqueta, ExpresionContext context ) {
        super(context);
        etiquetaInicio = etiqueta;
        etiquetaFin = new Etiqueta( etiqueta );
        operaciones = new ListaDoble<>();
        superior = null;
    }

    public void agregarOperacion( Operacion operacion ) {
        operaciones.MeterFin( operacion );
    }
    public void agregarInstruccion( Operacion operacion ) {
        operaciones.MeterFin( operacion );
    }
    public ListaDoble<Operacion> getOperaciones() {
        return operaciones;
    }

        public Etiqueta getEtiquetaInicio() {
        return etiquetaInicio;
    }
    public Etiqueta getEtiquetaFin() {
        return etiquetaFin;
    }
    public Bloque getSuperior() {
        return superior;
    }
    public void setSuperior( Bloque superior ) {
        this.superior = superior;
    }

}