package biblioteca.simple.modelo;

import biblioteca.simple.contratos.Prestable;

public class Pelicula extends Producto implements Prestable {

    private String director;
    private int minutosDuracion;
    private boolean prestado;
    private Usuario prestadoA;

    public Pelicula(int id, String titulo, String anho, Formato formato, String director, int minutosDuracion) {
        super(id, titulo, anho, formato);
        this.director = director;
        this.minutosDuracion = minutosDuracion;
    }

    public Pelicula(String titulo, String anho, Formato formato, String director, int minutosDuracion) {
        super(titulo, anho, formato);
        this.director = director;
        this.minutosDuracion = minutosDuracion;
    }

    public Pelicula() {
        super();
    }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public int getMinutosDuracion() { return minutosDuracion; }
    public void setMinutosDuracion(int minutosDuracion) { this.minutosDuracion = minutosDuracion; }
    public boolean isPrestado() { return prestado; }
    public void setPrestado(boolean prestado) { this.prestado = prestado; }
    public Usuario getPrestadoA() { return prestadoA; }
    public void setPrestadoA(Usuario prestadoA) { this.prestadoA = prestadoA; }

    @Override public void prestar(Usuario u) {
        if(prestado) throw new IllegalStateException("Ya prestada");
        prestado = true;
        this.prestadoA = u;
    }

    @Override public void devolver(){ prestado = false; this.prestadoA = null; }
    @Override public boolean estaPrestado() {return prestado;}

    @Override
    public String toString() {
        String estado = prestado
                ? "PRESTADO a: " + prestadoA.getNombre()
                : "DISPONIBLE";

        return super.toString() +
                "\n  -> Tipo: Película" +
                "\n  -> Director: " + director +
                "\n  -> Duración: " + minutosDuracion + " minutos" +
                "\n  -> Estado Préstamo: " + estado;
    }
}