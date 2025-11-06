package biblioteca.simple.modelo;

import biblioteca.simple.contratos.Prestable;

public class Videojuego extends Producto implements Prestable {

    private String plataforma;
    private int edadMinima;
    private boolean prestado;
    private Usuario prestadoA;

    public Videojuego(int id, String titulo, String anho, Formato formato, String plataforma, int edadMinima) {
        super(id, titulo, anho, formato);
        this.plataforma = plataforma;
        this.edadMinima = edadMinima;
    }

    public Videojuego(String titulo, String anho, Formato formato, String plataforma, int edadMinima) {
        super(titulo, anho, formato);
        this.plataforma = plataforma;
        this.edadMinima = edadMinima;
        this.prestado = false;
        this.prestadoA = null;
    }

    public Videojuego() {
        super();
    }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }
    public int getEdadMinima() { return edadMinima; }
    public void setEdadMinima(int edadMinima) { this.edadMinima = edadMinima; }
    public boolean isPrestado() { return prestado; }
    public void setPrestado(boolean prestado) { this.prestado = prestado; }
    public Usuario getPrestadoA() { return prestadoA; }
    public void setPrestadoA(Usuario prestadoA) { this.prestadoA = prestadoA; }

    @Override
    public void prestar (Usuario u){
        if (prestado) throw new IllegalStateException("El videojuego ya ha sido prestado.");
        this.prestado = true;
        this.prestadoA = u;
        System.out.println("✅ Videojuego '" + getTitulo() + "' prestado a: " + u.getNombre());
    }

    @Override
    public void devolver() {
        this.prestado = false;
        this.prestadoA = null;
        System.out.println("✅ Videojuego devuelto correctamente.");
    }

    @Override
    public boolean estaPrestado(){
        return this.prestado;
    }

    @Override
    public String toString() {
        String estado = prestado
                ? "PRESTADO a: " + prestadoA.getNombre() + " (ID: " + prestadoA.getId() + ")"
                : "DISPONIBLE";

        return super.toString() +
                "\n  -> Tipo: Videojuego" +
                "\n  -> Plataforma: " + plataforma +
                "\n  -> Edad Mínima: " + edadMinima + " años" +
                "\n  -> Estado Préstamo: " + estado;
    }

    public double calcularTasaRetraso(int diasRetraso) {
        double tasa = diasRetraso * 0.80;
        if (this.plataforma.equalsIgnoreCase("PS5")) {
            tasa += 1.50;
        }
        return tasa;
    }
}