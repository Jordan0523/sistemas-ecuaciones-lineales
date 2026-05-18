import java.util.Scanner;

public class SistemasLineales {

    static final double EPSILON = 1e-10;

    // Sistema del proyecto (4 variables: w, x, y, z)
    static final double[][] A_PROYECTO = {
        {3, 2, 1, 4},
        {2, 1, 3, 2},
        {1, 3, 2, 1},
        {1, 2, 1, 2}
    };
    static final double[] B_PROYECTO = {110, 90, 85, 95};
    static final String[] VARS_PROYECTO = {"w", "x", "y", "z"};

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        pantallaInicial();

        boolean salir = false;
        while (!salir) {
            menuPrincipal();
            int op = leerEntero(sc, "Seleccione una opcion: ", 1, 3);

            switch (op) {
                case 1 -> resolverProyecto(sc);
                case 2 -> resolverPersonalizado(sc);
                case 3 -> salir = true;
            }
        }

        System.out.println("\nSaliendo del programa...");
        System.out.println("Programa finalizado correctamente.");
        System.out.println("Gracias por utilizar el sistema.");
    }

    // Opcion 1: sistema del proyecto con variables fijas
    static void resolverProyecto(Scanner sc) {
        mostrarSistemaProyecto();
        mostrarMatrizAumentada(A_PROYECTO, B_PROYECTO, 4, VARS_PROYECTO);
        menuMetodos(sc, A_PROYECTO, B_PROYECTO, 4, VARS_PROYECTO);
    }

    // Opcion 2: sistema personalizado ingresado por el usuario
    static void resolverPersonalizado(Scanner sc) {
        int n = leerEntero(sc, "\nNumero de variables (2 a 5): ", 2, 5);

        String[] vars = generarNombres(n);
        double[][] A = leerMatriz(sc, n, vars);
        double[] b   = leerVector(sc, n);

        mostrarSistemaPersonalizado(A, b, n, vars);
        mostrarMatrizAumentada(A, b, n, vars);
        menuMetodos(sc, A, b, n, vars);
    }

    // Submenu de metodos
    static void menuMetodos(Scanner sc, double[][] A, double[] b, int n, String[] vars) {
        boolean volver = false;
        while (!volver) {
            separador();
            centrar("METODOS DISPONIBLES");
            separador();
            System.out.println("1. Metodo de Gauss-Jordan");
            System.out.println("2. Metodo de la Inversa");
            System.out.println("3. Volver al menu principal");
            separador();
            int op = leerEntero(sc, "Seleccione una opcion: ", 1, 3);

            switch (op) {
                case 1 -> gaussJordan(A, b, n, vars);
                case 2 -> metodoInversa(A, b, n, vars);
                case 3 -> volver = true;
            }
        }
    }

    // Gauss-Jordan
    static void gaussJordan(double[][] A, double[] b, int n, String[] vars) {
        separador();
        centrar("METODO DE GAUSS-JORDAN");
        separador();

        double[][] M = matrizAumentada(A, b, n);

        System.out.println("Matriz inicial:");
        printMatriz(M, n);

        for (int col = 0; col < n; col++) {
            int piv = buscarPivote(M, col, n);

            if (Math.abs(M[piv][col]) < EPSILON) {
                System.out.println("ERROR: Sistema singular, no existe solucion unica.");
                return;
            }

            if (piv != col) {
                swapFilas(M, col, piv, n + 1);
            }

            System.out.println("Paso " + (col + 1) + ":");
            System.out.println("Normalizando fila " + (col + 1));

            double p = M[col][col];
            for (int j = col; j <= n; j++) M[col][j] /= p;
            printMatriz(M, n);

            System.out.println("Eliminando elementos de la columna " + (col + 1));
            for (int f = 0; f < n; f++) {
                if (f != col && Math.abs(M[f][col]) > EPSILON) {
                    double factor = M[f][col];
                    for (int j = col; j <= n; j++) M[f][j] -= factor * M[col][j];
                }
            }
            printMatriz(M, n);
        }

        double[] x = new double[n];
        for (int i = 0; i < n; i++) x[i] = M[i][n];

        mostrarResultados("Gauss-Jordan", x, n, vars);
    }

    // Metodo de la Inversa
    static void metodoInversa(double[][] A, double[] b, int n, String[] vars) {
        separador();
        centrar("METODO DE LA INVERSA");
        separador();

        double[][] M = new double[n][2 * n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) M[i][j] = A[i][j];
            M[i][n + i] = 1.0;
        }

        for (int col = 0; col < n; col++) {
            int piv = buscarPivoteDoble(M, col, n);

            if (Math.abs(M[piv][col]) < EPSILON) {
                System.out.println("ERROR: La matriz no es invertible.");
                return;
            }

            if (piv != col) swapFilas(M, col, piv, 2 * n);

            double p = M[col][col];
            for (int j = 0; j < 2 * n; j++) M[col][j] /= p;

            for (int f = 0; f < n; f++) {
                if (f != col && Math.abs(M[f][col]) > EPSILON) {
                    double factor = M[f][col];
                    for (int j = 0; j < 2 * n; j++) M[f][j] -= factor * M[col][j];
                }
            }
        }

        double[][] inv = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                inv[i][j] = M[i][n + j];

        System.out.println("Matriz inversa obtenida:");
        printMatrizCuadrada(inv, n);

        double[] x = multMV(inv, b, n);
        mostrarResultados("Metodo de la Inversa", x, n, vars);
    }

    // Pantallas de presentacion

    static void pantallaInicial() {
        System.out.println();
        separador();
        centrar("RESOLUCION DE SISTEMAS DE ECUACIONES");
        centrar("METODOS NUMERICOS");
        separador();
        System.out.println("Metodos implementados:");
        System.out.println("- Metodo de Gauss-Jordan");
        System.out.println("- Metodo de la Inversa");
        separador();
    }

    static void menuPrincipal() {
        centrar("MENU PRINCIPAL");
        separador();
        System.out.println("1. Resolver sistema del proyecto");
        System.out.println("2. Ingresar sistema personalizado");
        System.out.println("3. Salir");
        separador();
    }

    static void mostrarSistemaProyecto() {
        separador();
        centrar("SISTEMA DE ECUACIONES");
        separador();
        System.out.println("3w + 2x +  y + 4z = 110");
        System.out.println("2w +  x + 3y + 2z =  90");
        System.out.println(" w + 3x + 2y +  z =  85");
        System.out.println(" w + 2x +  y + 2z =  95");
    }

    static void mostrarSistemaPersonalizado(double[][] A, double[] b, int n, String[] vars) {
        separador();
        centrar("SISTEMA DE ECUACIONES");
        separador();
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                double c = A[i][j];
                if (j == 0) {
                    sb.append(String.format("%.0f%s", c, vars[j]));
                } else {
                    sb.append(c >= 0
                        ? String.format(" + %.0f%s", c, vars[j])
                        : String.format(" - %.0f%s", Math.abs(c), vars[j]));
                }
            }
            sb.append(String.format(" = %.0f", b[i]));
            System.out.println(sb);
        }
    }

    static void mostrarMatrizAumentada(double[][] A, double[] b, int n, String[] vars) {
        separador();
        centrar("MATRIZ AUMENTADA");
        separador();
        for (int i = 0; i < n; i++) {
            System.out.print("[");
            for (int j = 0; j < n; j++) System.out.printf(" %8.2f", A[i][j]);
            System.out.printf(" | %8.2f ]%n", b[i]);
        }
    }

    static void mostrarResultados(String metodo, double[] x, int n, String[] vars) {
        separador();
        centrar("RESULTADOS FINALES");
        separador();
        System.out.println("Metodo utilizado: " + metodo);
        for (int i = 0; i < n; i++)
            System.out.printf("%s = %.4f%n", vars[i], x[i]);
        separador();
    }

    // Impresion de matrices

    static void printMatriz(double[][] M, int n) {
        for (int i = 0; i < n; i++) {
            System.out.print("[");
            for (int j = 0; j < n; j++) System.out.printf(" %8.2f", M[i][j]);
            System.out.printf(" | %8.2f ]%n", M[i][n]);
        }
        System.out.println();
    }

    static void printMatrizCuadrada(double[][] M, int n) {
        for (int i = 0; i < n; i++) {
            System.out.print("[");
            for (int j = 0; j < n; j++) System.out.printf(" %8.4f", M[i][j]);
            System.out.println(" ]");
        }
        System.out.println();
    }

    // Operaciones matriciales

    static double[][] matrizAumentada(double[][] A, double[] b, int n) {
        double[][] M = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) M[i][j] = A[i][j];
            M[i][n] = b[i];
        }
        return M;
    }

    static int buscarPivote(double[][] M, int col, int n) {
        int mejor = col;
        for (int i = col + 1; i < n; i++)
            if (Math.abs(M[i][col]) > Math.abs(M[mejor][col])) mejor = i;
        return mejor;
    }

    static int buscarPivoteDoble(double[][] M, int col, int n) {
        int mejor = col;
        for (int i = col + 1; i < n; i++)
            if (Math.abs(M[i][col]) > Math.abs(M[mejor][col])) mejor = i;
        return mejor;
    }

    static void swapFilas(double[][] M, int f1, int f2, int cols) {
        double[] tmp = M[f1]; M[f1] = M[f2]; M[f2] = tmp;
    }

    static double[] multMV(double[][] M, double[] v, int n) {
        double[] r = new double[n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                r[i] += M[i][j] * v[j];
        return r;
    }

    // Entrada de datos

    static double[][] leerMatriz(Scanner sc, int n, String[] vars) {
        double[][] A = new double[n][n];
        System.out.printf("%nCoeficientes de A (%dx%d):%n", n, n);
        for (int i = 0; i < n; i++) {
            System.out.printf("Ecuacion %d:%n", i + 1);
            for (int j = 0; j < n; j++)
                A[i][j] = leerDouble(sc, String.format("  %s: ", vars[j]));
        }
        return A;
    }

    static double[] leerVector(Scanner sc, int n) {
        double[] b = new double[n];
        System.out.println("\nTerminos independientes:");
        for (int i = 0; i < n; i++)
            b[i] = leerDouble(sc, String.format("  b%d: ", i + 1));
        return b;
    }

    static int leerEntero(Scanner sc, String msg, int min, int max) {
        while (true) {
            System.out.print(msg);
            try {
                int v = Integer.parseInt(sc.next().trim());
                if (v >= min && v <= max) return v;
                System.out.printf("ERROR: Seleccione una opcion valida (%d-%d).%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Debe ingresar un numero valido.");
            }
        }
    }

    static double leerDouble(Scanner sc, String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Double.parseDouble(sc.next().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Debe ingresar un numero valido.");
            }
        }
    }

    // Generador de nombres de variables (x1, x2, ... o w, x, y, z segun n)
    static String[] generarNombres(int n) {
        if (n == 4) return new String[]{"w", "x", "y", "z"};
        String[] nombres = new String[n];
        for (int i = 0; i < n; i++) nombres[i] = "x" + (i + 1);
        return nombres;
    }

    // Utilitarios visuales

    static void separador() {
        System.out.println("==================================================");
    }

    static void centrar(String texto) {
        int ancho = 50;
        int espacios = (ancho - texto.length()) / 2;
        System.out.println(" ".repeat(Math.max(0, espacios)) + texto);
    }
}