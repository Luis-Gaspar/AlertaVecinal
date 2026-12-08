package com.example.alertavecinal.domain.model

enum class IncidentCategory(val displayName: String) {
    POTHOLE("Bacheo / Vialidad"),
    LIGHTING("Alumbrado Público"),
    GARBAGE("Basura / Limpieza"),
    WATER_LEAK("Fuga de Agua"),
    SECURITY("Seguridad / Riesgo"),
    OTHER("Otro")
}
