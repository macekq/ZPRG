import java.util.Random;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class Sudoku {

    public int[][] SUDOKU = new int[9][9];
    public int[][] userView = new int[9][9];
    public int[][] castecnaSudoku = new int[9][9];

    private final int[] numArr = {1, 2, 3, 4, 5, 6, 7, 8, 9};
    private final Random random = new Random();
    /*
    public int[][] userView = {
        {5, 0, 1, 9, 7, 4, 6, 3, 8},
        {3, 0, 7, 8, 1, 6, 5, 2, 9},
        {9, 6, 8, 5, 3, 2, 4, 7, 1},
        {4, 8, 5, 7, 2, 9, 3, 1, 6},
        {2, 9, 6, 1, 4, 3, 7, 8, 5},
        {7, 1, 3, 6, 5, 8, 2, 9, 4},
        {8, 7, 2, 4, 9, 5, 1, 6, 3},
        {6, 3, 4, 2, 8, 1, 9, 5, 7},
        {1, 5, 9, 3, 6, 7, 8, 4, 2}
    };
    public int[][] userView = {
        {5, 2, 1, 9, 7, 4, 6, 3, 8},
        {3, 4, 7, 8, 1, 6, 5, 2, 9},
        {9, 6, 8, 5, 3, 2, 4, 7, 1},
        {4, 8, 5, 7, 2, 9, 3, 1, 6},
        {2, 9, 6, 1, 4, 3, 7, 8, 5},
        {7, 1, 3, 6, 5, 8, 2, 9, 4},
        {8, 7, 2, 4, 9, 5, 1, 6, 3},
        {6, 3, 4, 2, 8, 1, 9, 5, 7},
        {1, 5, 9, 3, 6, 7, 8, 4, 2}
    };
    */
    public Sudoku() {

        this.vypln(0);
        this.printPole(this.SUDOKU);

        this.userView = this.SUDOKU;

        if(this.spravneVypneno()) System.out.println("spravne vyplneno");
        else System.out.println("spatne vyplneno");

        this.castecnaSudoku = this.SUDOKU;

        this.removeBasedOnDifficulty(0);
        this.printPole(this.castecnaSudoku);
    }
    //vyplnovani prazneho pole moznym resenim:
    //================================================================
    public boolean vypln(int pozice) {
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
    //================================================================

    //mazani policek podle obtiznosti:
    //================================================================

    public void removeBasedOnDifficulty(int difficulty){ //difficulty: 0-easy 1-medium 2-hard
        int pocetMazanychPolicek = 40+difficulty*6;

        int randX, randY;
        for(int i = 0; i<pocetMazanychPolicek; i++){

            do{
                randX = random.nextInt(9);
                randY = random.nextInt(9);
            }while(castecnaSudoku[randY][randX] == 0);

            castecnaSudoku[randY][randX] = 0;
        }
    }
    //================================================================

    //kontrola spravneho reseni sudoku:
    //================================================================
    public boolean spravneVypneno(){
        //radky
        for(int y = 0; y<9; y++){
            if(obsahujeRadekHodnotu2x(userView[y])) return false;
        }
        //sloupce
        for(int x = 0; x<9; x++){
            if(obsahujeSloupecHodnotu2x(userView, x)) return false;
        }
        for(int y = 0; y<userView.length; y+=3){

            for(int x = 0; x< userView.length; x+=3){

                if(obsahujeCast2dPoleHodnotu2x(userView, x, x+3, y, y+3)) return false;
            }
        }
        return true;
    }

    //metody pro kontrolu spravnosti
    private boolean obsahujeRadekHodnotu2x(int[] radek){

        int[] pocty = new int[10];

        for(int i : radek){
            pocty[i]++;
        }
        for(int i = 1; i < pocty.length; i++){
            if(pocty[i] > 1) return true;
        }
        //System.out.println("radky: " + Arrays.toString(pocty));
        if(pocty[0] > 0) return true;
        return false;
    }
    private boolean obsahujeSloupecHodnotu2x(int[][] pole, int x){

        int[] pocty = new int[10];

        for(int y = 0; y<pole.length; y++){
            pocty[pole[y][x]]++;
        }
        for(int i = 1; i < pocty.length; i++){
            if(pocty[i] > 1) return true;
        }
        //System.out.println("sloupce: " + Arrays.toString(pocty));
        if(pocty[0] > 0) return true;
        return false;
    }
    private boolean obsahujeCast2dPoleHodnotu2x(int[][] pole, int startX, int endX, int startY, int endY){

        int[] pocty = new int[10];

        for(int y = startY; y<endY; y++){
            for(int x = startX; x<endX; x++){

                pocty[userView[y][x]]++;
            }
        }
        for(int i = 1; i<pocty.length; i++){
            if(pocty[i] > 1) return true;
        }
        //System.out.println("3x3: " + Arrays.toString(pocty));
        if(pocty[0] > 0) return true;
        return false;
    }
    //================================================================

    public void printPole(int[][] pole) {
        for (int[] radek : pole) {
            System.out.println(Arrays.toString(radek));
        }
    }
}