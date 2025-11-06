package biblioteca.simple.app;

import biblioteca.simple.modelo.*;
import biblioteca.simple.contratos.Prestable;
import biblioteca.simple.servicios.Catalogo;
import java.util.*;
import java.io.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;


public class Main {

    private final Catalogo catalogo = new Catalogo();
    private List<Usuario> usuarios = new ArrayList<>();
    private final Scanner sc = new Scanner(System.in);

    private int proximoIdMaterial = 1;
    private int proximoIdUsuario = 101;
    private static final String FICHERO_USUARIOS = "usuarios.json";

    public Main() {
        importarUsuariosDeJson();
        cargarDatosIniciales();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.mostrarMenu();
    }

    private void cargarDatosIniciales() {
        if (catalogo.listar().isEmpty()) {
            catalogo.alta(new Libro(proximoIdMaterial++, "Cien Años de Soledad", "1967", Formato.FISICO, "978-84...", "G. G. Márquez"));
            catalogo.alta(new Libro(proximoIdMaterial++, "1984", "1949", Formato.DIGITAL, "978-01...", "George Orwell"));
            catalogo.alta(new Pelicula(proximoIdMaterial++, "Origen", "2010", Formato.FISICO, "C. Nolan", 148));
            catalogo.alta(new Pelicula(proximoIdMaterial++, "Parásitos", "2019", Formato.DIGITAL, "Bong Joon-ho", 132));
            catalogo.alta(new Videojuego(proximoIdMaterial++, "Elden Ring", "2022", Formato.FISICO, "PS5", 18));
            catalogo.alta(new Videojuego(proximoIdMaterial++, "Minecraft", "2011", Formato.DIGITAL, "PC", 7));
        }

        if (usuarios.isEmpty()) {
            usuarios.add(new Usuario(proximoIdUsuario++, "Alice Smith"));
            usuarios.add(new Usuario(proximoIdUsuario++, "Bob Johnson"));
        }
    }

