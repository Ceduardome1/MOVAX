package com.vm.logic.code;

import com.vm.interfaces.Operable;
import com.vm.logic.code.types.EtiqType;

public class Etiqueta implements Operable {

    private EtiqType tipo;
    private String clave;
    private DirMem dirMem;

    public Etiqueta() {
        this.clave = null;
        this.dirMem = null;
        this.tipo = null;
    }
    public Etiqueta( Etiqueta inicial ) {
        tipo = inicial.tipo;
        this.clave = tipo.getClaveFin();
        this.dirMem = null;
    }
    public Etiqueta( EtiqType tipo ) {this( tipo, null );}
    public Etiqueta( EtiqType tipo, DirMem direccion ) {
        this.tipo = tipo;
        this.clave = tipo.getClaveIn();
        this.dirMem = direccion;
    }

    //GET
    public String getClave() {
        return clave;
    }
    public DirMem getDirMem() {
        return dirMem;
    }

    //SET
    public void setClave( String clave ) {this.clave = clave;}
    public void setDirMem( DirMem dirMem ) {
        this.dirMem = dirMem;
    }

    //REPRESENTACION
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
