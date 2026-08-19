package com.felix.auth.services;

import java.util.Set;

import com.felix.auth.dto.UsuarioRequest;
import com.felix.auth.dto.UsuarioResponse;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse eliminar(String username);
}
