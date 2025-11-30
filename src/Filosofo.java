import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.Semaphore;

class Filosofo implements Runnable {

    private final int id;
    private final Mesa mesa;
    private final int totalFilosofos;
    private final Random random;
    private volatile boolean running = true;

    private int mealCount = 0;
    private long totalWaitTime = 0;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public Filosofo(int id, Mesa mesa, int totalFilosofos) {
        this.id = id;
        this.mesa = mesa;
        this.totalFilosofos = totalFilosofos;
        this.random = new Random();
    }

    public int getId() { return id; }
    public int getMealCount() { return mealCount; }
    public long getTotalWaitTime() { return totalWaitTime; }

    public void stop() {
        this.running = false;
    }

    public Thread spawn() {
        Thread t = new Thread(this);
        t.start();
        return t;
    }

    private void log(String msg) {
        // Log com Timestamp e ID [cite: 96, 97, 142]
        System.out.println(LocalTime.now().format(TIME_FORMATTER) + " [Filosofo-" + id + "] " + msg);
    }

    @Override
    public void run() {
        try {
            while (running) {
                think();
                eat();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log("foi interrompido.");
        }
    }

    private void think() throws InterruptedException {
        log("pensando...");

        int duration = Main.PENSANDO_MIN_MS + random.nextInt(Main.PENSANDO_MAX_MS - Main.PENSANDO_MIN_MS + 1);
        Thread.sleep(duration);
    }

    private void eat() throws InterruptedException {

        Semaphore garfoDireita = mesa.garfos.get(id);
        Semaphore garfoEsquerda = mesa.garfos.get((id + 1) % totalFilosofos);

        Semaphore primeiro, segundo;

        if (id == totalFilosofos - 1) {

            primeiro = garfoEsquerda;
            segundo = garfoDireita;
        } else {

            primeiro = garfoDireita;
            segundo = garfoEsquerda;
        }

        log("está com fome. Tentando pegar garfos...");

        long startWait = System.currentTimeMillis();

        // Tenta adquirir o primeiro semáforo
        primeiro.acquire();
        try {
            // Tenta adquirir o segundo semáforo
            segundo.acquire();
            try {
                // Conseguiu ambos
                long waitDuration = System.currentTimeMillis() - startWait;
                totalWaitTime += waitDuration;
                mealCount++;

                log("comendo... (esperou " + waitDuration + "ms)");


                int duration = Main.COMENDO_MIN_MS + random.nextInt(Main.COMENDO_MAX_MS - Main.COMENDO_MIN_MS + 1);
                Thread.sleep(duration);
            } finally {
                log("soltando segundo garfo...");
                segundo.release();
            }
        } finally {
            log("soltando primeiro garfo...");
            primeiro.release();
        }
    }
}