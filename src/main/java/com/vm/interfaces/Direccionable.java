package com.vm.interfaces;
import com.vm.logic.code.DirMem;

public abstract class Direccionable implements Operable {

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