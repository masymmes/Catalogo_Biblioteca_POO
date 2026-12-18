package cl.duoc.biblioteca.model;

public abstract class MaterialBibliografico implements Mostrable {

    private long id;
    private String codigo;
    private String titulo;

    public MaterialBibliografico(long id, String codigo, String titulo) {
        this.id = id;
        setCodigo(codigo);
        setTitulo(titulo);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo no puede estar vacio");
        }
        if (codigo.trim().length() > 20) {
            throw new IllegalArgumentException("El codigo es muy largo (maximo 20)");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El titulo no puede estar vacio");
        }
        this.titulo = titulo.trim();
    }

    // cada hijo dice que tipo es
    public abstract String getTipo();
}
