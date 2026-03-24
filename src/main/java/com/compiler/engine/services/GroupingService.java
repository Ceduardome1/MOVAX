package com.compiler.engine.services;

import com.interaction.graficable.ASTNode;
import com.interaction.graficable.Bloque;
import com.compiler.models.traduccion.Expresion;
import com.vm.logic.code.Etiqueta;
import com.vm.logic.code.types.EtiqType;
import com.compiler.models.tokensLexicos.Token;
import com.interaction.contextual.ExpresionContext;
import com.compiler.models.tokensLexicos.types.TokenType;
import com.compiler.models.traduccion.Instruccion;
import com.compiler.models.traduccion.Operacion;

import java.util.HashMap;
import java.util.Stack;

/* FORMATO DE EJECUCION DE OPERACIONES:
*  IF / WHILE: OP.LOGICA + BLOQUE
*  FOR: (CALCULO, ASIGNACION, DEC )? + CONDICION + BLOQUE + INCREMENTO_FOR
*  DECLARACION: ASIGNACION? + ID
*  ASIGNACION: ( CALCULO + VAR )
*  INIT_ARREGLO: ID, ARGUMENTOS
*  ARGUMENTOS: ACCESO + ACCESO?
*  ACCESO: VAR, ARREGLO, CALCULO
*  CALCULO: COSTANTE, ( OP.ARITMETICA + ACCESO + ACCESO + CALCULO? )
*  ARREGLO: CALCULO + ID
*  LLAMADA: ID + ARGUMENTOS?
*  FLUJO: CONTINUE, BREAK, RETURN
* * * */

/*
EJEMPLO EJECUCION OPERACIONES:

TABLA SIMBOLOS:
* MAIN -> BLOQUE:
    DECLARACION, ASIGNACION
        IF -> BLOQUE: LLAMADA, ASIGNACION
    LLAMADA, ASIGNACION,
        BLOQUE:
            FOR -> BLOQUE: ASIGNACION, LLAMADA, ASIGNACION
                IF -> BLOQUE: ASIGNACION, LLAMADA

* PROC1 -> BLOQUE: ...
* PROC2 -> BLOQUE: ...
*/



public class GroupingService {

    private final ProgramService programa;
    private Bloque bloqueAct;
    private ExpresionContext contextBloque;
    private EtiqType etiqContext;

    private Operacion operacionAct;
    private ExpresionContext contextOperacion;

    private Instruccion expresionAct;
    private ExpresionContext contextoExpresion;

    private Token tokenAct;
    private TokenType tipoAct;

    private Stack<Expresion> expresionesSinContexto;
    private HashMap< ExpresionContext, Instruccion >
            instrucciones;

    public GroupingService( ProgramService programa ) {
        this.programa = programa;
        instrucciones = new HashMap<>();
        expresionesSinContexto = new Stack<>();
        inicializar();
    }

    public void inicializar() {
        EtiqType.reiniciar();
    }

    //RUTINAS:
    private void nuevoBloque(){
        Bloque nuevo = new Bloque( new Etiqueta( etiqContext ), contextBloque );
            if( bloqueAct != null ){ //ANIDAR
                nuevo.setSuperior( bloqueAct );
                expresionAct = bloqueAct;
                nuevaExpresion( contextBloque );
            }
        bloqueAct = nuevo;
        contextBloque = ExpresionContext.BLOQUE_GENERICO;
        etiqContext = EtiqType.GENERICA;
    }

    private void finBloque() {
        bloqueAct = bloqueAct.getSuperior();
    }

    private void nuevaOperacion( ExpresionContext context ){
        instrucciones.clear();
        contextoExpresion = null;
        contextOperacion = context;
        operacionAct = new Operacion( context );
    }

    private void anidarOperacion( ExpresionContext context ){
        ordenarExpresiones();
        Operacion operacionAnt = operacionAct;
        nuevaOperacion( context );
        operacionAct.setSuperior( operacionAnt );
        operacionAnt.addInstruccion( operacionAct );
    }

    private void nuevaExpresion( ExpresionContext context ) {
        contextoExpresion = context;
        operacionAct.addInstruccion( expresionAct );
        expresionAct = new Expresion(context);
    }

