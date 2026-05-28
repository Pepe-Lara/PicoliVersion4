package modelo;

import static modelo.TipoPago.Anciano;
import static modelo.TipoPago.Menor;
import static modelo.TipoPago.Parado;
import static modelo.TipoPago.Trabajador;

import java.io.Serializable;
import java.util.AbstractCollection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;

public class Estado implements Serializable {
	private static final long serialVersionUID = 1L;
	private double capital = 0;
	private double cantidadProducidaPorTrabajador;
	
	private final double edadJubilacion = 65;
	private final double edadMadurez = 18;
	
	private Sector<Menor> menores;
	private Sector<Adulto> trabajadores;
	private Sector<Adulto> parados;
	private Sector<Ser> ancianos;
	
	private double totalDemandado = 0;
	private int defuncionesUltimoPeriodo = 0;
	
	private final Deque<Integer> historialZ = new ArrayDeque<>();
	private static final int VentanaABZ = 5;
	public Estado() {
		menores = new SectorNoPrioritario<Menor>(Menor);
		trabajadores = new SectorPrioritario<Adulto>(Trabajador);
		ancianos = new SectorNoPrioritario<Ser>(Anciano);
		parados = new SectorPrioritarioParados(Parado);
	}
	
	public void abrirPeriodo(double porcentajeIncrementoDemanda) {
		double produccionActual = trabajadores.size() * cantidadProducidaPorTrabajador;
		double produccionObjetivo = produccionActual * (1 + porcentajeIncrementoDemanda);
		double deltaProduccion = produccionObjetivo - produccionActual;
		
		int Z = (cantidadProducidaPorTrabajador > 0)
				? (int) Math.round(deltaProduccion / cantidadProducidaPorTrabajador)
				: 0;
		
		totalDemandado = produccionObjetivo;
		
		for (Adulto a : trabajadores.getMiembros()) a.incrementarPeriodosEnEstado();
		for (Adulto a : parados.getMiembros())		a.incrementarPeriodosEnEstado();
		
		if (Z > 0) {
			int aContratar = Math.min(Z, parados.size());
			for (int i = 0; i < aContratar; i++) {
				Adulto nuevo = parados.getFirst();
				if (nuevo == null) break;
				nuevo.setPeriodosEnEstado(0);
				nuevo.setEmpleado(true);
				trabajadores.getMiembros().add(nuevo);
			}
		} else if (Z < 0) {
			int aDespedir = Math.min(-Z, trabajadores.size());
			for (int i = 0; i < aDespedir; i++) {
				Adulto despedido = trabajadores.getFirst();
				if (despedido == null) break;
				despedido.setPeriodosEnEstado(0);
				despedido.setEmpleado(false);
				parados.getMiembros().add(despedido);
			}
		}
		
		historialZ.addLast(Z);
		if (historialZ.size() > VentanaABZ) {
			historialZ.pollFirst();
		}
		
		double ABZ = historialZ.stream().mapToInt(Integer::intValue).average().orElse(0.0);
		
		int nacimientos = (int) Math.max(0, Math.round(defuncionesUltimoPeriodo - ABZ));
	
		for (int i = 0; i < nacimientos; i++) {
			menores.getMiembros().add(
				new Menor(TipoPago.Menor.getNecesidadVital(), TipoPago.Menor.getNecesidadVital())
			);
		}
	}
	
	public void cerrarPeriodo() {
		double totalProducido = trabajadores.size() * cantidadProducidaPorTrabajador;
		this.capital += totalProducido;
		
		pagar(menores, ancianos, trabajadores, parados);
		
		ArrayList<Ser> poblacion = new ArrayList<>();
		poblacion.addAll(menores.getMiembros());
		poblacion.addAll(trabajadores.getMiembros());
		poblacion.addAll(parados.getMiembros());
		poblacion.addAll(ancianos.getMiembros());
		envejecer(poblacion);
		
		jubilar(parados.getMiembros(), trabajadores.getMiembros());
		
		defuncionesUltimoPeriodo = enterrar(
				menores.getMiembros(),
				parados.getMiembros(),
				trabajadores.getMiembros(),
				ancianos.getMiembros());
	}

	@SafeVarargs
	private void pagar(Sector<? extends Ser>... sector) {
		double deficit = 0;
		for (Sector<? extends Ser> poblacion : sector) {
			double presupuestoMaximo = poblacion.getTotalPago();
			deficit = capital - presupuestoMaximo;
			double pagoReal = poblacion.pago(deficit);
			capital -= pagoReal;
			deficit += presupuestoMaximo - pagoReal;
		}
		capital += deficit;
	}
	
	@SafeVarargs
	private int enterrar(AbstractCollection<? extends Ser>... listas) {
		int defunciones = 0;
		for (AbstractCollection<? extends Ser> poblacion : listas) {
			Iterator<? extends Ser> iterator = poblacion.iterator();
			while (iterator.hasNext()) {
				Ser ser = iterator.next();
				if (!ser.isVivo()) {
					iterator.remove();
					defunciones++;
				}
			}
		} return defunciones;
	}
	
	@SafeVarargs
	private void jubilar(AbstractCollection<Adulto>... listas) {
		for (AbstractCollection<Adulto> lista : listas) {
			Iterator<Adulto> iterator = lista.iterator();
			while (iterator.hasNext()) {
				Adulto adulto = iterator.next();
				if (isAnciano(adulto)) {
					this.capital += adulto.entregarAhorros();
					iterator.remove();
					ancianos.getMiembros().add(new Ser(adulto));
				}
			}
		}
	}
	
	private boolean isAnciano(Adulto adulto) {
		return adulto.getEdadActual() >= edadJubilacion;
	}
	
	private void envejecer(ArrayList<? extends Ser> lista) {
		for (Ser ser : lista) {
			ser.envejecer();
		}
	}
	
	public AbstractCollection<Menor> getMenores() {
		return menores.getMiembros();
	}

	public AbstractCollection<Adulto> getTrabajadores() {
		return trabajadores.getMiembros();
	}

	public AbstractCollection<Adulto> getParados() {
		return parados.getMiembros();
	}

	public AbstractCollection<Ser> getAncianos() {
		return ancianos.getMiembros();
	}

	public double getCapital() {
		return capital;
	}

	public void setCapital(double capital) {
		this.capital = capital;
	}

	public double getCantidadProducidaPorTrabajador() {
		return cantidadProducidaPorTrabajador;
	}

	public void setCantidadProducidaPorTrabajador(double cantidadProducidaPorTrabajador) {
		this.cantidadProducidaPorTrabajador = cantidadProducidaPorTrabajador;
	}

	public int getDefuncionesUltimoPeriodo() {
		return defuncionesUltimoPeriodo;
	}
}
