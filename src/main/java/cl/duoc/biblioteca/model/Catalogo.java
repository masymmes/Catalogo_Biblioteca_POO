package cl.duoc.biblioteca.model;

import java.util.ArrayList;
import java.util.List;

public class Catalogo {

    private String nombre;
    private List<MaterialBibliografico> materiales;

    public Catalogo(String nombre) {
        this.nombre = nombre;
        this.materiales = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<MaterialBibliografico> getMateriales() {
        return materiales;
    }

    public void setMateriales(List<MaterialBibliografico> materiales) {
        this.materiales = materiales;
    }

    public void agregar(MaterialBibliografico m) {
        if (m == null) {
            throw new IllegalArgumentException("El material no puede ser nulo");
        }
        if (existeCodigo(m.getCodigo(), m.getId())) {
            throw new IllegalArgumentException(
                    "Ya existe un material con el código " + m.getCodigo());
        }
        materiales.add(m);
    }

    public void eliminar(long id) {
        materiales.removeIf(m -> m.getId() == id);
    }

    public void actualizar(MaterialBibliografico nuevo) {
        for (int i = 0; i < materiales.size(); i++) {
            if (materiales.get(i).getId() == nuevo.getId()) {
                materiales.set(i, nuevo);
            }
        }
    }

    // busca por codigo o titulo
    public List<MaterialBibliografico> buscar(String texto) {
        List<MaterialBibliografico> resultado = new ArrayList<>();
        for (MaterialBibliografico m : materiales) {
            if (coincide(m, texto)) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    // sobrecarga: igual que el anterior pero tambien filtra por tipo
    public List<MaterialBibliografico> buscar(String texto, String tipo) {
        List<MaterialBibliografico> resultado = new ArrayList<>();
        for (MaterialBibliografico m : materiales) {
            if (coincide(m, texto) && m.getTipo().equals(tipo)) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public boolean coincide(MaterialBibliografico m, String texto) {
        if (texto == null || texto.isEmpty()) {
            return true;
        }
        String t = texto.toLowerCase();
        return m.getCodigo().toLowerCase().contains(t) || m.getTitulo().toLowerCase().contains(t);
    }

    public boolean existeCodigo(String codigo, long id) {
        for (MaterialBibliografico m : materiales) {
            if (m.getCodigo().equalsIgnoreCase(codigo) && m.getId() != id) {
                return true;
            }
        }
        return false;
    }

    public String resumen() {
        int libros = 0;
        int revistas = 0;
        for (MaterialBibliografico m : materiales) {
            if (m.getTipo().equals("Libro")) {
                libros++;
            } else {
                revistas++;
            }
        }
        return "Total: " + materiales.size() + " (" + libros + " libros y " + revistas + " revistas)";
    }
}
