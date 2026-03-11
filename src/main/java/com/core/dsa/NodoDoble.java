package com.core.dsa;

public class NodoDoble < Dato> {
	private Dato dato;
	private NodoDoble<Dato> sig;
	private NodoDoble<Dato> ant;
	
	public NodoDoble( Dato dato ) {
		this.dato = dato;
		this.sig = null;
		this.ant = null;
	}
	
	public Dato getDato() {
		return dato;
	}
	public void setDato(Dato dato) {
		this.dato = dato;
	}
	public NodoDoble<Dato> getSig() {
		return sig;
	}
	public void setSig( NodoDoble<Dato> sig ) {
		this.sig = sig;
	}	
	public NodoDoble<Dato> getAnt() {
		return ant;
	}
	public void setAnt( NodoDoble<Dato> ant ) {
		this.ant = ant;
	}	

	public String toString() {
		String salida = "Actual: [ "+ dato.toString() +" ].\n";
		salida+="Anterior: [ ";
			if( ant!=null ) salida+= ant.getDato().toString() +" ].\n";
			else salida+="vacio ].\n";
		salida+="Siguiente: [ ";
			if( sig!=null ) salida+= sig.getDato().toString() +" ].\n";
			else salida+="vacio ].\n";	
		return salida;
	}

}
