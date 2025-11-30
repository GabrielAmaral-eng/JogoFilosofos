import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

public class Main {

    // Parâmetros simulando o arquivo input.txt [cite: 77-82]
    public static final int CONTAGEM_FILOSOFOS = 5;
    public static final int DURACAO_EXECUCAO_SEG = 20; // O código vai rodar por 20 segundos
    public static final int PENSANDO_MIN_MS = 1000;
    public static final int PENSANDO_MAX_MS = 2200;
    public static final int COMENDO_MIN_MS = 1400;
    public static final int COMENDO_MAX_MS = 1900;

    public static void main(String[] args) {
        try {
            String host = InetAddress.getLocalHost().getHostName();
            System.out.println("Executando em: " + host);
        } catch (UnknownHostException e) {
            System.out.println("Executando em: Desconhecido");
        }

        System.out.println("Jantar dos Cinco Filósofos \n");

        Mesa mesa = new Mesa(CONTAGEM_FILOSOFOS);
        List<Filosofo> filosofos = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < CONTAGEM_FILOSOFOS; i++) {
            Filosofo f = new Filosofo(i, mesa, CONTAGEM_FILOSOFOS);
            filosofos.add(f);
            threads.add(f.spawn());
        }

        try {
            Thread.sleep(DURACAO_EXECUCAO_SEG * 1000L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n--- Tempo esgotado. Encerrando jantar... ---");
        for (Filosofo f : filosofos) {
            f.stop();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Relatório Final Exigido
        System.out.println("\n=== RELATÓRIO FINAL ===");
        System.out.println("Variação utilizada: Quebra de Simetria (Semáforos)");
        for (Filosofo f : filosofos) {
            double avgWait = f.getMealCount() > 0 ? (double) f.getTotalWaitTime() / f.getMealCount() : 0;
            System.out.printf("Filósofo %d: Refeições = %d | Tempo Médio de Espera = %.2f ms%n",
                    f.getId(), f.getMealCount(), avgWait);
        }
    }
}