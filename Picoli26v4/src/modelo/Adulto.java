package modelo;

public class Adulto extends Ser implements Comparable<Adulto> {
	private static final long serialVersionUID = 1L;
	private double ahorros;
	private int periodosEnEstado = 0;
	private boolean empleado;

	public Adulto(Menor menor, boolean empleado, double necesidadVital) {
		super(menor.getEdadActual(), menor.getEsperanzaVida(), necesidadVital);
		this.ahorros = 0;
		this.empleado = empleado;
	}

	public Adulto(int edadActual, double esperanzaVida, double necesidadVital, double ahorrosIniciales) {
		super(edadActual, esperanzaVida, necesidadVital);
		this.ahorros = ahorrosIniciales;
		this.empleado = false;
	}

	public Adulto(int edadActual, double esperanzaVida, double necesidadVital, double ahorrosIniciales,
			boolean empleado) {
		super(edadActual, esperanzaVida, necesidadVital);
		this.ahorros = ahorrosIniciales;
		this.empleado = empleado;
	}

	@Override
	public void alimentar(double cantidadEntregada) {
		if (empleado) {
			ahorros += cantidadEntregada - necesidadVital;
		} else {
			double cubiertoPorAhorros = Math.min(ahorros, necesidadVital);
			ahorros -= cubiertoPorAhorros;
			double totalRecibido = cantidadEntregada + cubiertoPorAhorros;
			if (totalRecibido < necesidadVital) {
				double proporcion = totalRecibido / necesidadVital;
				if (proporcion >= 0.30) {
					esperanzaVida -= (1.0 - proporcion);
				} else {
					double proporcionEnTramo = 1.0 - (proporcion / 0.29);
					esperanzaVida -= (1.0 + proporcionEnTramo);
				}
			}
		}
	}

	public double getNecesidad() {
		return necesidadVital - Math.min(ahorros, necesidadVital);
	}

	public double entregarAhorros() {
		double ahorrosEntregados = ahorros;
		this.ahorros = 0;
		return ahorrosEntregados;
	}

	public double getAhorros() {
		return ahorros;
	}

	public int getPeriodosEnEstado() {
		return periodosEnEstado;
	}

	public void setPeriodosEnEstado(int periodosEnEstado) {
		this.periodosEnEstado = periodosEnEstado;
	}

	public void incrementarPeriodosEnEstado() {
		this.periodosEnEstado++;
	}

	public boolean isEmpleado() {
		return empleado;
	}

	public void setEmpleado(boolean empleado) {
		this.empleado = empleado;
	}

	@Override
	public int compareTo(Adulto o) {
		return o.periodosEnEstado - this.periodosEnEstado;
	}
}
