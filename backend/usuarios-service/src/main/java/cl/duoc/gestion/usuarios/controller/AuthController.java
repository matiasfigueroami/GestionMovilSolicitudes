package cl.duoc.gestion.usuarios.controller;

import cl.duoc.gestion.usuarios.dto.CodigoRecuperacionResponse;
import cl.duoc.gestion.usuarios.dto.LoginRequest;
import cl.duoc.gestion.usuarios.dto.PerfilRequest;
import cl.duoc.gestion.usuarios.dto.RecuperarRequest;
import cl.duoc.gestion.usuarios.dto.RegistroRequest;
import cl.duoc.gestion.usuarios.dto.RestablecerRequest;
import cl.duoc.gestion.usuarios.dto.UsuarioResponse;
import cl.duoc.gestion.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    /** POST /api/auth/login  → 200 con el usuario, o 401 si las credenciales no coinciden. */
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }

    /** POST /api/auth/registro  → 201 con la cuenta creada (siempre perfil CLIENTE). */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest req) {
        return service.registrar(req);
    }

    /** POST /api/auth/recuperar  → genera un código de 6 dígitos para el correo. */
    @PostMapping("/recuperar")
    public CodigoRecuperacionResponse recuperar(@Valid @RequestBody RecuperarRequest req) {
        return service.solicitarRecuperacion(req);
    }

    /** POST /api/auth/restablecer  → cambia la contraseña si el código es correcto. */
    @PostMapping("/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecer(@Valid @RequestBody RestablecerRequest req) {
        service.restablecer(req);
    }

    /** PUT /api/auth/perfil/{id}  → edita nombre, correo y contraseña de la propia cuenta. */
    @PutMapping("/perfil/{id}")
    public UsuarioResponse perfil(@PathVariable Long id, @Valid @RequestBody PerfilRequest req) {
        return service.actualizarPerfil(id, req);
    }
}
