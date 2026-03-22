package com.compiler.models.tokensIntermedios.types;
/**
 * Nemotecnicos: Instrucciones del ensamblador abstracto basadas en 8086
 * Costo: costoCiclos (base) + Modalidad.calcularCosto(bytes)
 */
public enum Nemotecnicos {

    // ========== MOVIMIENTO DE DATOS ==========
    MOV(0x01, 2),              // Copiar: MOV reg,reg (1) REG_REG
    LEA(0x02, 3),              // Cargar dirección efectiva: LEA reg,mem (3) MEM_REG
    PUSH(0x03, 1),             // Apilar: PUSH reg (1) REG
    POP(0x04, 1),              // Desapilar: POP reg (1) REG

    // ========== OPERACIONES ARITMÉTICAS ==========
    ADD(0x05, 2),              // Sumar: ADD reg,reg (1) REG_REG
    SUB(0x06, 2),              // Restar: SUB reg,reg (1) REG_REG
    INC(0x07, 1),              // Incrementar: INC reg (0) REG
    DEC(0x08, 1),              // Decrementar: DEC reg (0) REG
    MUL(0x09, 5),              // Multiplicar: MUL reg (más costoso)
    DIV(0x0A, 8),              // Dividir: DIV reg (muy costoso)
    NEG(0x0B, 2),              // Negar: NEG reg (1) REG_REG

    // ========== OPERACIONES LÓGICAS ==========
    AND(0x0C, 2),              // AND lógico: AND reg,reg (1) REG_REG
    OR(0x0D, 2),               // OR lógico: OR reg,reg (1) REG_REG
    XOR(0x0E, 2),              // XOR lógico: XOR reg,reg (1) REG_REG
    NOT(0x0F, 1),              // NOT lógico: NOT reg (0) REG

    // ========== DESPLAZAMIENTOS ==========
    SHL(0x10, 2),              // Desplazar izquierda: SHL reg,N (2) REG_INM
    SHR(0x11, 2),              // Desplazar derecha: SHR reg,N (2) REG_INM
    ROL(0x12, 2),              // Rotar izquierda: ROL reg,N (2) REG_INM
    ROR(0x13, 2),              // Rotar derecha: ROR reg,N (2) REG_INM

    // ========== COMPARACIÓN Y CONDICIONES ==========
    CMP(0x14, 2),              // Comparar: CMP reg,reg (1) REG_REG (modifica flags)
    TEST(0x15, 2),             // Test bit: TEST reg,reg (1) REG_REG (modifica flags)

    // ========== SALTOS INCONDICIONALES ==========
    JMP(0x20, 3),              // Salto incondicional (3) MEM
    CALL(0x21, 4),             // Llamada a subrutina (3 + push) MEM + PUSH
    RET(0x22, 2),              // Retorno de subrutina (1 + pop)

    // ========== SALTOS CONDICIONALES ==========
    JE(0x30, 3),               // Salta si igual (ZF=1)
    JNE(0x31, 3),              // Salta si no igual (ZF=0)
    JL(0x32, 3),               // Salta si menor (SF!=OF)
    JLE(0x33, 3),              // Salta si menor o igual
    JG(0x34, 3),               // Salta si mayor (SF==OF y ZF=0)
    JGE(0x35, 3),              // Salta si mayor o igual
    JZ(0x36, 3),               // Salta si cero (ZF=1)
    JNZ(0x37, 3),              // Salta si no cero (ZF=0)
    JC(0x38, 3),               // Salta si acarreo (CF=1)
    JNC(0x39, 3),              // Salta si no acarreo (CF=0)
    JO(0x3A, 3),               // Salta si desbordamiento (OF=1)
    JNO(0x3B, 3),              // Salta si no desbordamiento (OF=0)
    JS(0x3C, 3),               // Salta si signo (SF=1)
    JNS(0x3D, 3),              // Salta si no signo (SF=0)

    // ========== CICLOS ==========
    LOOP(0x40, 4),             // LOOP: decrementa ECX, salta si ECX!=0
    LOOPE(0x41, 4),            // LOOPE: LOOP si ZF=1
    LOOPNE(0x42, 4),           // LOOPNE: LOOP si ZF=0

    // ========== MISCELÁNEA ==========
    NOP(0x50, 0),              // No operation (0 ciclos)
    HLT(0x51, 1),              // Detener ejecución
    CLR(0x52, 0);              // Limpiar registro

    private final byte opCode; //INVENTADO
    private final byte costoCiclos;

    private Nemotecnicos(int opCode, int costoCiclos) {
        this.opCode = (byte) opCode;
        this.costoCiclos = (byte) costoCiclos;
    }

    public byte getOpCode() {
        return opCode;
    }

    public byte getCostoCiclos() {
        return costoCiclos;
    }

    public int calcularCostoTotal(Modalidad modalidad, byte bytesDesplazados, int nOperandos) {
        return costoCiclos + nOperandos * modalidad.calcularCosto(bytesDesplazados);
    }

    public String toBinary() {
        return Integer.toBinaryString(opCode & 0xFF);
    }

    public String toHex() {
        return null;
    }

}

