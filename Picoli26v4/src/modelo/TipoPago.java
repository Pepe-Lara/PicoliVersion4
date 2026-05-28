package modelo;

public enum TipoPago {
	Menor(1,1,.45), Parado(1,1,1), Trabajador(1,2,1), Anciano(.5,1,.3);

	private static final double NecesidadVitalBase = 100;
	private double factorNecesidadVital;
	private double coeficiente;
	private double reduccionMaxima;

	private TipoPago(double factorNecesidadVital, double coeficiente, double reduccionMaxima) {
		this.factorNecesidadVital = factorNecesidadVital;
		this.coeficiente = coeficiente;
		this.reduccionMaxima = reduccionMaxima;
	}

	public double getNecesidadVital() {
		return NecesidadVitalBase*factorNecesidadVital;
	}
	public double getPago() {
		return getNecesidadVital()*coeficiente;
	}
	public double getReduccionMaxima() {
		return reduccionMaxima;
	}
}
