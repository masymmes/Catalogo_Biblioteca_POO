package cl.duoc.biblioteca.model;

public class Revista extends MaterialBibliografico {

    private int numeroEdicion;

    public Revista(long id, String codigo, String titulo, int numeroEdicion) {
        super(id, codigo, titulo);
        setNumeroEdicion(numeroEdicion);
    }

    public Revista(String codigo, String titulo, int numeroEdicion) {
        this(0, codigo, titulo, numeroEdicion);
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        if (numeroEdicion <= 0) {
            throw new IllegalArgumentException("El numero de edicion tiene que ser mayor a 0");
        }
        this.numeroEdicion = numeroEdicion;
    }

    @Override
    public String getTipo() {
        return "Revista";
    }

    @Override
    public String obtenerResultado() {
        return "Edición " + numeroEdicion;
    }
}
