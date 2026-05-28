package modelo;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class EstadoPersistencia {
	public static void guardar(Estado estado, String rutaArchivo) throws IOException {
		try (FileOutputStream FOS = new FileOutputStream(rutaArchivo);
			 ObjectOutputStream OOS = new ObjectOutputStream(FOS)) {
			OOS.writeObject(estado);
		}
	}
	
	public static Estado cargar(String rutaArchivo) throws IOException, ClassNotFoundException {
		try (FileInputStream FIS = new FileInputStream(rutaArchivo);
			 ObjectInputStream OIS = new ObjectInputStream(FIS)) {
			return (Estado) OIS.readObject();
		}
	}
}
