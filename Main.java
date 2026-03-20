import core.DbComponent;
import providers.PostgresProvider;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // 1. Configuración del componente (Datos de conexión)
        DbComponent<PostgresProvider> db = new DbComponent<>(
            new PostgresProvider(),
            "localhost", 
            5432, 
            "tienda_db", 
            "postgres", 
            "admin123", 
            15, 
            "Queries.properties"
        );

        // 2. Ejecución de una Transacción (Insertar un producto)
        System.out.println("--- Registrando nuevo producto en el sistema ---");
        db.transaction(scope -> {
            try {
                // Usamos la clave 'insertarProducto' definida en el properties
                scope.execute("insertarProducto", "Teclado Mecánico RGB", 85.50, 10);
                System.out.println("LOG: Producto insertado con éxito.");
            } catch (Exception e) {
                throw new RuntimeException("Error al registrar producto", e);
            }
        });

        // 3. Consulta de todos los productos
        System.out.println("\n--- Inventario Actual ---");
        List<Map<String, Object>> productos = db.query("getTodosLosProductos");
        
        for (Map<String, Object> prod : productos) {
            System.out.println("ID: " + prod.get("id") + 
                               " | Nombre: " + prod.get("nombre") + 
                               " | Precio: $" + prod.get("precio"));
        }
    }
}