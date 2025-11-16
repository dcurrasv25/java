import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ModernSuperMarket {
    
    private int numCajas;
    private int numClientes;

    public ModernSuperMarket(int numCajas, int numClientes) {
        this.numCajas = numCajas;
        this.numClientes = numClientes;
    }

    // Clase interna para representar una caja que atiende de la cola común
    private static class Caja implements Runnable {
        private BlockingQueue<Cliente> cola;
        private List<Long> esperas;

        public Caja(BlockingQueue<Cliente> cola, List<Long> esperas) {
            this.cola = cola;
            this.esperas = esperas;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    // Esperar a un cliente de la cola común con timeout
                    Cliente cliente = cola.poll(500, TimeUnit.MILLISECONDS);
                    if (cliente == null) break;

                    // Calcular tiempo de espera desde que llegó hasta que fue atendido
                    long inicioAtencion = System.currentTimeMillis();
                    long espera = inicioAtencion - cliente.llegada;

                    synchronized (esperas) {
                        esperas.add(espera);
                    }

                    // Simular tiempo de servicio
                    Thread.sleep(cliente.tiempoServicio);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Simula un supermercado MODERNO con cola única y múltiples cajas
     * @return tiempo medio de espera en milisegundos
     */
    public double simularModerno() throws InterruptedException {
        BlockingQueue<Cliente> cola = new LinkedBlockingQueue<>();
        Random r = new Random();

        // Crear clientes y agregar a la cola común
        for (int i = 0; i < numClientes; i++) {
            int tiempoServicio = 50 + r.nextInt(200); // Entre 50 y 250 ms
            cola.add(new Cliente(tiempoServicio));
        }

        List<Long> esperas = Collections.synchronizedList(new ArrayList<>());
        List<Thread> hilos = new ArrayList<>();

        // Crear y iniciar threads para cada caja
        for (int i = 0; i < numCajas; i++) {
            Thread t = new Thread(new Caja(cola, esperas));
            hilos.add(t);
            t.start();
        }

        // Esperar a que todas las cajas terminen
        for (Thread t : hilos) {
            t.join();
        }

        // Calcular promedio de esperas
        long total = 0;
        for (Long e : esperas) {
            total += e;
        }

        return esperas.size() > 0 ? (double) total / esperas.size() : 0;
    }

    /**
     * Simula el sistema ANTERIOR: cola única procesada secuencialmente
     * (equivalente a un supermercado con una sola caja)
     * @return tiempo medio de espera en milisegundos
     */
    public double simularAnterior() throws InterruptedException {
        Random r = new Random();
        List<Long> esperas = new ArrayList<>();

        // El primer cliente no espera
        long tiempoActualAtendiendo = 0;
        
        // Simular clientes siendo procesados secuencialmente por una única caja
        for (int i = 0; i < numClientes; i++) {
            int tiempoServicio = 50 + r.nextInt(200);
            
            // Tiempo de espera: cuánto espera el cliente i antes de ser atendido
            // Todos los clientes anteriores ya fueron atendidos, así que espera = 0
            // Excepto que llegan al mismo tiempo (t=0), así que su espera es
            // el tiempo que tardaron todos los anteriores en ser atendidos
            esperas.add(tiempoActualAtendiendo);
            
            // Avanzar el tiempo de atención
            tiempoActualAtendiendo += tiempoServicio;
        }

        long total = 0;
        for (Long e : esperas) {
            total += e;
        }

        return (double) total / numClientes;
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== SIMULACIÓN DE SUPERMERCADO MODERNO ===\n");

        int numCajas = 5;
        int numClientes = 200;

        // Sistema MODERNO: cola única, múltiples cajas
        ModernSuperMarket mercadoModerno = new ModernSuperMarket(numCajas, numClientes);
        
        System.out.println("Simulando sistema MODERNO (cola única, " + numCajas + " cajas)...");
        long inicio = System.currentTimeMillis();
        double mediaModerno = mercadoModerno.simularModerno();
        long tiempoTotalModerno = System.currentTimeMillis() - inicio;
        System.out.println("Tiempo medio de espera: " + String.format("%.2f", mediaModerno) + " ms");
        System.out.println("Tiempo total de la simulación: " + tiempoTotalModerno + " ms\n");

        // Sistema ANTERIOR: una sola caja (secuencial)
        System.out.println("Simulando sistema ANTERIOR (1 sola caja - secuencial)...");
        ModernSuperMarket mercadoAnterior = new ModernSuperMarket(1, numClientes);
        inicio = System.currentTimeMillis();
        double mediaAnterior = mercadoAnterior.simularAnterior();
        long tiempoTotalAnterior = System.currentTimeMillis() - inicio;
        System.out.println("Tiempo medio de espera: " + String.format("%.2f", mediaAnterior) + " ms");
        System.out.println("Tiempo total de la simulación: " + tiempoTotalAnterior + " ms\n");

        // Análisis comparativo
        System.out.println("=== ANÁLISIS COMPARATIVO ===\n");
        double mejora = ((mediaAnterior - mediaModerno) / mediaAnterior) * 100;
        System.out.println("Sistema MODERNO (cola única, 5 cajas):");
        System.out.println("  - Tiempo medio de espera: " + String.format("%.2f", mediaModerno) + " ms");
        System.out.println("  - Tiempo total: " + tiempoTotalModerno + " ms");
        
        System.out.println("\nSistema ANTERIOR (1 sola caja):");
        System.out.println("  - Tiempo medio de espera: " + String.format("%.2f", mediaAnterior) + " ms");
        System.out.println("  - Tiempo total: " + tiempoTotalAnterior + " ms");
        
        System.out.println("\nMejora con sistema moderno: " + String.format("%.2f%%", mejora) + "\n");

        System.out.println("=== CONCLUSIONES ===\n");
        System.out.println("1. ¿Cuál de las dos alternativas es más eficiente?");
        System.out.println("   → El sistema MODERNO (cola única con múltiples cajas) es más eficiente.");
        System.out.println("     Reducción de espera: " + String.format("%.2f%%", mejora));
        
        System.out.println("\n2. Razones de la mayor eficiencia del sistema moderno:");
        System.out.println("   a) Evita el desbalance de colas: no hay cajas ociosas mientras");
        System.out.println("      otras tienen línea de espera.");
        System.out.println("   b) Optimización de recursos: los clientes son atendidos por la");
        System.out.println("      primera caja disponible.");
        System.out.println("   c) Mejor paralelismo: múltiples clientes se atienden simultáneamente,");
        System.out.println("      no secuencialmente.");
        
        System.out.println("\n3. ¿Cuál elegiría si tuviera un supermercado?");
        System.out.println("   → Elegiría el sistema MODERNO (cola única) porque:");
        System.out.println("   • Mejor experiencia del cliente: menor tiempo de espera");
        System.out.println("   • Mayor equidad: no hay percepción de injusticia (elegir la");
        System.out.println("     'mala cola'");
        System.out.println("   • Mejor aprovechamiento de recursos: personal más ocupado");
        System.out.println("   • Flexibilidad operativa: puedo abrir/cerrar cajas sin afectar");
        System.out.println("     la estructura");
        System.out.println("   • Retención de clientes: menor frustración = más probabilidad");
        System.out.println("     de retorno");
    }
}
