package pruebas;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import modelo.Adulto;
import modelo.Estado;
import modelo.Menor;

class EstadoPeriodosTest {
	
	Estado estado;
	private static double ProducidaPorTrabajador = 100.0;

	@BeforeEach
	void setUp() {
		estado = new Estado();
		estado.setCantidadProducidaPorTrabajador(ProducidaPorTrabajador);
	}
	
	@Test
	void testAbrirPeriodoSinTrabajadoresNoCambiaPlantilla() {
		estado.getParados().add(new Adulto(25, 80, 100, 0, false));
		estado.abrirPeriodo(0.0);
		
		assertEquals(1, estado.getParados().size(), "Parado sigue en paro");
		assertEquals(0, estado.getTrabajadores().size(), "Nadie contratado");
	}
	
	@Test
	void testAbrirPeriodoIncrementoDemandaContrata() {
		estado.getTrabajadores().add(new Adulto(25, 80, 100, 0, true));
		estado.getTrabajadores().add(new Adulto(26, 80, 100, 0, true));
		
		estado.getParados().add(new Adulto(30, 80, 100, 0, false));
		estado.getParados().add(new Adulto(31, 80, 100, 0, false));
		estado.getParados().add(new Adulto(32, 80, 100, 0, false));
		
		estado.abrirPeriodo(0.5);
		
		assertEquals(3, estado.getTrabajadores().size(), "Debe haber 3 trabajadores");
		assertEquals(2, estado.getParados().size(), "Debe haber 2 parados");
	}
	
	@Test
	void testAbrirPeriodoDecrementoDemandaDespide() {
		for (int contador = 0; contador < 4; contador++) 
			estado.getTrabajadores().add(new Adulto(25 + contador, 80, 100, 0, true));
		
		estado.abrirPeriodo(-0.5);
		
		assertEquals(2, estado.getTrabajadores().size(), "Deben quedar 2 trabajadores");
		assertEquals(2, estado.getParados().size(), "Deben haber 2 nuevos parados");
	}
	
	@Test
	void testAbrirPeriodoContrataPrimeroPorAntiguedad() {
		Adulto adultoMasAntiguo = new Adulto(30, 80, 100, 0, false);
		adultoMasAntiguo.setPeriodosEnEstado(5);
		
		Adulto adultoMenosAntiguo = new Adulto(31, 80, 100, 0, false);
		adultoMenosAntiguo.setPeriodosEnEstado(1);
		
		estado.getParados().add(adultoMasAntiguo);
		estado.getParados().add(adultoMenosAntiguo);
		
		estado.getTrabajadores().add(new Adulto(25, 80, 100, 0, true));
		estado.abrirPeriodo(0.5);
		
		assertTrue(adultoMasAntiguo.isEmpleado(), "El más antiguo debe estar empleado");
		assertTrue(adultoMenosAntiguo.isEmpleado() == false, "El menos antiguo sigue parado");
		assertEquals(0, adultoMasAntiguo.getPeriodosEnEstado(), "Contador reseteado al contratar");
	}
	
	@Test
	void testAbrirPeriodoDespidePrimeroPorAntiguedad() {
		Adulto adultoMasAntiguo = new Adulto(30, 80, 100, 0, true);
		adultoMasAntiguo.setPeriodosEnEstado(10);
		
		Adulto adultoMenosAntiguo = new Adulto(31, 80, 100, 0, true);
		adultoMenosAntiguo.setPeriodosEnEstado(2);
		
		estado.getTrabajadores().add(adultoMasAntiguo);
		estado.getTrabajadores().add(adultoMenosAntiguo);
		
		estado.abrirPeriodo(-0.5);
		
		assertTrue(!adultoMasAntiguo.isEmpleado(), "El más antiguo debe ser despedido");
		assertTrue(adultoMenosAntiguo.isEmpleado(), "El menos antiguo sigue empleado");
		assertEquals(0, adultoMasAntiguo.getPeriodosEnEstado(), "Contador reseteado al despedir");
	}
	
