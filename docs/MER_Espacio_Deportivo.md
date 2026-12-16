# Modelo Entidad-Relación (MER) Normalizado (3FN)

Ver diagrama visual en `docs/MER_Espacio_Deportivo.png`.

```mermaid
erDiagram
    USUARIO ||--o{ RESERVA : realiza
    RESERVA ||--o| DETALLE_FUTBOLITO : especializa_en
    RESERVA ||--o| DETALLE_PADEL : especializa_en

    USUARIO {
        varchar rut PK
        varchar nombre
        varchar telefono
        enum perfil
    }

    RESERVA {
        int id_reserva PK
        varchar rut_usuario FK
        enum tipo_cancha
        date fecha
        int hora_inicio
        int duracion_horas
        double valor_base
        double monto_final
    }

    DETALLE_FUTBOLITO {
        int id_reserva PK, FK
        enum tipo_superficie
        boolean incluye_balon_petos
    }

    DETALLE_PADEL {
        int id_reserva PK, FK
        boolean es_techada
        int cantidad_paletas
    }
```

## Justificación de Normalización (3FN)
- **1FN:** Todos los atributos son atómicos y cada tabla cuenta con clave primaria.
- **2FN:** No existen dependencias parciales, ya que las claves primarias son simples.
- **3FN:** No existen dependencias transitivas. Los atributos específicos de `CanchaFutbolito` y `CanchaPadel` están separados en tablas hijas con clave primaria/foránea `id_reserva` (`ON DELETE CASCADE`), evitando valores nulos redundantes.