    public Producto buscarMaterialPorCodigo(int id) {
        for (Producto p : catalogo.listar()) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public Usuario buscarUsuarioPorCodigo(int id) {
        for (Usuario u : usuarios) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    public void crearUsuarioManualmente() {
        System.out.println("\n--- CREAR NUEVO USUARIO MANUALMENTE ---");
        System.out.print("Introduce el nombre completo del usuario: ");
        String nombre = sc.nextLine();

        Usuario nuevoUsuario = new Usuario(proximoIdUsuario, nombre);
        usuarios.add(nuevoUsuario);
        System.out.println("Usuario " + nombre + " creado con ID: " + proximoIdUsuario);
        proximoIdUsuario++;
    }

    public void realizarPrestamo() {
        System.out.println("\n--- REALIZAR PRÉSTAMO ---");
        System.out.print("Introduce el ID del usuario: ");
        if (!sc.hasNextInt()) {
            System.out.println("ID de usuario inválido.");
            sc.nextLine(); return;
        }
        int idUsuario = sc.nextInt();
        sc.nextLine();

        Usuario usuario = buscarUsuarioPorCodigo(idUsuario);

        if (usuario == null) {
            System.out.println("Usuario no encontrado con ID " + idUsuario + ".");
            System.out.print("¿Deseas crear el usuario (ID " + proximoIdUsuario + ") ahora mismo? (S/N): ");
            String respuesta = sc.nextLine();

            if (respuesta.equalsIgnoreCase("S")) {
                System.out.print("Introduce el nombre del nuevo usuario: ");
                String nombre = sc.nextLine();

                usuario = new Usuario(proximoIdUsuario, nombre);
                usuarios.add(usuario);
                proximoIdUsuario++;
                System.out.println("Usuario " + usuario.getNombre() + " creado. Continuando...");
            } else {
                System.out.println("Operación de préstamo abortada.");
                return;
            }
        }

        System.out.print("Introduce el ID del Material: ");
        if (!sc.hasNextInt()) {
            System.out.println("ID de material inválido.");
            sc.nextLine(); return;
        }
        int idMaterial = sc.nextInt();
        sc.nextLine();

        Producto material = buscarMaterialPorCodigo(idMaterial);

        if (material != null && material instanceof Prestable) {
            Prestable item = (Prestable) material;
            try {
                item.prestar(usuario);
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else if (material == null) {
            System.out.println("Error: Material no encontrado con ID " + idMaterial);
        } else {
            System.out.println("Error interno: El material encontrado no es prestable.");
        }
    }

    public void realizarDevolucion() {
        System.out.println("\n--- REALIZAR DEVOLUCIÓN ---");
        System.out.print("Introduce el ID del Material a devolver: ");
        if (!sc.hasNextInt()) {
            System.out.println("ID de material inválido.");
            sc.nextLine(); return;
        }
        int idMaterial = sc.nextInt();
        sc.nextLine();

        Producto material = buscarMaterialPorCodigo(idMaterial);

        if (material != null && material instanceof Prestable) {
            Prestable item = (Prestable) material;
            if (item.estaPrestado()) {
                item.devolver();
            } else {
                System.out.println("Error: El material no estaba prestado.");
            }
        } else {
            System.out.println("Error: Material no encontrado o no es prestable.");
        }
    }

    public void exportarUsuariosAJson() {
        if (usuarios.isEmpty()) return;

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(usuarios);

        try (FileWriter writer = new FileWriter(FICHERO_USUARIOS)) {
            writer.write(json);
            System.out.println("Usuarios exportados con éxito a " + FICHERO_USUARIOS);
        } catch (IOException e) {
            System.out.println("Error al exportar usuarios: " + e.getMessage());
        }
    }

    public void importarUsuariosDeJson() {
        try (FileReader reader = new FileReader(FICHERO_USUARIOS)) {
            Gson gson = new Gson();

            Type tipoListaUsuario = new TypeToken<ArrayList<Usuario>>() {}.getType();

            List<Usuario> usuariosCargados = gson.fromJson(reader, tipoListaUsuario);

            if (usuariosCargados != null && !usuariosCargados.isEmpty()) {
                this.usuarios = usuariosCargados;

                int maxId = usuarios.stream().mapToInt(Usuario::getId).max().orElse(100);
                this.proximoIdUsuario = maxId + 1;
            } else {
                this.usuarios = new ArrayList<>();
            }

        } catch (FileNotFoundException e) {
            this.usuarios = new ArrayList<>();
        } catch (IOException e) {
            System.out.println("Error al importar/procesar usuarios: " + e.getMessage());
            this.usuarios = new ArrayList<>();
        }
    }

    public void mostrarMenu() {
        int opcion = -1;
        do {
            System.out.println("\n===== MENÚ BIBLIOTECA =====");
            System.out.println("1. Listar Material Completo");
            System.out.println("2. Buscar Material por Título");
            System.out.println("3. Buscar Material por Año");
            System.out.println("4. Realizar Préstamo");
            System.out.println("5. Realizar Devolución");
            System.out.println("6. Crear Usuario Manualmente");
            System.out.println("7. Listar Usuarios");
            System.out.println("0. Salir (Guardar Usuarios)");
            System.out.print("Selecciona una opción: ");

            try {
                if (sc.hasNextInt()) {
                    opcion = sc.nextInt();
                    sc.nextLine();
                } else {
                    System.out.println("Entrada no válida. Introduce un número.");
                    sc.nextLine();
                    opcion = -1;
                    continue;
                }

                switch (opcion) {
                    case 1: listarCatalogo(); break;
                    case 2: buscarPorTitulo(); break;
                    case 3: buscarPorAnho(); break;
                    case 4: realizarPrestamo(); break;
                    case 5: realizarDevolucion(); break;
                    case 6: crearUsuarioManualmente(); break;
                    case 7: listarUsuarios(); break;
                    case 0:
                        exportarUsuariosAJson();
                        System.out.println("¡Hasta pronto!");
                        break;
                    default: System.out.println("Opción no reconocida.");
                }
            } catch (Exception e) {
                System.out.println("Error inesperado: " + e.getMessage());
            }
        } while (opcion != 0);

        sc.close();
    }

    private void listarCatalogo() {
        System.out.println("\n--- LISTADO COMPLETO DE MATERIAL ---");
        List<Producto> lista = catalogo.listar();
        if (lista.isEmpty()) {
            System.out.println("El catálogo está vacío.");
            return;
        }
        lista.forEach(System.out::println);
    }

    private void buscarPorTitulo() {
        System.out.print("Introduce el título a buscar: ");
        String titulo = sc.nextLine();
        List<Producto> res = catalogo.buscar(titulo);

        if (res.isEmpty()) {
            System.out.println("No se encontraron materiales con ese título.");
        } else {
            System.out.println("\n--- RESULTADOS DE BÚSQUEDA POR TÍTULO ---");
            res.forEach(System.out::println);
        }
    }

    private void buscarPorAnho() {
        System.out.print("Introduce el año a buscar: ");
        if (!sc.hasNextInt()) {
            System.out.println("Año inválido.");
            sc.nextLine(); return;
        }
        int anho = sc.nextInt();
        sc.nextLine();

        List<Producto> res = catalogo.buscar(anho);

        if (res.isEmpty()) {
            System.out.println("No se encontraron materiales del año " + anho);
        } else {
            System.out.println("\n--- RESULTADOS DE BÚSQUEDA POR AÑO ---");
            res.forEach(System.out::println);
        }
    }

    private void listarUsuarios() {
        System.out.println("\n--- LISTADO DE USUARIOS ---");
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados.");
            return;
        }
        usuarios.forEach(u -> System.out.println("ID: " + u.getId() + ", Nombre: " + u.getNombre()));
    }
}