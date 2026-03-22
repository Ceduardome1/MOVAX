package com.compiler.models.tokensIntermedios;
public abstract class Direccionable implements OperandoIR {

    protected final DirMem direccion;
    public Direccionable(DirMem direccion) { this.direccion = direccion; }
    public DirMem getDirMem() { return direccion; }
    public String toBinaryDir() { return direccion.toBinary(); }
    public String toHexDir() { return direccion.toHex();}

}
