# ISO2-2026-GrupoC.04-Testing-P3

**Problema 3 – Recomendaciones de ciclo de riego para invernaderos**

| Paso | Responsable |
|------|-------------|
| Paso 1 – Implementación del programa | Pareja 3 |
| Paso 2 – Diseño de casos de prueba (ejercicio teórico) | Pareja 1 |
| Paso 3 – Implementación de pruebas jUnit (prácticas) | Pareja 2 |

## Compilar y ejecutar

Requiere Java 17 y Maven.

```
mvn package
java -jar target/ISO2-2026-GrupoC.04-Testing-P3-1.0-SNAPSHOT.jar
```

El programa pide por teclado la humedad del suelo (%), la temperatura (ºC), si hay
previsión de lluvia en las próximas 24 h (s/n) y la hora (HH:mm), y muestra la
recomendación. Si un dato no tiene formato válido lo vuelve a pedir.

## Estructura (principios SOLID)

```
es.uclm.iso2.riego
├── dominio                      (lógica de negocio, sin dependencias de la interfaz)
│   ├── LecturaSensores          datos de entrada, inmutable, valida en el constructor
│   ├── Recomendacion            enum con las recomendaciones posibles
│   ├── ServicioRecomendacion    interfaz del servicio
│   ├── MotorRecomendacionRiego  implementación de las reglas  ← método a probar: recomendar()
│   └── LecturaInvalidaException
└── presentacion                 (interfaz de línea de comandos)
    ├── EntradaSalida            interfaz de E/S (permite simularla en pruebas)
    ├── Consola                  E/S sobre teclado/pantalla (o flujos inyectados)
    ├── LectorDatos              lectura y conversión de datos con reintento
    ├── AplicacionRiego          controlador; recibe sus dependencias por constructor
    ├── EntradaFinalizadaException
    └── Main                     composición de objetos
```

- **S**: cada clase tiene una única responsabilidad (validar datos, aplicar reglas, leer de teclado…).
- **O / L**: nuevas reglas o interfaces se añaden implementando `ServicioRecomendacion` / `EntradaSalida`.
- **I**: interfaces pequeñas y específicas.
- **D**: `AplicacionRiego` depende de abstracciones, no de clases concretas.

## Reglas de negocio y decisiones de diseño

El enunciado tiene solapamientos y huecos; se han tomado estas decisiones
("es tu diseño, es tu decisión"):

### Datos de entrada válidos
| Variable | Tipo | Rango válido | Fuera de rango |
|---|---|---|---|
| humedad del suelo | `double` | [0, 100] % | `LecturaInvalidaException` |
| temperatura | `double` | [-50, 60] ºC (rango físico razonable del sensor) | `LecturaInvalidaException` |
| lluvia prevista | `boolean` | true / false | – |
| hora | `LocalTime` | cualquiera no nula | `LecturaInvalidaException` si es nula |

"Previsión de lluvia en las próximas 24 h" y "lluvia inminente" se tratan como el mismo dato booleano.

### Orden de evaluación (prioridad)
1. **Drenaje de Emergencia**: humedad > 60 y temperatura < 5. Va primero porque es
   una medida de seguridad y no es un riego, así que la franja horaria no la afecta.
2. **Franja de máxima insolación** [12:00, 16:00) (incluye las 12:00, excluye las 16:00):
   - humedad < 10 → **Riego Crítico** (aunque haya previsión de lluvia).
   - si no, se calculan las reglas 3–5; si el resultado sería regar (Intenso o
     Ligero) se devuelve **Posponer Riego**; si no, se devuelve ese resultado.
3. **No Regar**: humedad < 40 y lluvia prevista.
4. **Riego Intenso**: humedad < 20, temperatura > 25 y sin lluvia.
5. **Riego Ligero**: 20 ≤ humedad ≤ 40, temperatura > 25 y sin lluvia.
6. **Sin Acción**: cualquier otro caso (p. ej. humedad entre 40 y 60, temperatura ≤ 25 sin lluvia…).

### Casos límite destacables
- Humedad = 40 con lluvia: no cumple "inferior al 40 %" ni "sin lluvia" → Sin Acción.
- Humedad = 20: pertenece al Riego Ligero (intervalo cerrado [20, 40]).
- Temperatura = 25: no es "superior a 25" → no hay riego por calor.
- Humedad = 60 y temperatura < 5: no es "superior al 60 %" → no hay drenaje.
- Humedad < 10 fuera de la franja 12–16: se aplican las reglas normales (no hay Riego Crítico).

### Pseudocódigo de `MotorRecomendacionRiego.recomendar`
```
si lectura == null → lanzar LecturaInvalidaException
si humedad > 60 Y temperatura < 5 → DRENAJE_EMERGENCIA
si 12:00 <= hora < 16:00:
    si humedad < 10 → RIEGO_CRITICO
    base ← evaluarReglasRiego(humedad, temperatura, lluvia)
    si base es RIEGO_INTENSO o RIEGO_LIGERO → POSPONER_RIEGO
    si no → base
devolver evaluarReglasRiego(humedad, temperatura, lluvia)

evaluarReglasRiego(h, t, lluvia):
    si h < 40 Y lluvia → NO_REGAR
    si h < 20 Y t > 25 Y NO lluvia → RIEGO_INTENSO
    si h >= 20 Y h <= 40 Y t > 25 Y NO lluvia → RIEGO_LIGERO
    devolver SIN_ACCION
```
