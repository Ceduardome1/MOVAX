package com.core.dsa;
public class Pila <Dato>{
	//PILA:
	private Nodo inicio;
		public  Pila(Nodo inicio) {this.inicio=inicio;}
		public Pila() {this(null);}

		public void Mete(Dato dato) {
			Nodo nuevo = new Nodo(dato);
			nuevo.sig=this.inicio;
			this.inicio=nuevo;
		}
		
		public Dato Tope() {
				if( inicio==null ) return null;	
			return inicio.dato;
		}
		
		public Dato Saca() {
				if( inicio==null ) return null;
			Dato auxDato=inicio.dato;
			inicio=inicio.sig;	
			return auxDato;
		}
		
		public void BorraTope() {
			if( inicio==null ) return;
			inicio=inicio.sig;
		}
		
		public Nodo getInicio() {
			return inicio;
		}

		public String toString() {
			String salida=""; 
				if( inicio==null ) return salida+"La pila esta vacia.\n";
			Nodo auxNodo=inicio;
				for(int i=0; auxNodo!=null; auxNodo=auxNodo.sig,i++) {
					salida+="["+i+"]: ";
					salida+="[ "+ auxNodo +" ]\n";
				}
			return salida;
		}
		
//NODO:
		public class Nodo {
			private final Dato dato; 
			private Nodo sig;
				public Nodo(Dato dato) {
					this.dato=dato;
					this.sig=null;
				}
			//GET/SET:
				public Dato getDato() {return dato;}
				public Nodo getSig() {return sig;}
				public String toString() {return ""+dato;}
		}
}