package pruebas;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import modelo.Adulto;
import modelo.Estado;
import modelo.EstadoPersistencia;
import modelo.Menor;

class EstadoPersistenciaTest {
	
	private static final String ArchivoTest = "estadoTest.dat";
	private Estado estado;

	@BeforeEach
	void setUp() {
		estado = new Estado();
		estado.setCantidadProducidaPorTrabajador(100.0);
	}
	
	@AfterEach
	void tearDown() {
		new File(ArchivoTest).delete();
	}
	
	@Test
	void testGuardarCreaArchivo() throws IOException {
		EstadoPersistencia.guardar(estado, ArchivoTest);
		assertTrue(new File(ArchivoTest).exists(), "El archivo de persistencia debe existir en el disco.");
	}
	
	@Test
	void testGuardarYCargarEstadoVacio() throws IOException, ClassNotFoundException {
		EstadoPersistencia.guardar(estado, ArchivoTest);
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		
		assertNotNull(recuperado, "El estado recuperado no debe ser null");
		assertEquals(0, recuperado.getTrabajadores().size(), "Sin trabajadores");
		assertEquals(0, recuperado.getParados().size(), "Sin parados");
		assertEquals(0, recuperado.getMenores().size(), "Sin menores");
		assertEquals(0, recuperado.getAncianos().size(), "Sin ancianos");
	}
	
	@Test
	void testPersistenciaCapital() throws IOException, ClassNotFoundException {
		estado.setCapital(12345.67);
		EstadoPersistencia.guardar(estado, ArchivoTest);
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		
		assertEquals(12345.67, recuperado.getCapital(), 0.001, "El capital debe conservarse");
	}
	
	@Test
	void testPersistenciaPoblacion() throws IOException, ClassNotFoundException {
		estado.getTrabajadores().add(new Adulto(30, 80, 100, 500, true));
		estado.getTrabajadores().add(new Adulto(35, 80, 100, 200, true));
		estado.getParados().add(new Adulto(40, 80, 100, 0, false));
		estado.getMenores().add(new Menor(80, 100));
		
		EstadoPersistencia.guardar(estado, ArchivoTest);
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		
		assertEquals(2, recuperado.getTrabajadores().size(), "Deben recuperarse 2 trabajadores");
		assertEquals(1, recuperado.getParados().size(), "Debe recuperarse 1 parado");
		assertEquals(1, recuperado.getMenores().size(), "Debe recuperarse 1 menor");
	}
	
	@Test
	void testPersistenciaAtributosSer() throws IOException, ClassNotFoundException {
		Adulto trabajador = new Adulto(42, 85, 100, 750.0, true);
		trabajador.setPeriodosEnEstado(7);
		estado.getTrabajadores().add(trabajador);
		
		EstadoPersistencia.guardar(estado, ArchivoTest);
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		
		Adulto recuperadoTrab = (Adulto) recuperado.getTrabajadores().toArray()[0];
		assertEquals(42, recuperadoTrab.getEdadActual(), "Edad conservada");
		assertEquals(85, recuperadoTrab.getEsperanzaVida(), 0.001, "Esperanza de vida conservada");
		assertEquals(750.0, recuperadoTrab.getAhorros(), 0.001, "Ahorros conservados");
		assertEquals(7, recuperadoTrab.getPeriodosEnEstado(), "Períodos en estado conservados");
		assertTrue(recuperadoTrab.isEmpleado(), "Estado de empleado conservado");
	}
	
	@Test
	void testPersistenciaHistorialABZ() throws IOException, ClassNotFoundException {
		for (int i = 0; i < 10; i++ ) {
			estado.getTrabajadores().add(new Adulto(25 + i, 80, 100, 0, true));
		}
		for (int i = 0; i < 3; i++) {
			estado.abrirPeriodo(-0.2);
			estado.cerrarPeriodo();
		}
		
		EstadoPersistencia.guardar(estado, ArchivoTest);
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		
		estado.getParados().add(new Adulto(80, 79, 100, 0, false));
		recuperado.getParados().add(new Adulto(80, 79, 100, 0, false));
		
		estado.cerrarPeriodo();
		recuperado.cerrarPeriodo();
		
		estado.abrirPeriodo(0.0);
		recuperado.abrirPeriodo(0.0);
		
		assertEquals(
				estado.getMenores().size(),
				recuperado.getMenores().size(),
				"El historial ABZ debe conservarse: los nacimientos deben ser iguales"
		);
	}
	
	@Test
	void testPersistenciaTrasCiclosCompletos() throws IOException, ClassNotFoundException {
		for (int i = 0; i < 5; i++) {
			estado.getTrabajadores().add(new Adulto(25 + i, 80, 100, 0, true));
		}
		estado.getParados().add(new Adulto(35, 80, 100, 0, false));
		estado.setCapital(10000);
		
		for (int i = 0; i < 3; i++) {
			estado.abrirPeriodo(0.1);
			estado.cerrarPeriodo();
		}
		
		EstadoPersistencia.guardar(estado, ArchivoTest);
		
		int trabajadoresAntes = estado.getTrabajadores().size();
		double capitalAntes = estado.getCapital();
		
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		
		assertEquals(trabajadoresAntes, recuperado.getTrabajadores().size(),
				"El número de trabajadores debe coincidir tras reanudar");
		assertEquals(capitalAntes, recuperado.getCapital(), 0.001,
				"El capital debe coincidir tras reanudar");
		
		assertDoesNotThrow(() -> {
			recuperado.abrirPeriodo(0.0);
			recuperado.cerrarPeriodo();
		}, "La simulación debe poder continuar sin errores tras reanudar");
	}
	
	@Test
	void testCargarArchivoInexistenteLanzaExcepcion() {
		assertThrows(IOException.class, () ->
				EstadoPersistencia.cargar("archivoQueNoExisteJamas.dat"),
				"Debe lanzar IOException si el archivo no existe"
			);
	}
	
	@Test
	void testSobrescrituraGuardaUltimoEstado() throws IOException, ClassNotFoundException {
		estado.setCapital(100.0);
		EstadoPersistencia.guardar(estado, ArchivoTest);
		
		estado.setCapital(9999.0);
		EstadoPersistencia.guardar(estado, ArchivoTest);
		
		Estado recuperado = EstadoPersistencia.cargar(ArchivoTest);
		assertEquals(9999.0, recuperado.getCapital(), 0.001,
				"Debe conservarse el último capital guardado");
	}

}
