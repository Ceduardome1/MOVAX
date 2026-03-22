package com.compiler.models.tokensIntermedios.types;
import com.compiler.models.tokensIntermedios.DirMem;
import com.compiler.models.tokensIntermedios.OperandoIR;

public abstract class Direccionable implements OperandoIR {

    private final DirMem direccion;

    protected Direccionable(DirMem direccion) {
        this.direccion = direccion;
    }

    @Override
    public String toBinary(){
        return direccion.toBinary();
    }

    @Override
    public String toHex(){
        return direccion.toHex();
    }

}