import java.util.Random;
import java.util.Arrays;
import java.util.Collections;
public class Sudoku {
    private int[][] SUDOKU = new int[9][9];
    private int[][] userView = new int[9][9];
    private final int[] numArr = {1,2,3,4,5,6,7,8,9};
    public Sudoku() {
        vypln(0);
        printPole(SUDOKU);
        this.userView = this.SUDOKU;

        System.out.println("=========================================");
    }
    private boolean vypln(int pozice) {
        if (pozice == 81) return true;

        int y = pozice / 9;
        int x = pozice % 9;

        Integer[] cisla = {1, 2, 3, 4, 5, 6, 7, 8, 9};
        Collections.shuffle(Arrays.asList(cisla));

        for (int num : cisla) {
            if (lzeVlozit(y, x, num)) {
                SUDOKU[y][x] = num;
                if (vypln(pozice + 1)) return true;
                SUDOKU[y][x] = 0;
            }
        }
        return false;
    }

    private boolean lzeVlozit(int y, int x, int num) {
        for (int i = 0; i < 9; i++) {
            if (SUDOKU[y][i] == num) return false;
            if (SUDOKU[i][x] == num) return false;
        }
        int startY = y / 3 * 3;
        int startX = x / 3 * 3;
        for (int i = startY; i < startY + 3; i++) {
            for (int j = startX; j < startX + 3; j++) {
                if (SUDOKU[i][j] == num) return false;
            }
        }
        return true;
    }

    private void printPole(int[][] pole) {
        for (int[] radek : pole) {
            System.out.println(Arrays.toString(radek));
        }
    }

    public void removeBasedOnDifficulty(int difficulty){


    }
    public boolean zkontolujSpravnost(){
        //radky
        for(int y = 0; y<9; y++){
            if(obsahujeRadekHodnotu2x(userView[y])) return false;
        }

        //sloupce
        for(int x = 0; x<9; x++){

        }
        return true;
    }

    //metody pro kontrolu spravnosti
    private boolean obsahujeRadekHodnotu2x(int[] radek){
        int[] pocty = new int[10];
        for(int i : radek){
            pocty[i]++;
        }
        for(int i = 1; i < pocty.length; i++){ // od 1, nuly se přeskočí
            if(pocty[i] > 1) return true;
        }
        return false;
    }
    private boolean obsahujeSloupecHodnotu2x(Integer[][] pole, int x){
        int[] pocty = new int[10];
        for(int y = 0; )

        for(int y = 0; y<pole.length; y++){
            if(pole[y][x] == hodnota) return true;
        }
        return false;
    }
    private boolean obsahujeCast2dPoleHodnotu(Integer[][] pole, Integer hodnota, int startX, int endX, int startY, int endY){

        for(int y = startY; y<endY; y++){
            for(int x = startX; x<endX; x++){

                if(pole[y][x] == hodnota) return true;
            }
        }
        return false;
    }
}