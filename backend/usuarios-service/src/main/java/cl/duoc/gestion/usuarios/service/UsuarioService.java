package cl.duoc.gestion.usuarios.service;

import cl.duoc.gestion.usuarios.dto.CodigoRecuperacionResponse;
import cl.duoc.gestion.usuarios.dto.LoginRequest;
import cl.duoc.gestion.usuarios.dto.PerfilRequest;
import cl.duoc.gestion.usuarios.dto.RecuperarRequest;
import cl.duoc.gestion.usuarios.dto.RegistroRequest;
import cl.duoc.gestion.usuarios.dto.RestablecerRequest;
import cl.duoc.gestion.usuarios.dto.UsuarioRequest;
import cl.duoc.gestion.usuarios.dto.UsuarioResponse;
import cl.duoc.gestion.usuarios.exception.CredencialesInvalidasException;
import cl.duoc.gestion.usuarios.exception.RecursoNoEncontradoException;
import cl.duoc.gestion.usuarios.exception.ReglaNegocioException;
import cl.duoc.gestion.usuarios.model.Cliente;
import cl.duoc.gestion.usuarios.model.Perfil;
import cl.duoc.gestion.usuarios.model.Usuario;
import cl.duoc.gestion.usuarios.repository.ClienteRepository;
import cl.duoc.gestion.usuarios.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final ClienteService clienteService;
    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;
    private final CodigosRecuperacion codigos;

    public UsuarioService(UsuarioRepository usuarios, ClienteService clienteService, ClienteRepository clientes,
                          PasswordEncoder encoder, CodigosRecuperacion codigos) {
        this.usuarios = usuarios;
        this.clienteService = clienteService;
        this.clientes = clientes;
        this.encoder = encoder;
        this.codigos = codigos;
    }

    /** Valida correo y contraseña. Devuelve el usuario sin su contraseña. */
    @Transactional(readOnly = true)
    public UsuarioResponse login(LoginRequest req) {
        Usuario u = usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .filter(Usuario::isActivo)
                .filter(x -> encoder.matches(req.password(), x.getPasswordHash()))
                .orElseThrow(CredencialesInvalidasException::new);
        return UsuarioResponse.desde(u);
    }

    // ---------------------------------------------------------------- Cuenta propia

    /** Registro: la persona crea su cuenta. Siempre es CLIENTE y se crea su ficha de cliente. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        String correo = req.correo().trim().toLowerCase();
        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta con el correo " + correo);
        }
        String nombre = req.nombre().trim();
        String empresa = req.empresa() == null || req.empresa().isBlank() ? nombre : req.empresa().trim();
        Cliente ficha = clientes.save(new Cliente(nombre, empresa, correo, "No indicado", null));

        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setPerfil(Perfil.CLIENTE);
        u.setCliente(ficha);
        u.setEmpresaAsociada(empresa);
        return UsuarioResponse.desde(usuarios.save(u));
    }

    /** Recuperación, paso 1: genera un código para el correo (si existe una cuenta activa). */
    @Transactional(readOnly = true)
    public CodigoRecuperacionResponse solicitarRecuperacion(RecuperarRequest req) {
        Usuario u = usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una cuenta con ese correo"));
        return new CodigoRecuperacionResponse(
                "Código generado. En una app real llegaría por correo.",
                codigos.generar(u.getCorreo()),
                CodigosRecuperacion.MINUTOS_DE_VALIDEZ);
    }

    /** Recuperación, paso 2: con el código correcto se guarda la nueva contraseña. */
    @Transactional
    public void restablecer(RestablecerRequest req) {
        Usuario u = usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ReglaNegocioException("El código no es válido o ya venció"));
        if (!codigos.consumir(u.getCorreo(), req.codigo())) {
            throw new ReglaNegocioException("El código no es válido o ya venció");
        }
        u.setPasswordHash(encoder.encode(req.nuevaPassword()));
        usuarios.save(u);
    }

    /** Editar perfil: nombre, correo y (opcional) contraseña. Pide la contraseña actual y nunca cambia el rol. */
    @Transactional
    public UsuarioResponse actualizarPerfil(Long id, PerfilRequest req) {
        Usuario u = buscar(id);
        if (!encoder.matches(req.passwordActual(), u.getPasswordHash())) {
            throw new CredencialesInvalidasException("La contraseña actual no es correcta");
        }
        String correo = req.correo().trim().toLowerCase();
        usuarios.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe una cuenta con el correo " + correo);
                });
        u.setNombre(req.nombre().trim());
        u.setCorreo(correo);
        if (req.passwordNueva() != null && !req.passwordNueva().isBlank()) {
            u.setPasswordHash(encoder.encode(req.passwordNueva()));
        }
        if (u.getCliente() != null) { // mantiene al día la ficha de cliente
            u.getCliente().setNombreCliente(u.getNombre());
            u.getCliente().setCorreo(correo);
            clientes.save(u.getCliente());
        }
        return UsuarioResponse.desde(usuarios.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Perfil perfil) {
        List<Usuario> lista = perfil == null
                ? usuarios.findAllByOrderByIdAsc()
                : usuarios.findByPerfilOrderByNombreAsc(perfil);
        return lista.stream().map(UsuarioResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria");
        }
        if (usuarios.existsByCorreoIgnoreCase(req.correo().trim())) {
            throw new ReglaNegocioException("Ya existe un usuario con el correo " + req.correo());
        }
        Usuario u = new Usuario();
        copiar(req, u);
        return UsuarioResponse.desde(usuarios.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario u = buscar(id);
        usuarios.findByCorreoIgnoreCase(req.correo().trim())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un usuario con el correo " + req.correo());
                });
        copiar(req, u);
        return UsuarioResponse.desde(usuarios.save(u));
    }

    @Transactional
    public void eliminar(Long id) {
        usuarios.delete(buscar(id));
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + id));
    }

    private void copiar(UsuarioRequest req, Usuario u) {
        u.setNombre(req.nombre().trim());
        u.setCorreo(req.correo().trim().toLowerCase());
        if (req.password() != null && !req.password().isBlank()) {
            u.setPasswordHash(encoder.encode(req.password()));
        }
        u.setPerfil(req.perfil());
        if (req.perfil() == Perfil.CLIENTE) {
            if (req.clienteId() == null) {
                throw new ReglaNegocioException("Una cuenta de cliente debe indicar su ficha de cliente (clienteId)");
            }
            u.setCliente(clienteService.buscar(req.clienteId()));
        } else {
            u.setCliente(null);
        }
        u.setEmpresaAsociada(req.empresaAsociada());
        u.setActivo(req.activo() == null || req.activo());
    }
}
