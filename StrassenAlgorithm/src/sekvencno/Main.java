package sekvencno;

import util.LogLevel;
import util.Logger;

import java.io.FileWriter;
import java.io.IOException;

public class Main {

    //funkcija za popunjavanje matrike z enkami, da bismo lahko preverili rezultat
    public static int[][] populateMatrix(int[][] m){
        for (int i = 0 ; i < m.length; i++){
            for (int j = 0 ; j < m[0].length; j++){
                m[i][j] = 1;
            }
        }
        return m;
    }
    //funkcija za sestevanje dveh matrik
    private static int[][] add(int[][] A, int[][] B) {
        int n = A.length;
        int[][] C = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                C[i][j] = A[i][j] + B[i][j];
            }
        }
        return C;
    }
    //funkcija za odstevanje dveh matrik
    private static int[][] subtract(int[][] A, int[][] B) {
        int n = A.length;
        int[][] C = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                C[i][j] = A[i][j] - B[i][j];
            }
        }
        return C;
    }
    //funkcija za navadno mnozenje dveh matrik
    public static int[][] multiply(int[][] A, int[][] B) {
        int n = A.length;
        int[][] C = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < n; k++) {
                    C[i][j] += A[i][k] * B[k][j];
                }
            }
        }
        return C;
    }

    //funkcija za mnozenje matrik pomocjo Strassen's algoritma
    public static int[][] Strassen(int[][] A, int[][] B) {
        int n = A.length;

        //ce je matrika premajhna naredimo navadno mnozenje matrik
        if (n <= 2) {
            return multiply(A, B);
        }

        //ustvarimo spremenljivko za razdelitev matrik, ker je 69/2=34 pa bomo izgubili eno vrstico
        int half = n / 2;
        if(half * 2 != n){
            half++;
        }

        //ustvarimo particiji A in B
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
                A12[i][j] = (j + half < n) ? A[i][j + half] : 0; // ce je van matrike vpisemo 0
                A21[i][j] = (i + half < n) ? A[i + half][j] : 0;
                A22[i][j] = (i + half < n && j + half < n) ? A[i + half][j + half] : 0;
                B11[i][j] = B[i][j];
                B12[i][j] = (j + half < n) ? B[i][j + half] : 0;
                B21[i][j] = (i + half < n) ? B[i + half][j] : 0;
                B22[i][j] = (i + half < n && j + half < n) ? B[i + half][j + half] : 0;
            }
        }

        //ustvarimo nove matrike, ki jih bomo uporabili da zmanjsamo stevilo mnozenja
       int[][] M1 = Strassen(add(A11, A22), add(B11, B22));
       int[][] M2 = Strassen(add(A21, A22), B11);
      int[][] M3 = Strassen(A11, subtract(B12, B22));
       int[][] M4 = Strassen(A22, subtract(B21, B11));
        int[][] M5 = Strassen(add(A11, A12), B22);
        int[][] M6 = Strassen(subtract(A21, A11), add(B11, B12));
        int[][] M7 = Strassen(subtract(A12, A22), add(B21, B22));

        //kombiniramo matrike mnozenja
        int[][] C11 = subtract(add(add(M1, M4), M7), M5);
        int[][] C12 = add(M3, M5);
        int[][] C21 = add(M2, M4);
        int[][] C22 = subtract(add(add(M1, M3), M6), M2);

        //naredimo matriko za koncni rezultat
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

    public static void main(String[] args) throws IOException {

        int N=0;
        String csvFileName = System.getProperty("user.dir") + "\\src\\SekvencniRezultat.csv";
        FileWriter writer = new FileWriter(csvFileName);
        writer.append("velikost,"+"cas"+"\n");
        boolean t = true;
        while (t) {
            N+=500;
            int[][] A = populateMatrix(new int[N][N]);
            int[][] B = populateMatrix(new int[N][N]);
            long t0 = System.currentTimeMillis();
            int[][] sequential = Strassen(A, B);
            long t1 = System.currentTimeMillis() - t0;
            //vsak rezultat za N mora biti enak N
            Logger.log("Rezultat: "+sequential[0][0],LogLevel.Warn);
            writer.append(N +","+t1+"\n");
            if (t1>=600_000){
                t=false;
            }

        }
        writer.close();

    }

}
