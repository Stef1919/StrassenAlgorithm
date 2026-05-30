package paralelno;

import util.Logger;

public class ParalelniThread extends Thread {

    private int[][] A, B;
    private int[][] result;


    public ParalelniThread(int[][] a, int[][] b, int[][] result) {
        A = a;
        B = b;
        this.result = result;
    }

    @Override
    public void run() {
        try{

            //Logger.log("HELLO FROM THREAD!");
            //vsaka nit naredi rezultat za vhodne matrike(particije katere dobi)
            int[][] threadResult = Operacije.StrassenSequential(A,B);
            for (int i = 0; i < result.length; i++){
                for (int j = 0; j < result[i].length; j++){
                    result[i][j] = threadResult[i][j];
                }
            }

        } catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
