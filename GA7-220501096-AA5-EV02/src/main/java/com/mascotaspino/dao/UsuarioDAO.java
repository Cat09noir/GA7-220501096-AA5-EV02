package com.mascotaspino.dao;

import com.mascotaspino.conexion.ConexionBD;
import com.mascotaspino.modelo.Usuario;
import java.sql.*;

/** Realiza las operaciones de registro y consulta de usuarios en MySQL. */
public class UsuarioDAO {
    public boolean existeUsuario(String nombre) throws SQLException {
        String sql = "SELECT id FROM usuarios WHERE usuario = ?";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public void registrar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios (usuario, clave_hash, sal) VALUES (?, ?, ?)";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario.getUsuario());
            ps.setString(2, usuario.getClaveHash());
            ps.setString(3, usuario.getSal());
            ps.executeUpdate();
        }
    }

    public Usuario buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT id, usuario, clave_hash, sal FROM usuarios WHERE usuario = ?";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Usuario usuario = new Usuario(rs.getString("usuario"), rs.getString("clave_hash"), rs.getString("sal"));
                usuario.setId(rs.getInt("id"));
                return usuario;
            }
        }
    }
}
