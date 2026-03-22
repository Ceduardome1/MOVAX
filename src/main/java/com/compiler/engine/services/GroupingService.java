package com.compiler.engine.services;

import com.compiler.models.ASTNode;
import com.compiler.models.Bloque;
import com.compiler.models.Expresion;
import com.compiler.models.tokensLexicos.Token;
import com.compiler.models.tokensLexicos.types.ExpresionType;

public class GroupingService {

    private final ProgramService programa;
    private Bloque bloqueRoot, bloqueAct;
    private Expresion expresionAct;

    public GroupingService( ProgramService programa ) {
        this.programa = programa;
        expresionAct = null;
        bloqueRoot = bloqueAct = null;
    }

    //PRINCIPAL:
    public void evaluarToken(ASTNode nodo) {

        ExpresionType expresionTypeAct;

            switch( nodo.getProdType() ) {

                case FUNCION:
                    evaluarFuncion();
                    break;

                case BLOQUE:
                    nuevoBloque();
                    break;

                case CALCULO:
                    evaluarOperacion();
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

    private void evaluarAccesoArray() {
    }

    private void evaluarCicloFor() {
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

    }

    private void evaluarFuncion(){

    }

    private void evaluarOperacion(){

    }

    private void evaluarCondicion(){

    }

    private void evaluarCiclo(){

    }



//RUTINAS:
    private void agregarToken( Token token ) {
        expresionAct.addToken( token );
    }

    private void nuevaExpresion( ExpresionType tipo ) {
        Expresion nuevaExpresion = new Expresion( tipo );
            if ( expresionAct != null )
                expresionAct.setExpresionAnidada( nuevaExpresion );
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
