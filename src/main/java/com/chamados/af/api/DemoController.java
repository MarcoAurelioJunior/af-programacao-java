
package com.chamados.af.api;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/public/ping")
    public String publicPing() {
        return "pong (public)";
    }

    @GetMapping("/user/me")
    public String me(Authentication auth) {
        return "Olá, " + auth.getName() + " (rota autenticada)";
    }

    @GetMapping("/admin/secret")
    public String adminSecret() {
        return "Área ADMIN: se você leu isso, tem ROLE_ADMIN";
    }
}