    private void nuevoToken() { expresionAct.addToken( tokenAct ); }

    //PRINCIPALES:
    public void evaluarToken(ASTNode nodo) {

            evaluarPuntuacion( nodo );

            switch( nodo.getProdType() ) {

                case FUNCION:
                    iniciarFuncion();
                    break;

                case BLOQUE:
                    nuevoBloque();
                    break;

                case CALCULO:
                    evaluarCalculo();
                    break;

                case LLAMADA:
                    evaluarLlamada();
                    break;

                case ARGUMENTO:
                    evaluarArgumentos();
                    break;

                case IF:
                    iniciarCondicion();
                    break;

                case FOR:
                    iniciarFor();
                    break;

                case FOR_INCREMENTO:

                break;

                case WHILE:
                    iniciarWhile();
                    break;

                case DECLARACION:
                    return; //SE PUEDE HACER CON LA TABLA DE SIMBOLOS

                case ASIGNACION: INIT:
                    evaluarAsignacion();
                    break;

                 case INIT_ARRAY:
                     evaluarInitArray();
                    break;

                case RETURN: CONTINUE: BREAK:
                    evaluarFlujo();
                    break;

                case ARRAY_ACCESS:
                    evaluarAccesoArray();
                    break;
            }

    }

    private void evaluarPuntuacion(ASTNode nodo) {
        tokenAct = nodo.getToken();
        tipoAct = tokenAct.getTokenType();
            if( nodo.esTerminal() ){
                    switch (tokenAct.getTokenType()) {
                        case RBRACKET -> {
                            finBloque();
                        }
                        case SEMICOLON -> {
                            nuevaOperacion(contextOperacion);
                        }
                    }
                return;
            }

            switch (tokenAct.getTokenType()){
                case LBRACKET -> {
                    nuevoBloque();
                }
                case LPAREN  -> {
                    nuevaExpresion(ExpresionContext.FOR);
                }
                case RPAREN  -> { //x = ((( 5 * (3+8) ) + 1));
                    Expresion expresion = expresionesSinContexto.pop();
                    expresion.setContexto(contextoExpresion);
                    instrucciones.put(contextoExpresion, expresionAct );
                }
            }

    }

    private void ordenarExpresiones() {

    }

    //CONTEXTO:
     private void evaluarContexto(){

     }

    private void contextoCondicion(){

    }



    //EVALUACION:
    private void iniciarFuncion(){
        etiqContext = EtiqType.FUNC;
        contextBloque = ExpresionContext.PROC;
    }

    private void iniciarWhile(){
        etiqContext = EtiqType.LOOP;
        contextBloque = ExpresionContext.WHILE;
    }

    private void iniciarFor() {
        etiqContext = EtiqType.FOR;
        contextBloque = ExpresionContext.FOR;
    }

    private void iniciarCondicion(){
        etiqContext = EtiqType.COND;
        nuevaOperacion( ExpresionContext.CONDICION );
    }

    private void evaluarAccesoArray() {
        nuevaOperacion( ExpresionContext.ACCESO_ARREGLO );
    }

    private void evaluarLlamada() {

    }

    private void evaluarInitArray() {

    }

    private void evaluarArgumentos() {
        nuevaOperacion(ExpresionContext.ARGUMENTOS);
    }


    private void evaluarFlujo() {
        nuevaExpresion( ExpresionContext.FLUJO );
    }



    //PLANTILLAS:
    private void evaluarDeclaracion(){

    }

    private void evaluarAsignacion(){
        nuevaExpresion(ExpresionContext.FOR);
        contextoExpresion = ExpresionContext.ASIGNACION;



    }

    private void evaluarCalculo(){

        if( tipoAct.esOperador() ){
            nuevaExpresion(ExpresionContext.FOR);
            //OPERACION LOGICA
                if( tipoAct.esComparador() ){
                    contextoExpresion = ExpresionContext.LOGICA;


                    return;
                }

            //OPERACION ARITMETICA:
            contextoExpresion = ExpresionContext.ARIMETICA;

        }


    }
}
