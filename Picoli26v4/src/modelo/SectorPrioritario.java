package modelo;

import java.io.Serializable;
import java.util.Comparator;
import java.util.PriorityQueue;

public class SectorPrioritario<T extends Adulto> extends Sector<T> {

	private static final long serialVersionUID = 1L;
	
	private static class ComparadorAntiguedad implements Comparator<Adulto>, Serializable {

		private static final long serialVersionUID = 1L;
		
		@Override
		public int compare(Adulto o1, Adulto o2) {
			return o2.getPeriodosEnEstado() - o1.getPeriodosEnEstado();
		}
	}

	public SectorPrioritario(TipoPago tipo) {
		super(tipo.getNecesidadVital(), tipo.getPago(), tipo.getReduccionMaxima(),
			new PriorityQueue<T>(new ComparadorAntiguedad()));
	}

	@Override
	public T getFirst() {
		return ((PriorityQueue<T>) getMiembros()).poll();
	}

}
