package porazdeljeno;

import mpi.MPI;

public class StrassenPorazdeljeno {

    public static int[][] strassenMPI(int[][] A, int[][] B, int rank, int size, int n) {
        int half = n / 2;
        if(half * 2 != n){
            half++;
        }

        int[][] C = null;

        if (rank == 0) {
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
                    A11[i][j] = (i < n && j < n) ? A[i][j] : 0;
                    A12[i][j] = (i < n && j + half < n) ? A[i][j + half] : 0;
                    A21[i][j] = (i + half < n && j < n) ? A[i + half][j] : 0;
                    A22[i][j] = (i + half < n && j + half < n) ? A[i + half][j + half] : 0;

                    B11[i][j] = (i < n && j < n) ? B[i][j] : 0;
                    B12[i][j] = (i < n && j + half < n) ? B[i][j + half] : 0;
                    B21[i][j] = (i + half < n && j < n) ? B[i + half][j] : 0;
                    B22[i][j] = (i + half < n && j + half < n) ? B[i + half][j + half] : 0;
                }
            }

            //razdelimo operacije matrik M1,...,M7 na leve in desne dele
            int[][] L1 = Operacije.add(A11, A22);
            int[][] R1 = Operacije.add(B11, B22);

            int[][] L2 = Operacije.add(A21, A22);
            int[][] R2 = B11;

            int[][] L3 = A11;
            int[][] R3 = Operacije.subtract(B12, B22);

            int[][] L4 = A22;
            int[][] R4 = Operacije.subtract(B21, B11);

            int[][] L5 = Operacije.add(A11, A12);
            int[][] R5 = B22;

            int[][] L6 = Operacije.subtract(A21, A11);
            int[][] R6 = Operacije.add(B11, B12);

            int[][] L7 = Operacije.subtract(A12, A22);
            int[][] R7 = Operacije.add(B21, B22);

            //posaljemo workerima da nam izracunajo matrike M1,...,M7
            for (int i = 0; i < half; i++) {
                MPI.COMM_WORLD.Send(L1[i], 0, half, MPI.INT, 1, 0);
                MPI.COMM_WORLD.Send(R1[i], 0, half, MPI.INT, 1, 1);

                MPI.COMM_WORLD.Send(L2[i], 0, half, MPI.INT, 2, 0);
                MPI.COMM_WORLD.Send(R2[i], 0, half, MPI.INT, 2, 1);

                MPI.COMM_WORLD.Send(L3[i], 0, half, MPI.INT, 3, 0);
                MPI.COMM_WORLD.Send(R3[i], 0, half, MPI.INT, 3, 1);

                MPI.COMM_WORLD.Send(L4[i], 0, half, MPI.INT, 4, 0);
                MPI.COMM_WORLD.Send(R4[i], 0, half, MPI.INT, 4, 1);

                MPI.COMM_WORLD.Send(L5[i], 0, half, MPI.INT, 5, 0);
                MPI.COMM_WORLD.Send(R5[i], 0, half, MPI.INT, 5, 1);

                MPI.COMM_WORLD.Send(L6[i], 0, half, MPI.INT, 6, 0);
                MPI.COMM_WORLD.Send(R6[i], 0, half, MPI.INT, 6, 1);

                MPI.COMM_WORLD.Send(L7[i], 0, half, MPI.INT, 7, 0);
                MPI.COMM_WORLD.Send(R7[i], 0, half, MPI.INT, 7, 1);
            }

            int[][] M1 = new int[half][half];
            int[][] M2 = new int[half][half];
            int[][] M3 = new int[half][half];
            int[][] M4 = new int[half][half];
            int[][] M5 = new int[half][half];
            int[][] M6 = new int[half][half];
            int[][] M7 = new int[half][half];

            //prihvatimo rezultate izracunatih M1,...,M7
            for (int i = 0; i < half; i++) {
                MPI.COMM_WORLD.Recv(M1[i], 0, half, MPI.INT, 1, 2);
                MPI.COMM_WORLD.Recv(M2[i], 0, half, MPI.INT, 2, 2);
                MPI.COMM_WORLD.Recv(M3[i], 0, half, MPI.INT, 3, 2);
                MPI.COMM_WORLD.Recv(M4[i], 0, half, MPI.INT, 4, 2);
                MPI.COMM_WORLD.Recv(M5[i], 0, half, MPI.INT, 5, 2);
                MPI.COMM_WORLD.Recv(M6[i], 0, half, MPI.INT, 6, 2);
                MPI.COMM_WORLD.Recv(M7[i], 0, half, MPI.INT, 7, 2);
            }


            int[][] C11 = Operacije.subtract(Operacije.add(Operacije.add(M1, M4), M7), M5);
            int[][] C12 = Operacije.add(M3, M5);
            int[][] C21 = Operacije.add(M2, M4);
            int[][] C22 = Operacije.subtract(Operacije.add(Operacije.add(M1, M3), M6), M2);

            C = new int[n][n];
            for (int i = 0; i < half; i++) {
                for (int j = 0; j < half; j++) {
                    if (i < n && j < n) C[i][j] = C11[i][j];
                    if (i < n && j + half < n) C[i][j + half] = C12[i][j];
                    if (i + half < n && j < n) C[i + half][j] = C21[i][j];
                    if (i + half < n && j + half < n) C[i + half][j + half] = C22[i][j];
                }
            }

        } else {

            int[][] L = new int[half][half];
            int[][] R = new int[half][half];

            //prihvatimo leve in desne matrike
            for (int i = 0; i < half; i++) {
                MPI.COMM_WORLD.Recv(L[i], 0, half, MPI.INT, 0, 0);
                MPI.COMM_WORLD.Recv(R[i], 0, half, MPI.INT, 0, 1);
            }

            //naredimo matrike M
            int[][] M = Operacije.StrassenSequential(L, R);
            //posaljemo nazaj izracunate matrike M
            for (int i = 0; i < half; i++) {
                MPI.COMM_WORLD.Send(M[i], 0, half, MPI.INT, 0, 2);
            }
        }

        return C;
    }

}
