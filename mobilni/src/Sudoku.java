import java.util.Random;

public class Sudoku{

    Random random = new Random();

    int[][] pole3x3 = {
            {0,0,0},
            {0,0,0},
            {0,0,0}
    };
    int[][] pole9x9 = {
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0}
    };

    public Sudoku(){
        vygenerujPole();
    }
    public void vygenerujPole(){
        int randomNum;

        //3*3
        for(int y = 0; y<3; y++){
            for(int x = 0; x<3; x++){

                do{
                    randomNum = random.nextInt(9)+1;
                }while(obsahuje2dPoleHodnotu(pole9x9, randomNum));
                pole9x9[y][x] = randomNum;
            }
        }
        //6*3
        for(int y = 0; y<3; y++){
            for(int x = 3; x<6; x++){

                do{
                    randomNum = random.nextInt(9)+1;
                }while(
                        obsahujeCast2dPoleHodnotu(pole9x9, randomNum, 3, 0, 6, 3) ||
                        obsahujeRadekHodnotu(pole9x9[y], randomNum)
                );
                pole9x9[y][x] = randomNum;
            }
        }
        //9*3
        for(int y = 0; y<3; y++){
            for(int x = 6; x<9; x++){

                do{
                    randomNum = random.nextInt(9)+1;
                }while(
                        obsahujeCast2dPoleHodnotu(pole9x9, randomNum, 6, 0, 9, 3) ||
                                obsahujeRadekHodnotu(pole9x9[y], randomNum)
                );
                pole9x9[y][x] = randomNum;
            }
        }
        printPole(pole9x9);
        //==================================================
        System.out.println("2 ==============================");

        for(int y = 3; y<6; y++){
            for(int x = 0; x<3; x++){

                do{
                    randomNum = random.nextInt(9)+1;
                }while(obsahujeSloupecHodnotu(pole9x9, x, randomNum) || obsahujeCast2dPoleHodnotu(pole9x9, randomNum, 0, 3, 3, 6));
                pole9x9[y][x] = randomNum;
            }
        }
        for(int y = 3; y<6; y++){
            for(int x = 3; x<6; x++){

                do{
                    randomNum = random.nextInt(9)+1;
                }while(obsahujeSloupecHodnotu(pole9x9, x, randomNum) ||
                        obsahujeCast2dPoleHodnotu(pole9x9, randomNum, 3, 3, 6, 6) ||
                        obsahujeRadekHodnotu(pole9x9[y], randomNum)
                );
                pole9x9[y][x] = randomNum;
            }
        }
        printPole(pole9x9);

    }
    private void printPole(int[][] pole){
        for(int y = 0; y<pole.length; y++){
            for(int x = 0; x<pole[0].length; x++){
                System.out.print(pole[y][x] + ", ");
            }
            System.out.println();
        }
    }
    private boolean obsahuje2dPoleHodnotu(int[][] pole, int hodnota){
        for(int y = 0; y<pole.length; y++){
            for(int x = 0; x<pole[0].length; x++){

                if(pole[y][x] == hodnota) return true;
            }
        }
        return false;
    }
    private boolean obsahujeRadekHodnotu(int[] radek, int hodnota){
        for(int i : radek){
            if(i == hodnota) return true;
        }
        return false;
    }
    private boolean obsahujeSloupecHodnotu(int[][] pole, int x, int hodnota){
        for(int y = 0; y<pole.length; y++){
            if(pole[y][x] == hodnota) return true;
        }
        return false;
    }
    private boolean obsahujeCast2dPoleHodnotu(int[][] pole, int hodnota, int startX, int startY, int endX, int endY){

        for(int y = startY; y<endY; y++){
            for(int x = startX; x<endX; x++){

                if(pole[y][x] == hodnota) return true;
            }
        }
        return false;
    }
}
