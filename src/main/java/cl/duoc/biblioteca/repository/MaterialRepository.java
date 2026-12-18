package cl.duoc.biblioteca.repository;

import cl.duoc.biblioteca.dao.MaterialDAO;
import cl.duoc.biblioteca.dao.PersistenciaException;
import cl.duoc.biblioteca.model.Catalogo;
import cl.duoc.biblioteca.model.MaterialBibliografico;

import java.util.List;

public class MaterialRepository {

    private MaterialDAO dao;
    private Catalogo catalogo;

    public MaterialRepository(MaterialDAO dao) {
        this.dao = dao;
        this.catalogo = new Catalogo("Biblioteca escolar");
    }

    public List<MaterialBibliografico> cargarTodos() throws PersistenciaException {
        catalogo.setMateriales(dao.listar());
        return catalogo.getMateriales();
    }

    public List<MaterialBibliografico> getMateriales() {
        return catalogo.getMateriales();
    }

    public void guardar(MaterialBibliografico material) throws PersistenciaException {
        if (catalogo.existeCodigo(material.getCodigo(), material.getId())) {
            throw new PersistenciaException("Ya existe un material con el codigo " + material.getCodigo());
        }
        // si el id es 0 es nuevo
        if (material.getId() == 0) {
            dao.insertar(material);
            catalogo.agregar(material);
        } else {
            dao.actualizar(material);
            catalogo.actualizar(material);
        }
    }

    public void eliminar(MaterialBibliografico material) throws PersistenciaException {
        dao.eliminar(material.getId());
        catalogo.eliminar(material.getId());
    }

    public List<MaterialBibliografico> buscar(String texto) {
        return catalogo.buscar(texto);
    }

    public List<MaterialBibliografico> buscar(String texto, String tipo) {
        return catalogo.buscar(texto, tipo);
    }

    public boolean coincide(MaterialBibliografico m, String texto) {
        return catalogo.coincide(m, texto);
    }

    public String resumen() {
        return catalogo.resumen();
    }
}
