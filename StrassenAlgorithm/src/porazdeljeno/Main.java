package porazdeljeno;

import mpi.MPI;
import util.LogLevel;
import util.Logger;

import java.io.FileWriter;

public class Main {

    public static void main(String[] args) throws Exception {
        MPI.Init(args);
        int rank = MPI.COMM_WORLD.Rank();
        int size = MPI.COMM_WORLD.Size();

        String csvFileName = System.getProperty("user.dir") + "\\src\\PorazdeljeniRezultat.csv";
        FileWriter writer = new FileWriter(csvFileName);
        writer.append("velikost,"+"cas"+"\n");

        int N = 0;
        while (N<2500){
            N+=500;
            int[][] A = new int[N][N];
            int[][] B = new int[N][N];

            if (rank == 0) {
                A = Operacije.populateMatrix(new int[N][N]);
                B = Operacije.populateMatrix(new int[N][N]);
            }
            long t0 = System.currentTimeMillis();
            int[][] rezultat = StrassenPorazdeljeno.strassenMPI(A, B, rank, size, N);
            long t1 = System.currentTimeMillis() - t0;
            writer.append(N +","+t1+"\n");
            if (rank == 0) {
                Logger.log("Rezultat: "+rezultat[0][0], LogLevel.Warn);
            }
        }

        MPI.Finalize();
        writer.close();
    }

}
