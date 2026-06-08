
package com.chamados.af.auth;

import com.chamados.af.user.Role;

public record UsuarioResponse(
        Long id,
        String username,
        Role role,
        boolean active
) {
}
