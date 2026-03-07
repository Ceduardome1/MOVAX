package com.core.dsa;
public class Grafo< Clave extends Comparable<Clave> > {
	private Lista< Clave, Nodo > lugares;
	private Nodo inicio;
	
		public Grafo() {
			this.inicio=null;
			lugares = new Lista<Clave,Nodo>();
		}
		public Nodo getInicio() {return inicio;}
		
		
		public Pila< Pila<Destino> > Djikstra( Clave idIn, Clave idFin ){
				if( inicio==null ) return null;
				if( idIn.equals(idFin) ) return null;
			Nodo inRuta, finRuta;
				inRuta = lugares.BuscaDato( idIn );
					if(inRuta==null) return null;
				finRuta = lugares.BuscaDato( idFin );
					if(finRuta==null) return null;
		
			Lista< Clave, Ancestro > visitados = new Lista< Clave, Ancestro >();
			Lista< Integer,Ancestro > costosAcum = new Lista< Integer,Ancestro >();
			Lista< Integer,Ancestro > ancestrosFinales = new Lista< Integer,Ancestro >();
			costosAcum.setElementosRepetidos(true);
			ancestrosFinales.setElementosRepetidos(true);
			
			Lista< Integer,Ancestro >.Nodo nodoLista, nodoListaAux;
			Lista< Clave, Destino >.Nodo adyacentes;
			Nodo act=inRuta, sig; Integer costoAcum=0,costo;
			Ancestro ancestro = new Ancestro( act, null, 0 );
			costosAcum.Mete( 0, ancestro );
				do {
					nodoLista = costosAcum.SacaNodoInicio(); //<-COSTO OPTIMO ACT.
					costoAcum = nodoLista.getClave();
					ancestro = nodoLista.getDato();
					act = ancestro.getAct();
					visitados.Mete( act.getClave(), ancestro ); //<-COSTO DEFINITIVO
					adyacentes = act.getDestinos().getInicio();
				//USA LISTA PARA TENER EL MENOR AL INICIO
						while(adyacentes!=null) {
							costo= costoAcum + adyacentes.getDato().getCosto();
							sig = adyacentes.getDato().getDestino();
								
								if( sig == finRuta ) 
									GuardaAncestro( ancestrosFinales, sig, act, costo );
								
								if( MejoraCosto( costosAcum, sig, costo) )
									GuardaAncestro( costosAcum, sig, act, costo );
						
							adyacentes=adyacentes.getSig();
						}	
						
				} while( costosAcum.getInicio()!=null);
			
		//PUEDE HABER MAS DE UNA RUTA OPTIMA.
			Pila< Pila<Destino> > rutasOptimas=new Pila< Pila<Destino> >();
			int nRutasIguales=0;
			nodoListaAux=ancestrosFinales.getInicio();
				if( nodoListaAux==null ) return null; //<-NO HAY RUTA POSIBLE
			nodoLista=nodoListaAux.getSig();
			boolean iguales=true;
				while( iguales && nodoLista!=null ) {
					iguales = nodoListaAux.getClave() == nodoLista.getClave();
						if( iguales ) nRutasIguales++;
						else continue;
					nodoListaAux=nodoLista;
					nodoLista=nodoLista.getSig();
				}
				
		//RECUPERAR RUTAS APARTIR DE LOS ANCESTROS VISITADOS:
				for(int i=0; i<=nRutasIguales; i++) {
					nodoLista = ancestrosFinales.SacaNodoInicio();
						if(nodoLista==null) return null;
					Pila<Destino> ruta = RecuperaRuta( visitados, nodoLista.getDato() );	
					rutasOptimas.Mete( ruta );
				}
			return rutasOptimas;
		}	
		
