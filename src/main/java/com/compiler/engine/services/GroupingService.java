package com.compiler.engine.services;

import com.compiler.models.ASTNode;
import com.compiler.models.Bloque;
import com.compiler.models.Expresion;
import com.compiler.models.tokensIntermedios.types.EtiqType;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.ExpresionType;
import com.compiler.models.tokensLexicos.types.TokenType;

import java.util.Stack;

/* FORMATO EXPRESIONES:
*  CONDICION / WHILE: OP.LOGICA + BLOQUE
*  FOR: INICIO + CONDICION + INCREMENTO + BLOQUE
*  FUNCION: BLOQUE
*  DECLARACION: ( ARREGLO, VAR ) + ASIGNACION?
*  ASIGNACION: ( VAR + CALCULO, INIT_ARREGLO )
*  CALCULO: OP.ARITMETICA + ACCESO + ACCESO + CALCULO?
*  ACCESO: VAR | ARREGLO | CALCULO
*  ARREGLO: VALOR + ACCESO
*  LLAMADA: FUNCION + ARGUMENTOS?
*  ARGUMENTOS: CALCULO
*  FLUJO: CONTINUE, BREAK, RETURN
* * * */


public class GroupingService {

    private final ProgramService programa;
    private Bloque bloqueRoot, bloqueAct;
    private Expresion expresionAct;
    private ExpresionType expresionTypeAct;
    private Token tokenAct;
    private TokenType tipoAct;
    private Stack<Expresion> expresionesSinContexto;

    public GroupingService( ProgramService programa ) {
        this.programa = programa;
        expresionesSinContexto = new Stack<Expresion>();
        inicializar();
    }

    public void inicializar() {
        expresionAct = null;
        bloqueRoot = bloqueAct = null;
        expresionesSinContexto.clear();
        EtiqType.reiniciar();
    }

    //PRINCIPAL:
    public void evaluarToken(ASTNode nodo) {

            evaluarPuntuacion( nodo );

            switch( nodo.getProdType() ) {

                case FUNCION:
                    evaluarFuncion();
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
                    evaluarCondicion();
                    break;

                case FOR:
                    evaluarCicloFor();
                    break;

                case FOR_INCREMENTO:

                break;

                case WHILE:
                    evaluarCiclo();
                    break;

                case DECLARACION:
                    evaluarDeclaracion();
                    break;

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
                            expresionTypeAct = null;
                            finExpresion();
                        }
                    }
                return;
            }

            switch (tokenAct.getTokenType()){
                case LBRACKET -> {
                    nuevoBloque();
                }
                case LPAREN  -> {
                    expresionesSinContexto.push(expresionAct);
                    nuevaExpresion();
                }
                case RPAREN  -> { //x = ((( 5 * (3+8) ) + 1));
                    Expresion expresion = expresionesSinContexto.pop();
                    expresion.setContexto( expresionTypeAct );
                    finExpresion();
                }
            }

    }

    private void evaluarAccesoArray() {
        expresionTypeAct = ExpresionType.ACCESO_ARREGLO;

    }

    private void evaluarCicloFor() {
        expresionTypeAct = ExpresionType.FOR;

    }

    private void evaluarArgumentos() {


    }

    private void evaluarFlujo() {
    }

    private void evaluarLlamada() {
    }

    private void evaluarInitArray() {

    }

    //PLANTILLAS:
    private void evaluarDeclaracion(){

    }

    private void evaluarAsignacion(){
        nuevaExpresion();
        expresionTypeAct = ExpresionType.ASIGNACION;



    }

    private void evaluarFuncion(){

    }

    private void evaluarCalculo(){

        if( tipoAct.esOperador() ){
            nuevaExpresion();
            //OPERACION LOGICA
                if( tipoAct.esComparador() ){
                    expresionTypeAct = ExpresionType.LOGICA;


                    return;
                }

            //OPERACION ARITMETICA:
            expresionTypeAct = ExpresionType.ARIMETICA;

        }


    }

    private void evaluarCondicion(){

    }

    private void evaluarCiclo(){

    }



//RUTINAS:
    private void agregarToken() {
        expresionAct.addToken( tokenAct );
    }

    private void nuevaExpresion() {
        Expresion nuevaExpresion = new Expresion( expresionTypeAct );
            if ( expresionAct != null )
                expresionAct.setSubExpresion( nuevaExpresion );
        expresionAct = nuevaExpresion;
    }

    private void finExpresion() {
        expresionAct = expresionAct.getExpresionPadre();
    }

    private void guardarBloques(){
        programa.agregarInstrucciones( bloqueRoot );
    }

    private void nuevoBloque(){
        Bloque nuevoBloque = new Bloque();
            if ( bloqueAct != null )
                nuevoBloque.setBloquePadre( bloqueAct );
        bloqueAct = nuevoBloque;
    }

    private void finBloque(){
        bloqueAct = bloqueAct.getBloquePadre();
    }

}
