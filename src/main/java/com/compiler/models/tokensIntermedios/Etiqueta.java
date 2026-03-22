package com.compiler.models.tokensIntermedios;

public class Etiqueta implements OperandoIR {

    private final String clave;
    private DirMem dirMem;

    public Etiqueta( String clave, DirMem direccion )
    {
        this.clave = clave;
        this.dirMem = direccion;
    }

    public String getClave() {
        return clave;
    }

    public DirMem getDirMem() {
        return dirMem;
    }

    public void setDirMem( DirMem dirMem ) {
        this.dirMem = dirMem;
    }

    public String toString()
    {
        return String.format( "%s - %s", dirMem, clave );
    }

    @Override
    public String toBinary() {
        return dirMem.toBinary();
    }

    @Override
    public String toHex() {
        return dirMem.toHex();
    }

}
