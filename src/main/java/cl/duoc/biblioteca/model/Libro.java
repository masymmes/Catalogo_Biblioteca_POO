package cl.duoc.biblioteca.model;

public class Libro extends MaterialBibliografico {

    private int paginas;

    public Libro(long id, String codigo, String titulo, int paginas) {
        super(id, codigo, titulo);
        setPaginas(paginas);
    }

    public Libro(String codigo, String titulo, int paginas) {
        this(0, codigo, titulo, paginas);
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        if (paginas <= 0) {
            throw new IllegalArgumentException("Las paginas tienen que ser mayor a 0");
        }
        this.paginas = paginas;
    }

    @Override
    public String getTipo() {
        return "Libro";
    }

    @Override
    public String obtenerResultado() {
        return paginas + " páginas";
    }
}
