package com.vm.logic.code;
import com.vm.interfaces.Operable;
import com.vm.logic.code.types.Modalidad;
import com.vm.logic.code.types.Nemotecnicos;

import java.util.LinkedList;
import java.util.List;

public class InstruccionIR extends Direccionable
implements Operable {

    private final Nemotecnicos nemotecnico;
    private final Modalidad modalidad;
    private final List<Operable> argumentos;
    private final byte tamArgs;

    public InstruccionIR(Nemotecnicos nemotecnico, Modalidad modalidad, DirMem direccion, int tamArgs) {
        super( direccion );
        this.nemotecnico = nemotecnico;
        this.modalidad = modalidad;
        this.tamArgs = (byte) tamArgs;
        this.argumentos = new LinkedList<>();
    }

    public Nemotecnicos getNemotecnico() {
        return nemotecnico;
    }

    public List<Operable> getArgumentos() {
        return argumentos;
    }

    public int getCostoCiclos() {
        return nemotecnico.calcularCostoTotal( modalidad, tamArgs, argumentos.size() );
    }

    public int calcularTamañoBytes(){
        return 1 + modalidad.getTam() + tamArgs * argumentos.size();
    }

    @Override
    public String toBinary(){
        StringBuilder salida = new StringBuilder();
        salida.append( nemotecnico.toBinary() );
        salida.append( modalidad.toBinary() );
            for(Operable operandoIR : argumentos)
                salida.append( operandoIR.toBinary() );
        return salida.toString();
    }

    @Override
    public String toHex() {
        return null;
    }

}