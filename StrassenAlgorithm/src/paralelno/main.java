package paralelno;

import util.LogLevel;
import util.Logger;

import java.io.FileWriter;
import java.io.IOException;

public class main {

    public static void main(String[] args) throws InterruptedException, IOException {

        int N=0;
        String csvFileName = System.getProperty("user.dir") + "\\src\\ParalelniRezultat.csv";
        FileWriter writer = new FileWriter(csvFileName);
        writer.append("velikost,"+"cas"+"\n");
        //delamo dokler N ne postane 2500, ker sekvencni algoritem rabi vec kot 10min za matriko 2500x2500
        while (N<2500) {
            N+=500;
            int[][] A = Operacije.populateMatrix(new int[N][N]);
            int[][] B = Operacije.populateMatrix(new int[N][N]);
            long t0 = System.currentTimeMillis();
            int[][] result = StrassenParalelno.multiply(A, B);
            long t1 = System.currentTimeMillis() - t0;
            //vsak rezultat za N mora biti enak N
            Logger.log("Rezultat: "+result[0][0],LogLevel.Warn);
            writer.append(N +","+t1+"\n");

        }
        writer.close();


    }
}
