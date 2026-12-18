package cl.duoc.biblioteca.dao;

import cl.duoc.biblioteca.model.MaterialBibliografico;

import java.util.List;

public interface MaterialDAO {

    List<MaterialBibliografico> listar() throws PersistenciaException;

    void insertar(MaterialBibliografico material) throws PersistenciaException;

    void actualizar(MaterialBibliografico material) throws PersistenciaException;

    void eliminar(long id) throws PersistenciaException;
}
