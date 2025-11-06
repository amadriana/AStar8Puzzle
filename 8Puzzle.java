import java.util.*;

class Estado implements Comparable<Estado> {
    int[][] tablero;
    int g; // costo real
    int h; // heurística (Manhattan)
    Estado padre;

    Estado(int[][] tablero, int g, Estado padre) {
        this.tablero = tablero;
        this.g = g;
        this.padre = padre;
        this.h = calcularHeuristica(tablero);
    }

    private int calcularHeuristica(int[][] t) {
        int dist = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int val = t[i][j];
                if (val != 0) {
                    int fila = (val - 1) / 3;
                    int col = (val - 1) % 3;
                    dist += Math.abs(i - fila) + Math.abs(j - col);
                }
            }
        }
        return dist;
    }

    @Override
    public int compareTo(Estado o) {
        return (this.g + this.h) - (o.g + o.h);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Estado)) return false;
        return Arrays.deepEquals(tablero, ((Estado) o).tablero);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(tablero);
    }
}

public class AStar8PuzzleAnimado {

    private static final int[][] OBJETIVO = {
        {1, 2, 3},
        {4, 5, 6},
        {7, 8, 0}
    };

    private static final int[][] MOVS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    public static void main(String[] args) throws InterruptedException {
        int[][] inicial = {
            {2, 8, 3},
            {1, 6, 4},
            {7, 0, 5}
        };
        resolver(inicial);
    }

    public static void resolver(int[][] inicial) throws InterruptedException {
        PriorityQueue<Estado> frontera = new PriorityQueue<>();
        Set<Estado> visitados = new HashSet<>();

        Estado inicio = new Estado(inicial, 0, null);
        frontera.add(inicio);

        while (!frontera.isEmpty()) {
            Estado actual = frontera.poll();

            if (Arrays.deepEquals(actual.tablero, OBJETIVO)) {
                mostrarSolucionAnimada(actual);
                return;
            }

            visitados.add(actual);

            for (Estado vecino : generarVecinos(actual)) {
                if (!visitados.contains(vecino)) frontera.add(vecino);
            }
        }

        System.out.println("No se encontró solución.");
    }

    private static List<Estado> generarVecinos(Estado actual) {
        List<Estado> vecinos = new ArrayList<>();
        int[][] t = actual.tablero;

        int f0 = 0, c0 = 0;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (t[i][j] == 0) { f0 = i; c0 = j; }

        for (int[] m : MOVS) {
            int nf = f0 + m[0], nc = c0 + m[1];
            if (nf >= 0 && nf < 3 && nc >= 0 && nc < 3) {
                int[][] nuevo = copiar(t);
                nuevo[f0][c0] = nuevo[nf][nc];
                nuevo[nf][nc] = 0;
                vecinos.add(new Estado(nuevo, actual.g + 1, actual));
            }
        }
        return vecinos;
    }

    private static int[][] copiar(int[][] m) {
        int[][] c = new int[m.length][m[0].length];
        for (int i = 0; i < m.length; i++)
            c[i] = m[i].clone();
        return c;
    }

    private static void mostrarSolucionAnimada(Estado e) throws InterruptedException {
        Stack<Estado> camino = new Stack<>();
        while (e != null) {
            camino.push(e);
            e = e.padre;
        }

        System.out.println("✅ Solución encontrada en " + (camino.size() - 1) + " movimientos:");
        int paso = 0;
        while (!camino.isEmpty()) {
            Estado actual = camino.pop();
            System.out.println("\nPaso " + paso++ + ":");
            imprimir(actual.tablero);
            Thread.sleep(800); // pausa 0.8 segundos entre pasos
        }
        System.out.println("\n🎉 Puzzle resuelto!");
    }

    private static void imprimir(int[][] t) {
        for (int[] fila : t) {
            for (int v : fila) {
                System.out.print((v == 0 ? " " : v) + " ");
            }
            System.out.println();
        }
    }
}
