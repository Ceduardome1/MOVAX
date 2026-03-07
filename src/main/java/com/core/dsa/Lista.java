package com.core.dsa;
public class Lista < Clave extends Comparable<Clave> , Dato > {
	private Nodo inicio, fin;
	private boolean repetidos, ascendente;
	private int tam;
			public Lista() {
				inicio=fin=null;
				ascendente=true;
				repetidos=false;
				tam=0;
			}
			public Lista( Lista<Clave,Dato> lista ) {
				Nodo nodoLista = lista.getInicio();
					while( nodoLista!=null ) {
						PonFin( nodoLista.getClave(), nodoLista.getDato() );
						nodoLista=nodoLista.getSig();
					}
				tam=lista.tam;
				repetidos=lista.repetidos;
				ascendente=lista.ascendente;
			}
			private boolean Comparar( Clave clave1, Clave clave2 ) {
				return (ascendente)? clave1.compareTo(clave2)>0 
					: clave1.compareTo(clave2)<0; 
			}
			
			public boolean Mete( Clave clave, Dato dato ) {
				Nodo sig,ant;
					for(sig=inicio,ant=null; 
						(sig!=null && Comparar( clave, sig.clave ) ); 
							ant=sig,sig=sig.sig);
					if( !repetidos && sig!=null && clave.equals(sig.clave) )
						return false;
					
				Nodo nuevo = new Nodo( clave, dato );
					if(sig!=inicio) {
						ant.sig=nuevo;
					} else inicio=nuevo;
				nuevo.sig=sig;	
					if(nuevo.sig==null) fin = nuevo;
				tam++;
				return true;
			}
			
			public Dato BuscaDato( Clave clave ) {
				Nodo aux = BuscaNodo(clave);
				return (aux==null)? null : aux.getDato();
			}
			public Nodo BuscaNodo( Clave clave ) {
				Nodo nodo=inicio;
					for(; nodo!=null; nodo=nodo.sig)
						if( clave.equals( nodo.clave ) ) return nodo;
				return null;
			}
			
			public Dato SacaDato( Clave clave ) {
				Nodo aux = SacaNodo(clave);
				return (aux==null)? null : aux.getDato();
			}
			public Nodo SacaNodo( Clave clave ) {
				Nodo nodo=inicio, ant=null;
					for(; nodo!=null; ant=nodo, nodo=nodo.sig)
						if( clave.equals( nodo.clave ) ) {
								if(ant!=null) ant.sig = nodo.sig;
								else inicio = null;
								if(fin==nodo) fin=ant;
							return nodo;
						}
				return null;
			}
			
			public boolean Elimina( Clave clave ) {
				Nodo actual=inicio,ant=null;
					for(;!(actual==null || clave.equals( actual.clave ) ); 
						ant=actual, actual=actual.sig); 
					if(actual==null) return false;
					if(ant!=null) ant.sig=actual.sig; 
					if(inicio==actual) inicio=actual.sig;
					if(fin==actual) fin = ant;
				tam--;
				return true;
			}
			
			public Dato SacaDatoInicio() {
				Nodo aux = SacaNodoInicio();
				return (aux==null)? null : aux.getDato();
			}
			public Nodo SacaNodoInicio() {
					if(fin==inicio) fin = null;
				Nodo aux = inicio;
				inicio = inicio.getSig();
				return aux;
			}
			
			public Dato SacaDatoFin() {
				Nodo aux = SacaNodoFin();
				return (aux==null)? null : aux.getDato();
			}
			public Nodo SacaNodoFin() {
					if( fin==null ) return null;
				Nodo actual=inicio,ant=null;
					for(;actual!=fin;
						ant=actual, actual=actual.sig); 
					if(ant!=null) ant.sig = fin.sig;
					else inicio = null;
				Nodo aux = fin;
				fin=ant;
				tam--;
				return aux;
			}
			
			public void PonInicio( Clave clave, Dato dato ) {
				Nodo nuevo = new Nodo( clave, dato );	
					if(inicio!=null) nuevo.sig = inicio;
					else fin = nuevo;
				inicio=nuevo;
				tam++;
			}
			
			public void PonFin( Clave clave, Dato dato ) {
				Nodo nuevo = new Nodo( clave, dato );	
					if(inicio!=null) fin.sig = nuevo;
					else inicio = nuevo;
				fin=nuevo;
				tam++;
			}	
			
			public void QuitaInicio() {
					if(fin==inicio) fin = null;
				inicio = inicio.getSig();
				tam--;
			}
		
			public void QuitaFin() {
					if( fin==null ) return;
				Nodo actual=inicio,ant=null;
					for(;actual!=fin;
						ant=actual, actual=actual.sig); 
					if(ant!=null) ant.sig = fin.sig;
					else inicio = null;
				fin=ant;
				tam--;
			}
		
			public void Vacia() {
				inicio=fin=null;
			}
			
			public void setElementosRepetidos(boolean valor) {
				repetidos = valor;
			}
			public void setAscendente(boolean valor) {
				ascendente = valor;
			}
			public void setInicio(Nodo inicio) {this.inicio = inicio;}
			public void setFin(Nodo fin) {this.fin = fin;}
			public void setSize(int tam) {this.tam=tam;}
			public Nodo getInicio() {return inicio;}
			public Nodo getFin() {return fin;}
			public int getTam() {return tam;}
			public String toString() {
				String salida=""; 
				if( inicio==null ) return salida+"La lista esta vacia.\n";
				Nodo auxNodo=inicio;
					for(int i=0; auxNodo!=null; auxNodo=auxNodo.sig,i++) {
						salida+="["+i+"]: ";
						salida+="[ "+ auxNodo +" ]\n";
					}
			return salida;
			}
			
//NODO DE LISTA:
			public class Nodo {
				private final Clave clave;
				private final Dato dato; 
				private Nodo sig;
					public Nodo(Clave clave, Dato dato) {
						this.clave=clave;
						this.dato=dato;
						this.sig=null;
					}
					public Nodo(Nodo nodo) {
						this.clave=nodo.clave;
						this.dato=nodo.dato;
						this.sig=nodo.sig;
					}

					public void setSig(Nodo sig) {this.sig=sig;}
					public Dato getDato() {return dato;}
					public Nodo getSig() {return sig;}
					public Clave getClave() {return clave;}
					public String toString() {return "ID: "+clave+", Dato: "+dato;}
			}
}