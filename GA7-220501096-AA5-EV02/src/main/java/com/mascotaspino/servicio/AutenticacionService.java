package com.mascotaspino.servicio;

import com.mascotaspino.dao.UsuarioDAO;
import com.mascotaspino.modelo.Usuario;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Contiene las reglas para registrar usuarios y validar el inicio de sesión. */
public class AutenticacionService {
    private final UsuarioDAO dao = new UsuarioDAO();
    private static final int ITERACIONES = 120000;
    private static final int LONGITUD = 256;

    public void registrar(String nombre, String clave) throws Exception {
        validar(nombre, clave);
        if (dao.existeUsuario(nombre)) throw new IllegalArgumentException("El usuario ya está registrado.");
        // La contraseña no se guarda en texto plano: se almacena su derivado PBKDF2 y una sal aleatoria.
        byte[] salBytes = new byte[16];
        SecureRandom.getInstanceStrong().nextBytes(salBytes);
        String sal = Base64.getEncoder().encodeToString(salBytes);
        dao.registrar(new Usuario(nombre, generarHash(clave, salBytes), sal));
    }

    public boolean autenticar(String nombre, String clave) throws Exception {
        if (nombre == null || clave == null) return false;
        Usuario usuario = dao.buscarPorNombre(nombre.trim());
        if (usuario == null) return false;
        byte[] sal = Base64.getDecoder().decode(usuario.getSal());
        byte[] esperado = Base64.getDecoder().decode(usuario.getClaveHash());
        byte[] recibido = Base64.getDecoder().decode(generarHash(clave, sal));
        return MessageDigest.isEqual(esperado, recibido);
    }

    private String generarHash(String clave, byte[] sal) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, LONGITUD);
        try { return Base64.getEncoder().encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded()); }
        finally { spec.clearPassword(); }
    }

    private void validar(String nombre, String clave) {
        if (nombre == null || nombre.trim().isEmpty() || clave == null || clave.isEmpty())
            throw new IllegalArgumentException("Debe ingresar usuario y contraseña.");
        if (nombre.trim().length() > 60 || clave.length() < 6)
            throw new IllegalArgumentException("El usuario debe tener máximo 60 caracteres y la contraseña mínimo 6.");
    }
}
