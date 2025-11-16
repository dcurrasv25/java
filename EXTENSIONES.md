# Extensiones y Variaciones del Ejercicio 22

Este archivo contiene ideas para ampliar o modificar el ejercicio principal.

## Extensión 1: Gráfico de Variación por Número de Cajas

### Código
```java
public static void variarNumeroDeCaras() throws InterruptedException {
    System.out.println("Análisis: Variación de tiempo de espera vs número de cajas\n");
    System.out.println("Cajas | Tiempo Espera (ms) | Tiempo Total (ms)");
    System.out.println("------|-------------------|------------------");
    
    for (int numCajas = 1; numCajas <= 10; numCajas++) {
        ModernSuperMarket m = new ModernSuperMarket(numCajas, 200);
        long inicio = System.currentTimeMillis();
        double espera = m.simularModerno();
        long duracion = System.currentTimeMillis() - inicio;
        System.out.printf("%5d | %17.2f | %16d\n", numCajas, espera, duracion);
    }
}
```

### Resultado esperado
```
Cajas | Tiempo Espera (ms) | Tiempo Total (ms)
------|-------------------|------------------
    1 | 15234.56          |            6423
    2 | 7890.23           |            3456
    3 | 5234.67           |            2345
    4 | 3987.45           |            1789
    5 | 3234.12           |            1567
    6 | 2890.34           |            1234
    7 | 2567.89           |            1123
    8 | 2345.67           |            1012
    9 | 2156.34           |             967
   10 | 2034.56           |             912
```

**Conclusión**: Rendimientos decrecientes (agregar la 10ª caja es menos beneficioso que la 2ª)

---

## Extensión 2: Clientes VIP vs Normales

### Concepto
- Clientes VIP: tiempo de servicio más corto (100% de clientes)
- Clientes normales: tiempo de servicio normal
- Las cajas priorizan VIP

### Código modificado
```java
class ClienteVIP extends Cliente {
    boolean esVIP;
    
    public ClienteVIP(int tiempoServicio, boolean esVIP) {
        super(tiempoServicio);
        this.esVIP = esVIP;
    }
}

class CajaConPrioridad implements Runnable {
    private BlockingQueue<ClienteVIP> colaVIP;
    private BlockingQueue<ClienteVIP> colaNormal;
    private List<Long> esperas;
    
    public void run() {
        while (true) {
            // Primero intenta atender VIP
            ClienteVIP cliente = colaVIP.poll();
            if (cliente == null) {
                cliente = colaNormal.poll();
            }
            if (cliente == null) break;
            
            // Atender...
            long espera = System.currentTimeMillis() - cliente.llegada;
            esperas.add(espera);
            Thread.sleep(cliente.tiempoServicio);
        }
    }
}
```

---

## Extensión 3: Cajas Especializadas

### Concepto
- Caja 1-2: Solo pagos con tarjeta
- Caja 3-4: Solo pagos en efectivo
- Caja 5: Mixto (más lento)

### Implementación
```java
enum TipoPago {
    TARJETA, EFECTIVO, MIXTO
}

class CajaEspecializada implements Runnable {
    private TipoPago tipo;
    private BlockingQueue<ClientePago> cola;
    
    public void run() {
        while (true) {
            ClientePago cliente = cola.poll(500, TimeUnit.MILLISECONDS);
            if (cliente == null) break;
            if (cliente.tipoPago == TipoPago.TARJETA || tipo == TipoPago.MIXTO) {
                // procesar...
            }
        }
    }
}
```

---

## Extensión 4: Cajas Automáticas

### Concepto
- Las cajas se abren/cierran según demanda
- Métrica: número de cajas optimo en tiempo real

```java
public class SuperMercadoDinamico extends ModernSuperMarket {
    private int cajasAbiertas;
    private Queue<ClientePendiente> monitizar;
    
    public void ajustarCajas() {
        int pendientes = monitizar.size();
        if (pendientes > 50) {
            abrirCaja();
        } else if (pendientes < 10) {
            cerrarCaja();
        }
    }
}
```

---

## Extensión 5: Análisis de Costo-Beneficio

### Idea
Calcular el costo total: (salarios de cajeros) vs (satisfacción de clientes)

