package paralelno;

public class StrassenParalelno {

    public static int[][] multiply(int[][] A, int[][] B) throws InterruptedException {

        int n = A.length;

        if (n <= 2) {
            return Operacije.normalMultiply(A, B);
        }

        int half = n / 2;
        if(half * 2 != n){
            half++;
        }

        int[][] A11 = new int[half][half];
        int[][] A12 = new int[half][half];
        int[][] A21 = new int[half][half];
        int[][] A22 = new int[half][half];
        int[][] B11 = new int[half][half];
        int[][] B12 = new int[half][half];
        int[][] B21 = new int[half][half];
        int[][] B22 = new int[half][half];

        for (int i = 0; i < half; i++) {
            for (int j = 0; j < half; j++) {
                A11[i][j] = A[i][j];
                A12[i][j] = (j + half < n) ? A[i][j + half] : 0;
                A21[i][j] = (i + half < n) ? A[i + half][j] : 0;
                A22[i][j] = (i + half < n && j + half < n) ? A[i + half][j + half] : 0;
                B11[i][j] = B[i][j];
                B12[i][j] = (j + half < n) ? B[i][j + half] : 0;
                B21[i][j] = (i + half < n) ? B[i + half][j] : 0;
                B22[i][j] = (i + half < n && j + half < n) ? B[i + half][j + half] : 0;
            }
        }

        int[][] M1 = new int[half][half];
        int[][] M2 = new int[half][half];
        int[][] M3 = new int[half][half];
        int[][] M4 = new int[half][half];
        int[][] M5 = new int[half][half];
        int[][] M6 = new int[half][half];
        int[][] M7 = new int[half][half];

        //naredimo 7 niti za vsako mnozenje, nit kot vhodne matrike dobi rezultate operacije nad particijami, ko konca algoritem svoj rezultat shrani v matriko M
        Thread t0 = new Thread(new ParalelniThread(Operacije.add(A11, A22), Operacije.add(B11, B22), M1));
        Thread t1 = new Thread(new ParalelniThread(Operacije.add(A21, A22), B11, M2));
        Thread t2 = new Thread(new ParalelniThread(A11, Operacije.subtract(B12, B22), M3));
        Thread t3 = new Thread(new ParalelniThread(A22, Operacije.subtract(B21, B11), M4));
        Thread t4 = new Thread(new ParalelniThread(Operacije.add(A11, A12), B22, M5));
        Thread t5 = new Thread(new ParalelniThread(Operacije.subtract(A21, A11), Operacije.add(B11, B12), M6));
        Thread t6 = new Thread(new ParalelniThread(Operacije.subtract(A12, A22), Operacije.add(B21, B22), M7));

        t0.start();
        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t5.start();
        t6.start();

        t0.join();
        t1.join();
        t2.join();
        t3.join();
        t4.join();
        t5.join();
        t6.join();

        int[][] C11 = Operacije.subtract(Operacije.add(Operacije.add(M1, M4), M7), M5);
        int[][] C12 = Operacije.add(M3, M5);
        int[][] C21 = Operacije.add(M2, M4);
        int[][] C22 = Operacije.subtract(Operacije.add(Operacije.add(M1, M3), M6), M2);

        int[][] C = new int[n][n];
        for (int i = 0; i < half; i++) {
            for (int j = 0; j < half; j++) {
                C[i][j] = C11[i][j];
                if (j + half < n) C[i][j + half] = C12[i][j];
                if (i + half < n) C[i + half][j] = C21[i][j];
                if (i + half < n && j + half < n) C[i + half][j + half] = C22[i][j];
            }
        }

        return C;

    }

}
