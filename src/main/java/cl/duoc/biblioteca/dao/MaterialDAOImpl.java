package cl.duoc.biblioteca.dao;

import cl.duoc.biblioteca.conexion.ConexionBD;
import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.model.MaterialBibliografico;
import cl.duoc.biblioteca.model.Revista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAOImpl implements MaterialDAO {

    @Override
    public List<MaterialBibliografico> listar() throws PersistenciaException {
        List<MaterialBibliografico> lista = new ArrayList<>();
        String sql = "SELECT m.id, m.codigo, m.titulo, t.descripcion, m.paginas, m.numero_edicion "
                + "FROM material m JOIN tipo_material t ON m.id_tipo = t.id_tipo ORDER BY m.codigo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long id = rs.getLong("id");
                String codigo = rs.getString("codigo");
                String titulo = rs.getString("titulo");
                String tipo = rs.getString("descripcion");

                // dependiendo del tipo creo un Libro o una Revista
                if (tipo.equals("Libro")) {
                    lista.add(new Libro(id, codigo, titulo, rs.getInt("paginas")));
                } else {
                    lista.add(new Revista(id, codigo, titulo, rs.getInt("numero_edicion")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(MaterialBibliografico material) throws PersistenciaException {
        String sql = "INSERT INTO material (codigo, titulo, id_tipo, paginas, numero_edicion) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, material.getCodigo());
            ps.setString(2, material.getTitulo());
            ponerDatosDelTipo(ps, material, 3);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo guardar el material");
            }

            // saco el id que genero la base de datos
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    material.setId(rs.getLong(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un material con el codigo " + material.getCodigo());
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(MaterialBibliografico material) throws PersistenciaException {
        String sql = "UPDATE material SET codigo = ?, titulo = ?, id_tipo = ?, paginas = ?, "
                + "numero_edicion = ? WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, material.getCodigo());
            ps.setString(2, material.getTitulo());
            ponerDatosDelTipo(ps, material, 3);
            ps.setLong(6, material.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro el material para actualizar");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ya existe un material con el codigo " + material.getCodigo());
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(long id) throws PersistenciaException {
        String sql = "DELETE FROM material WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro el material para eliminar");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar: " + e.getMessage(), e);
        }
    }

    // 1 es libro y 2 es revista
    private void ponerDatosDelTipo(PreparedStatement ps, MaterialBibliografico material, int pos) throws SQLException {
        if (material instanceof Libro) {
            Libro libro = (Libro) material;
            ps.setInt(pos, 1);
            ps.setInt(pos + 1, libro.getPaginas());
            ps.setNull(pos + 2, Types.INTEGER);
        } else {
            Revista revista = (Revista) material;
            ps.setInt(pos, 2);
            ps.setNull(pos + 1, Types.INTEGER);
            ps.setInt(pos + 2, revista.getNumeroEdicion());
        }
    }
}