	@Test
	void testAbrirPeriodoSinCambiosIncrementaAntiguedad() {
		Adulto trabajador = new Adulto(25, 80, 100, 0, true);
		Adulto parado = new Adulto(26, 80, 100, 0, false);
		trabajador.setPeriodosEnEstado(3);
		parado.setPeriodosEnEstado(7);
		
		estado.getTrabajadores().add(trabajador);
		estado.getParados().add(parado);
		
		estado.abrirPeriodo(0.0);
		
		assertEquals(4, trabajador.getPeriodosEnEstado(), "El trabajador acumula +1");
		assertEquals(8, parado.getPeriodosEnEstado(), "El parado acumula +1");
	}
	
	@Test
	void testAbrirPeriodoSinDefuncionesNoHayNacimientos() {
		estado.abrirPeriodo(0.0);
		assertEquals(0, estado.getMenores().size(), "Sin defunciones no hay nacimientos");
	}
	
	@Test
	void testAbrirPeriodoDefuncionesGeneranNacimientos() {
		Adulto moribundo = new Adulto(80, 79, 100, 0, false);
		estado.getParados().add(moribundo);
		
		estado.cerrarPeriodo();
		
		int menoresAntes = estado.getMenores().size();
		
		estado.abrirPeriodo(0.0);
		
		assertEquals(menoresAntes + 1, estado.getMenores().size(), "Debe nacer 1 menor por cada defunción");
	}
	
	@Test
	void testAbrirPeriodoABZSuavizaNacimientosEnRecesion() {
		for (int contador = 0; contador < 10; contador++)
			estado.getTrabajadores().add(new Adulto(25 + contador, 80, 100, 0, true));
		
		Adulto moribundo = new Adulto(80, 79, 100, 0, false);
		estado.getParados().add(moribundo);
		estado.cerrarPeriodo();
		
		int menoresAntes = estado.getMenores().size();
		estado.abrirPeriodo(-0.5);
		
		assertTrue(estado.getMenores().size() >= menoresAntes, "Los nacimientos nunca deben ser negativos");
	}
	
	@Test
	void testCerrarPeriodoTrabajadoresProducenCapital() {
		estado.getTrabajadores().add(new Adulto(25, 80, 100, 0, true));
		estado.getTrabajadores().add(new Adulto(26, 80, 100, 0, true));
		estado.setCapital(400);
		
		estado.cerrarPeriodo();
		
		assertTrue(estado.getCapital() >= 0, "El capital no debe ser negativo tras la producción");
	}
	
	@Test
	void testCerrarPeriodoTodosEnvejecen() {
		Adulto trabajador = new Adulto(25, 80, 100, 0, true);
		Adulto parado = new Adulto(30, 80, 100, 0, false);
		Menor menor = new Menor(80, 100);
		
		estado.getTrabajadores().add(trabajador);
		estado.getParados().add(parado);
		estado.getMenores().add(menor);
		
		estado.cerrarPeriodo();
		
		assertEquals(26, trabajador.getEdadActual(), "El trabajador envejece");
		assertEquals(31, parado.getEdadActual(), "El parado envejece");
		assertEquals(1, menor.getEdadActual(), "El menor envejece");
	}
	
	@Test
	void testCerrarPeriodoJubilacionTransfiereAhorros() {
		Adulto aJubilar = new Adulto(64, 90, 100, 500, true);
		estado.getTrabajadores().add(aJubilar);
		estado.setCapital(10000);
		
		estado.cerrarPeriodo();
		
		assertEquals(1, estado.getAncianos().size(), "Debe haber un anciano");
		assertEquals(0, estado.getTrabajadores().size(), "El jubilado sale de trabajadores");
		assertEquals(0, aJubilar.getAhorros(), "Ahorros transferidos al Estado");
	}
	
	@Test
	void testCerrarPeriodoEnterrarCuentaDefunciones() {
		Adulto moribundo = new Adulto(80, 79, 100, 0, false);
		estado.getParados().add(moribundo);
		
		estado.cerrarPeriodo();
		
		assertEquals(0, estado.getParados().size(), "Muerto eliminado de parados");
		assertEquals(1, estado.getDefuncionesUltimoPeriodo(), "Debe contabilizar una función");
	}
	
