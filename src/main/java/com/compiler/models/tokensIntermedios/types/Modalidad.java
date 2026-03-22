package com.compiler.models.tokensIntermedios.types;

import com.compiler.models.tokensIntermedios.bin.BinLine;

/**
 * Modalidades de direccionamiento con costo: costoBase + costoPorByte * bytes
 */
public enum Modalidad {

    // Registro: acceso directo a registro
    REG( null, 0, 0),

    // Registro-Registro: operación entre registros
    REG_REG( 0x00,1, 0),

    // Registro-Inmediato: operación registro con inmediato
    REG_INM( 0x01, 1 , 1 ),

    // Memoria: acceso a dirección de memoria
    MEM(0x02,3, 2),

    // Memoria-Registro: registro contiene dirección de memoria
    MEM_REG(0x03, 2, 2);

    private final Byte opCode;
    private final byte costoBase;
    private final byte costoPorByte;

    Modalidad( Integer opCode, int costoBase, int costoPorByte) {
        this.opCode = (byte) opCode.intValue();
        this.costoBase = (byte) costoBase;
        this.costoPorByte = (byte) costoPorByte;
    }

    public byte getCostoBase() {
        return costoBase;
    }

    public byte getCostoPorByte() {
        return costoPorByte;
    }

    /**
     * Calcula el costo total según la fórmula: costoBase + costoPorByte * bytes
     */
    public int calcularCosto(int bytes) {
        return costoBase + (costoPorByte * Math.max(1, bytes));
    }

    // Aliases para compatibilidad
    public byte getTam() {
        return costoBase;
    }

    public byte getExtraCosto() {
        return costoPorByte;
    }

    public String toBinary() {
        return Integer.toBinaryString(opCode & 0xFF);
    }

    public String toHex() {
        return null;
    }

}