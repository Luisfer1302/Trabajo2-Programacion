package biblioteca.simple.modelo;

import biblioteca.simple.contratos.Prestable;

public class Libro extends Producto implements Prestable {

    private String ISBN;
    private String autor;
    private boolean prestado;
    private Usuario prestadoA;

    public Libro(int id, String titulo, String anho, Formato formato, String ISBN, String autor) {
        super(id, titulo, anho, formato);
        this.ISBN = ISBN;
        this.autor = autor;
    }

    public Libro(String titulo, String anho, Formato formato, String ISBN, String autor) {
        super(titulo, anho, formato);
        this.ISBN = ISBN;
        this.autor = autor;
    }

    public Libro() {
        super();
    }

    public String getISBN() { return ISBN; }
    public void setISBN(String ISBN) { this.ISBN = ISBN; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public boolean isPrestado() { return prestado; }
    public void setPrestado(boolean prestado) { this.prestado = prestado; }
    public Usuario getPrestadoA() { return prestadoA; }
    public void setPrestadoA(Usuario prestadoA) { this.prestadoA = prestadoA; }


    @Override
    public void prestar (Usuario u){
        if (prestado) throw new IllegalStateException("Ya prestado");
        this.prestado = true;
        this.prestadoA = u;
    }

    @Override
    public void devolver() {
        this.prestado= false;
        this.prestadoA = null;
    }

    @Override
    public boolean estaPrestado(){
        return this.prestado;
    }

    @Override
    public String toString() {
        String estado = prestado
                ? "PRESTADO a: " + prestadoA.getNombre()
                : "DISPONIBLE";

        return super.toString() +
                "\n  -> Tipo: Libro" +
                "\n  -> ISBN: " + ISBN +
                "\n  -> Autor: " + autor +
                "\n  -> Estado Préstamo: " + estado;
    }
}