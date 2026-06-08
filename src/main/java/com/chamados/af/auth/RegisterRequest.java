
package com.chamados.af.auth;

import com.chamados.af.user.Role;

public record RegisterRequest(
        String username,
        String password,
        Role role
) {
}