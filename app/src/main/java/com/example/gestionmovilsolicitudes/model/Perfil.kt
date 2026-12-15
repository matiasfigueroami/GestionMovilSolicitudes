package com.example.gestionmovilsolicitudes.model


enum class Perfil {
    CLIENTE,
    ADMINISTRADOR,
    TECNICO,
    // Solo lectura: ve todas las solicitudes y el panel de indicadores, pero no modifica nada
    SUPERVISOR
}