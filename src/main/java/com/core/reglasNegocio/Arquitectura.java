package com.core.reglasNegocio;
//CONFIGURACION DE LOS OPERANDOS EN ENSAMBLADOR.

/**
 * Configuración del hardware.
 * Constantes: valores que no cambian
 * Variables: valores que pueden cambiar en runtime
 */
public class Arquitectura {

    // ========== CONSTANTES (no cambian) ==========
    public static final byte N_SEGMENTOS = 3;
    public static final byte limRegs = 8;

    // ========== VARIABLES (pueden cambiar en runtime) ==========
    private static byte tamDirsBytes = 2;
    private static byte nRegsGen = 4;
    private static byte nRegsIx = 2;
    private static byte regTamBytes = 4;

    // Getters
    public static int getNRegsGen() {
        return nRegsGen;
    }

    public static int getNRegsIx() {
        return nRegsIx;
    }

    public static int getRegTamBytes() {
        return regTamBytes;
    }

    public static byte getTamDirsBytes() { return tamDirsBytes;}

    // Setters
    public static void setNRegsGen(byte value) {
        nRegsGen = value;
    }

    public static void setNRegsIx(byte value) {
        nRegsIx = value;
    }

    public static void setRegTamBytes(byte value) {
        regTamBytes = value;
    }

    // Reiniciar a valores por defecto
    public static void valoresDefault() {
        nRegsGen = 10;
        nRegsIx = 2;
        regTamBytes = 4;
        tamDirsBytes = 2;
    }

}