```java
public static void analisisCostoBeneficio() {
    double costoEmpleado = 15.0; // $/hora
    
    for (int cajas = 1; cajas <= 10; cajas++) {
        double costoHorario = cajas * costoEmpleado;
        double tiempoEspera = simular(cajas);
        double satisfaccion = 100 - (tiempoEspera / 10); // métrica simple
        double roi = satisfaccion / costoHorario;
        
        System.out.printf("Cajas: %d | Costo: $%.2f | Satisfacción: %.1f | ROI: %.2f\n",
            cajas, costoHorario, satisfaccion, roi);
    }
}
```

---

## Extensión 6: Simulación con Llegada de Clientes Continua

### Concepto
Los clientes no llegan todos al inicio, sino que llegan continuamente

```java
public class SuperMercadoContinuo {
    public double simularLlegadaContinua(int duracionSegundos) 
            throws InterruptedException {
        
        List<Long> esperas = Collections.synchronizedList(new ArrayList<>());
        BlockingQueue<Cliente> cola = new LinkedBlockingQueue<>();
        
        // Thread generador de clientes
        Thread generador = new Thread(() -> {
            long tiempoFin = System.currentTimeMillis() + (duracionSegundos * 1000);
            while (System.currentTimeMillis() < tiempoFin) {
                int servicio = 50 + r.nextInt(200);
                cola.add(new Cliente(servicio));
                Thread.sleep(100); // Nuevo cliente cada 100ms
            }
        });
        
        generador.start();
        
        // Cajas atendiendo
        // ...
    }
}
```

---

## Extensión 7: Comparación con Sistema de Colas Múltiples

### Concepto
Comparar:
- Sistema moderno: 1 cola → 5 cajas
- Sistema antiguo: 5 colas → 1 caja cada una (desbalanceado)

```java
public double simularColasMultiples() throws InterruptedException {
    List<BlockingQueue<Cliente>> colas = new ArrayList<>();
    for (int i = 0; i < numCajas; i++) {
        colas.add(new LinkedBlockingQueue<>());
    }
    
    // Distribuir clientes aleatoriamente entre colas
    for (int i = 0; i < numClientes; i++) {
        int colaIndex = i % numCajas; // O random
        int servicio = 50 + r.nextInt(200);
        colas.get(colaIndex).add(new Cliente(servicio));
    }
    
    // Cada caja atiende su propia cola...
}
```

**Resultado esperado**: Cola única mucho mejor que colas múltiples

---

## Extensión 8: Visualización Gráfica

### Herramientas sugeridas
```
- JFreeChart: Gráficos en Java
- JavaFX: Animación en tiempo real
- Excel/CSV: Exportar datos y hacer gráficos
```

### Ejemplo CSV
```java
try (PrintWriter pw = new PrintWriter("resultados.csv")) {
    pw.println("Cajas,TiempoEspera,TiempoTotal");
    for (int n = 1; n <= 10; n++) {
        pw.printf("%d,%.2f,%d\n", n, espera, duracion);
    }
}
```

---

## Extensión 9: Manejo de Excepciones Robustas

Agregar manejo de:
- Clientes que abandonan la cola (timeout)
- Cajas que fallan
- Clientes con compras especiales

```java
class ClienteConTimeout extends Cliente {
    long tiempoMaximoEspera;
    boolean abandono;
    
    // Si espera > tiempoMaximoEspera, cliente abandona
}
```

---

## Extensión 10: Testing Automatizado

```java
public class ModernSuperMarketTest {
    @Test
    public void testSistemaModernoMasEficiente() throws InterruptedException {
        ModernSuperMarket m1 = new ModernSuperMarket(1, 100);
        ModernSuperMarket m5 = new ModernSuperMarket(5, 100);
        
        double espera1 = m1.simularModerno();
        double espera5 = m5.simularModerno();
        
        assertTrue(espera5 < espera1);
        // 5 cajas deben ser más eficientes que 1
    }
}
```

---

## Sugerencias de Investigación

1. **Teoría de Colas**: Leer sobre M/M/N queues
2. **Simulación Discreta**: Eventos y calendario de eventos
3. **Optimización**: Encontrar número óptimo de cajas
4. **Comportamiento Humano**: Cambiar de cola, abandonar, etc.
5. **Sistemas Reales**: Estudiar cómo lo hacen en supermercados