	@Test
	void testNacimientosCeroSinDefuncionesNiMovimientoZ() {
		estado.abrirPeriodo(0.0);
		assertEquals(0, estado.getMenores().size(),
				"Sin defunciones y sin movimiento Z, no deben nacer menores");
	}
	
	@Test
	void testNacimientosIgualesADefuncionesConZCero() {
		estado.getParados().add(new Adulto(80, 79, 100, 0, false));
		estado.getParados().add(new Adulto(81, 79, 100, 0, false));
		estado.cerrarPeriodo();
		
		estado.abrirPeriodo(0.0);
		assertEquals(2, estado.getMenores().size(),
				"Deben nacer exactamente 2 menores (uno por cada defunción)");
	}
	
	@Test
	void testNacimientosExactosConHistorialZEnCero() {
		for (int i = 0; i < 5; i++) {
			estado.abrirPeriodo(0.0);
			estado.cerrarPeriodo();
		}
		
		estado.getParados().add(new Adulto(80, 79, 100, 0, false));
		estado.getParados().add(new Adulto(81, 79, 100, 0, false));
		estado.getParados().add(new Adulto(82, 79, 100, 0, false));
		estado.cerrarPeriodo();
		
		estado.abrirPeriodo(0.0);
		assertEquals(3, estado.getMenores().size(),
				"Con historial Z=0 y 3 defunciones deben nacer exactamente 3 menores");
	}
	
	@Test
	void testNacimientosEnRecesionConABZNegativo() {
		for (int i = 0; i < 4; i++) {
			estado.abrirPeriodo(-0.5);
			estado.cerrarPeriodo();
		}
		
		estado.getTrabajadores().add(new Adulto(25, 80, 100, 0, true));
		estado.getTrabajadores().add(new Adulto(26, 80, 100, 0, true));
		estado.getTrabajadores().add(new Adulto(27, 80, 100, 0, true));
		estado.getTrabajadores().add(new Adulto(28, 80, 100, 0, true));
		
		estado.abrirPeriodo(-0.5);
		estado.cerrarPeriodo();
		
		estado.getTrabajadores().clear();
		estado.getParados().clear();
		estado.getMenores().clear();
		
		estado.getParados().add(new Adulto(80, 79, 100, 0, false));
		estado.getParados().add(new Adulto(81, 79, 100, 0, false));
		estado.cerrarPeriodo();
		
		estado.abrirPeriodo(0.0);
		assertEquals(2, estado.getMenores().size(),
				"Con ABZ igual a -0.4 y una defunción deben nacer exactamente 2 menores");
	}
	
	@Test
	void testNacimientosCasoBaseUnaDefuncion() {
		estado.getParados().add(new Adulto(80, 79, 100, 0, false));
		estado.cerrarPeriodo();
		
		estado.abrirPeriodo(0.0);
		assertEquals(1, estado.getMenores().size(),
				"Una defunción con Z igual a 0 debe producir exactamente un nacimiento");
	}
	
	@Test
	void testCicloCompletoAbrirCerrarAbrir() {
		for (int contador = 0; contador < 4; contador++)
			estado.getTrabajadores().add(new Adulto(25 + contador, 80, 100, 0, true));
		for (int contador = 0; contador < 2; contador++)
			estado.getParados().add(new Adulto(35 + contador, 80, 100, 0, false));
		estado.setCapital(10000);
		
		estado.abrirPeriodo(0.25);
		assertEquals(5, estado.getTrabajadores().size(), "Traas abrir: hay 5 trabajadores");
		assertEquals(1, estado.getParados().size(), "Tras abrir: hay 1 parado");
		
		estado.cerrarPeriodo();
		
		assertTrue(estado.getCapital() >= 0, "Capital no negativo tras cerrar");
		
		estado.abrirPeriodo(0.0);
		assertEquals(5, estado.getTrabajadores().size(), "La plantilla es estable en segundo periodo");
	}
}
