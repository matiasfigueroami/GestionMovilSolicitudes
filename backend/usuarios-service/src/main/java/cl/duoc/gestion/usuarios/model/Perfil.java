package cl.duoc.gestion.usuarios.model;

public enum Perfil {
    CLIENTE,
    ADMINISTRADOR,
    TECNICO,
    /** Consulta todo en modo solo lectura: ve solicitudes y estadísticas, pero no puede modificar nada. */
    SUPERVISOR
}
