
package com.chamados.af.auth;

import com.chamados.af.user.Role;

public record UsuarioRequest(
        String username,
        String password,
        Role role,
        Boolean active
) {
}
