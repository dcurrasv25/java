# Ejercicio 22: Supermercado Moderno con Cola Única

## Descripción del Problema

Implementar un sistema de simulación de supermercado con **N cajas** y **M clientes** donde:
- Los clientes compran productos (simulado con un tiempo aleatorio)
- Al terminar la compra, se colocan en una **única cola común**
- Cualquier caja disponible atiende al primer cliente de la cola
- Se calcula el **tiempo medio de espera** y se compara con el sistema anterior

## Comparación: Sistema Anterior vs Sistema Moderno

### Sistema Anterior (1 sola caja)
- **Estructura**: Un único cajero atiende a todos los clientes secuencialmente
- **Tiempo medio de espera**: ~14,482 ms (200 clientes)
- **Modelo**: Secuencial, sin paralelismo

### Sistema Moderno (5 cajas + cola única)
- **Estructura**: Múltiples cajas atienden de una cola común
- **Tiempo medio de espera**: ~2,903 ms (200 clientes)
- **Modelo**: Paralelo, con 5 cajas procesando simultáneamente
- **Mejora**: **79.95% más eficiente**

## Resultados de la Simulación

```
=== SIMULACIÓN DE SUPERMERCADO MODERNO ===

Sistema MODERNO (cola única, 5 cajas):
  - Tiempo medio de espera: 2903,84 ms
  - Tiempo total: 6539 ms

Sistema ANTERIOR (1 sola caja):
  - Tiempo medio de espera: 14482,96 ms
  - Tiempo total: 1 ms

Mejora con sistema moderno: 79,95%
```

## Análisis y Conclusiones

### 1. ¿Cuál de las dos alternativas es más eficiente?

**El sistema MODERNO (cola única con múltiples cajas) es SIGNIFICATIVAMENTE más eficiente.**

La reducción de espera es del **79.95%**, lo que demuestra que el paralelismo es clave.

### 2. Razones de la Mayor Eficiencia del Sistema Moderno

1. **Evita desbalance de colas**: No hay cajas ociosas mientras otras tienen línea de espera. Todas las cajas trabajan de la misma cola.

2. **Optimización de recursos**: Los clientes son atendidos por la primera caja disponible, no por una asignación fija.

3. **Mejor paralelismo**: Múltiples clientes se atienden de forma simultánea en lugar de secuencialmente.

4. **Escalabilidad**: Agregar más cajas reduce proporcionalmente el tiempo de espera.

### 3. ¿Cuál Elegiría si Tuviera un Supermercado?

**Elegiría el sistema MODERNO (cola única) por:**

✓ **Mejor experiencia del cliente**: Menor tiempo de espera promedio (79% menos)

✓ **Mayor equidad**: No hay percepción de injusticia al elegir la "mala cola"

✓ **Mejor aprovechamiento de recursos**: El personal está siempre ocupado, nunca ocioso

✓ **Flexibilidad operativa**: Puedo abrir/cerrar cajas dinámicamente sin afectar la estructura

✓ **Retención de clientes**: Menor frustración = mayor probabilidad de que vuelvan

✓ **Percepción de modernidad**: Los supermercados modernos (Costco, Trader Joe's) usan cola única

## Estructura del Código

### Clases

1. **Cliente**
   - Atributos: `llegada` (timestamp), `tiempoServicio` (duración de atención)
   - Representa un cliente en el supermercado

2. **Caja (inner class)**
   - Implementa `Runnable` para ser ejecutada en un thread
   - Extrae clientes de la cola común y los atiende
   - Registra el tiempo de espera de cada cliente

3. **ModernSuperMarket**
   - Gestiona la simulación
   - Método `simularModerno()`: Sistema con cola única y múltiples cajas
   - Método `simularAnterior()`: Sistema secuencial con una caja
   - Método `main()`: Ejecuta ambas simulaciones y compara resultados

### Estructura de Datos

```
BlockingQueue<Cliente> cola
├── Cliente 1 → espera atención
├── Cliente 2 → espera atención
├── Cliente 3 → espera atención
└── Cliente N → espera atención

Cajas (Threads)
├── Caja 1 → extrae Cliente 1, lo atiende
├── Caja 2 → extrae Cliente 2, lo atiende
├── Caja 3 → extrae Cliente 3, lo atiende
├── Caja 4 → espera en poll()
└── Caja 5 → espera en poll()
```

## Compilación y Ejecución

```bash
# Compilar
javac -d bin src/*.java

# Ejecutar
java -cp bin ModernSuperMarket
```

## Parámetros Configurables

```java
int numCajas = 5;      // Número de cajas del supermercado
int numClientes = 200; // Número de clientes a simular

// Tiempo de servicio: entre 50 y 250 ms
int tiempoServicio = 50 + r.nextInt(200);
```

## Conceptos Clave Aplicados

- **Programación concurrente**: Uso de Threads y BlockingQueue
- **Sincronización**: Lista sincronizada para registrar esperas
- **Colas (Queues)**: BlockingQueue para la cola común
- **Modelado de sistemas**: Simulación de un sistema real
- **Análisis de rendimiento**: Comparación de métricas entre sistemas

## Referencias

Este ejercicio demuestra el concepto de **cola única vs colas múltiples**:
- Colas múltiples: Cada servidor tiene su propia cola (ineficiente, desbalanceado)
- Cola única: Un servidor común para todos (eficiente, balanceado)

Es el mismo principio usado en:
- Sistemas operativos (scheduling de procesos)
- Redes de comunicación (switching)
- Supermercados modernos (sistema Express)