	//(LEER CÓMO PREGUNTA)
		private boolean MejoraCosto( Lista< Integer,Ancestro > lista, Nodo act, int costoAct ) {
		//SI ACTUAL TIENE UN MEJOR COSTO LO ELIMINA DE LA LISTA:
			Lista<Integer,Ancestro>.Nodo nodoLista = lista.getInicio(), antNodoLista=null;
			boolean existe=false;
				while( !existe && nodoLista!=null ) {
					Nodo actLista = nodoLista.getDato().getAct();
						if( actLista.clave.equals( act.clave ) ) {
							existe=true;
								if( costoAct < nodoLista.getClave() ) { //MEJORA?
									//ELIMINAR MANUALMENTE EL NODO:
										if( antNodoLista == null ) {
											lista.setInicio(null);
											lista.setFin(null);
										} else antNodoLista.setSig( nodoLista.getSig() );	
									return true;
								}
						}
					antNodoLista = nodoLista;
					nodoLista = nodoLista.getSig();
				}
			return !existe;
		}
		private void GuardaAncestro(Lista< Integer,Ancestro > lista, Nodo act, Nodo ant, int costo) {
			Ancestro ancestro = new Ancestro(act,ant,costo);
			lista.Mete( costo, ancestro );
		}
		private Pila<Destino> RecuperaRuta( Lista< Clave, Ancestro > lista, Ancestro origen ){
		//EN VEZ DE UNA LISTA USARÍA UN ARBOL BIN. PERO NO QUIERO COMPLICARLO
			Lista< Clave, Ancestro > visitados = new Lista< Clave, Ancestro >( lista );
			Pila<Destino> ruta = new Pila<Destino> ();
			Ancestro ancestro = origen;
			Destino destinoAct = new Destino( origen.getAct(), origen.getCosto() );
			ruta.Mete( destinoAct );
			Nodo act=origen.getAnt(); 
				while( act!=null) {
					Clave id = act.getClave();
					ancestro = visitados.SacaDato( id );
					act = ancestro.getAct();
					destinoAct = new Destino( act, ancestro.getCosto() );
					ruta.Mete( destinoAct );
					act = ancestro.getAnt();
				}
			return ruta;
		}
		
		
		public boolean NuevoCamino( Clave idIn, Clave idFin, int costo ) {
				if( costo < 1 ) return false;
				if( idIn.equals(idFin) ) return false;
				
			Nodo in =( this.inicio == null )? in=PrimerCamino( idIn )
				: lugares.BuscaDato( idIn );
			
			Nodo fin = lugares.BuscaDato( idFin );
			
				if( in == null ) return false; //in = NuevoLugar(idIn);
				
				if( fin == null) fin = NuevoLugar(idFin);

			Lista<Clave, Destino> destinosIn = in.getDestinos();
			Destino nuevoDestino = new Destino( fin, costo );
		//NO PERMITE REPETIDOS.
			return destinosIn.Mete( idFin, nuevoDestino );
		}
		private Nodo PrimerCamino( Clave id ) {
			Nodo primerSitio = NuevoLugar( id );
			this.inicio = primerSitio;
			return primerSitio;
		}
		private Nodo NuevoLugar( Clave id ) {
			Nodo nuevoLugar = new Nodo( id );
			lugares.Mete( id, nuevoLugar );
			return nuevoLugar;
		}
		
		public String toString() {
			String salida="Caminos del grafo:\n";
				if( inicio==null )salida+="El grafo esta vacio.";
			Lista<Clave,Nodo>.Nodo nodoLista = lugares.getInicio();
				while( nodoLista!=null ) {
					salida+="NODO ["+nodoLista.getDato()+"]:\n";
					Lista<Clave,Destino>vecinos = nodoLista.getDato().getDestinos();
					salida+=vecinos+"\n";
					nodoLista=nodoLista.getSig();
				}
			return salida;
		}
		
//NODOS DEL MISMO TIPO DEL GRAFO:
		private class Ancestro {
			private final Nodo act;
			private final Nodo ant;
			private final int costo;
			public Ancestro(Nodo act, Nodo ant, int costo) {this.act=act; this.ant=ant; this.costo=costo;}
			public Nodo getAct() {return act;}
			public Nodo getAnt() {return ant;};	
			public int getCosto() {return costo;};	
		}
		
		public class Destino {
			private final int costo;
			private final Nodo destino;
				public Destino( Nodo nodo, int costo) { 
					this.costo = costo;
					this.destino = nodo;
				}
				public int getCosto() {return costo;}
				public Nodo getDestino() {return destino;}
				public String toString() {return "-> [ "+destino+" : " + costo+" ]";}
		}
		
		public class Nodo {
			private final Clave clave; 
			private final Lista<Clave, Destino> caminos;
			
				public Nodo(Clave clave) {
					this.clave=clave;
					caminos=new Lista<Clave, Destino>();
				}

				public Clave getClave() {return clave;}
				public Lista<Clave,Destino> getDestinos() {return caminos;}
				public String toString() {return (String) clave;}
		}
}