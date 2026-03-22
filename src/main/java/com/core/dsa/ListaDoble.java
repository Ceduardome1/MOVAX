package com.core.dsa;

import com.compiler.models.Estado;

public class ListaDoble < Dato > {

		private NodoDoble<Dato> inicio;
		private NodoDoble<Dato> fin;	
		private NodoDoble<Dato> posAct;

		public ListaDoble() {
			inicio = fin = null;
			reiniciarRecorrido();
		}

    //MODO PILA:
		public void MeterInicio( Dato dato ) {
			NodoDoble<Dato> nuevo = new NodoDoble<Dato>( dato );
			nuevo.setSig( inicio );
				if( inicio != null )
					inicio.setAnt( nuevo );  // <- ESTO LA HACE DOBLE.
				else fin = nuevo;
			inicio = nuevo;
		}
		
		public Dato SacarUltimo() {
				if( inicio==null ) return null;
			NodoDoble< Dato > ant = fin.getAnt(), act = fin; // <- ME AHORRO UN CICLO.
					if( ant == null ) {
						inicio = null;
						fin = null;
					} else ant.setSig( null );
			fin = ant;
			return act.getDato();
		}
		
//MODO COLA:
		public void MeterFin( Dato dato ) {
			NodoDoble<Dato> nuevo = new NodoDoble<Dato>( dato );
				if( inicio == null ) inicio = nuevo;
				else fin.setSig( nuevo );
			nuevo.setAnt( fin ); // <-ESTO LA HACE DOBLE
			fin = nuevo;	
		}
		public Dato SacarPrimero() {
				if( inicio==null ) return null;
				if( inicio == fin ) fin = null;
			NodoDoble<Dato> aux = inicio;
			inicio = aux.getSig();
			return aux.getDato();	
		}
		
//GET/SET:
		public Dato Frente() {
				if( inicio==null ) return null;
			return inicio.getDato();
		}

		public Dato Fin() {
				if( fin==null ) return null;
			return fin.getDato();
		}
		
		public boolean estaVacia() {
			return inicio==null;
		}
		
	//NOS PERMITEN MANIPULAR LA LISTA DESDE FUERA:
		public NodoDoble<Dato> getInicio(){ return inicio; };
		public NodoDoble<Dato> getFin(){ return fin; };
		
	//MOSTRAR:
		public String toString() {
			String salida="Contenido de la lista:\n";
				if( inicio == null ) return salida + "La lista esta vacia";
			NodoDoble<Dato> act = inicio;
				for( int i=0; act != null; i++ ) {
					salida+="["+i+"]: ";
					salida += act.toString();
					salida+="\n";
					act = act.getSig();
				}
			return salida;
		}

		public void Vacia() {
			inicio = fin = null;
		}

		public Dato BuscaPosicion(int posAleat) {
			NodoDoble<Dato> act = inicio;
				for( int i=0; act!=null && i<posAleat; i++ ) act=act.getSig();
			return act.getDato();
		}


		//RECORRIDO:
	public void reiniciarRecorrido() {
		posAct = inicio;
	}

	public Dato avanzarRecorrido() {
			if (posAct == null) return null;
		Dato dato = posAct.getDato();
		posAct = posAct.getSig();
		return dato;
	}

	public Dato retrocederRecorrido() {
			if (posAct == null) return null;
		Dato dato = posAct.getDato();
		posAct = posAct.getAnt();
		return dato;
	}

    public void limpiar() {
			inicio = fin = null;
			reiniciarRecorrido();
    }
}
