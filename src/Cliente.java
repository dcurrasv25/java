public class Cliente {
    public long llegada;
    public int tiempoServicio;

    public Cliente(int tiempoServicio) {
        this.llegada = System.currentTimeMillis();
        this.tiempoServicio = tiempoServicio;
    }
}

