import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

class Mesa {
    public List<Semaphore> garfos;

    public Mesa(int numGarfos) {
        garfos = new ArrayList<>();
        // Inicializa 5 semáforos (cada um com 1 permissão, exclusão mútua)
        for (int i = 0; i < numGarfos; i++) {
            garfos.add(new Semaphore(1));
        }
    }
}