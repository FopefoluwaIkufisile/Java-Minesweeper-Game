/*
 * COMP 1010 SECTION [A01]
 * INSTRUCTOR: [Raquel Thiessen]
 * STUDENT NUMBER: [008051981]
 * AUTHOR: [Ikufisile Fopefoluwa]
 * ASSIGNMENT: [5]
 * QUESTION: [1]
 * 
 * PURPOSE: [This Program implements a Minesweeper game where players must avoid hidden mines]
 */

import java.util.Random;
import java.util.Scanner;

public class IkufisileFopefoluwaA5Q1 {

    // Game state variables
    static boolean gameEnded = false;
    static boolean gameWon = false;

    // Game board dimensions (10 rows x 12 columns by default)
    // I know it was mentioned in the question1, to use a constants
    // I had to make it a variable because it changes after the game is won.
    static int numRows = 8;
    static int numColumns = 5;

    // Mine configuration (10 mines by default)
    static int maxMines = 10;
    static int[] mineXCoordinates = new int[maxMines]; // Row positions
    static int[] mineYCoordinates = new int[maxMines]; // Column positions

    // Player guesses tracking
    static int maxGuesses = numRows * numColumns - maxMines;
    static int[] guessX = new int[maxGuesses]; // Guessed row positions
    static int[] guessY = new int[maxGuesses]; // Guessed column positions
    static int guessCount = 0; // Current number of guesses

    // Flag tracking
    static int[] flagX = new int[maxGuesses]; // Flagged row positions
    static int[] flagY = new int[maxGuesses]; // Flagged column positions
    static int flagCount = 0; // Current number of flags

    // Current position variables
    static int rowNumber = 0;
    static int columnNumber = 0;

    // You can use these to debug mode (show mines)
    static boolean showMines = false;

    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);
        generateMines(maxMines);
        drawGameBoard();

        // Main game loop
        while (!gameEnded) {
            promptUserForInput(scan);
            if (!gameEnded) {
                drawGameBoard();
            }
        }
        System.out.println("\nProgram terminated Succesfully");
    }

    /*
     * [This function prompts the user for input]
     * [The function gets its information (parameters) from the main method]
     * [The function does not return anything]
     * [The function validates and processes user commands]
     */
    public static void promptUserForInput(Scanner scan) {
        boolean isValid = false;
        while (!isValid) {
            System.out.print("Please enter g to make a guess, f to place a flag, or q to quit: ");
            String userInput = scan.nextLine();
            isValid = validateUserInput(userInput, scan);
        }
    }

    /*
     * [This function prompts for and validates row/column input]
     * [The function gets its information (parameters) from
     * processGInput/processFInput]
     * [The function does not return anything]
     * [The function sets rowNumber and columnNumber based on valid user input]
     */
    public static void askForRowAndColumn(Scanner scan) {
        boolean isValidRow = false;
        while (!isValidRow) {
            System.out.print("Please enter the row number: ");
            String rowString = scan.nextLine();
            if (rowString.length() < 1) {
                System.out.println("Please enter a number");
            } else {
                char character = rowString.charAt(0);
                if (!Character.isDigit(character)) {
                    System.out.println("Please input a valid number");
                } else {
                    rowNumber = Integer.parseInt(rowString);
                    if (rowNumber > numRows - 1) {
                        System.out.println("Please enter a number within range");
                    } else {
                        isValidRow = true;
                    }
                }
            }
        }

        boolean isValidColumn = false;
        while (!isValidColumn) {
            System.out.print("Please enter the column number: ");
            String columnString = scan.nextLine();
            if (columnString.length() < 1) {
                System.out.println("Please enter a number");
            } else {
                char character = columnString.charAt(0);
                if (!Character.isDigit(character)) {
                    System.out.println("Please input a valid number");
                } else {
                    columnNumber = Integer.parseInt(columnString);
                    if (columnNumber > numColumns - 1) {
                        System.out.println("Please enter a number within range");
                    } else {
                        isValidColumn = true;
                    }
                }
            }
        }
    }

    /*
     * [This function processes guess input ('g' command)]
     * [The function gets its information (parameters) from validateUserInput]
     * [The function does not return anything]
     * [The function handles mine detection, win conditions, and guess recording]
     */
    public static void processGInput(Scanner scan) {
        askForRowAndColumn(scan);

        // Check for win condition (all non-mine cells guessed)
        if (guessCount == maxGuesses - 1) {
            System.out.println("Yay!! Game Won!");
            showMines = true;
            gameWon = true;
            drawGameBoard();
            processRestart(scan);
            return;
        }

        // Check if guessed position contains a mine
        for (int i = 0; i < maxMines; i++) {
            if (mineXCoordinates[i] == columnNumber && mineYCoordinates[i] == rowNumber) {
                System.out.println("You landed on a mine");
                showMines = true;
                drawGameBoard();
                processRestart(scan);
                return;
            }
        }

        // Check for duplicate guesses
        for (int i = 0; i < guessCount; i++) {
            if (guessX[i] == columnNumber && guessY[i] == rowNumber) {
                System.out.println("Duplicate guess");
                return;
            }
        }

        // Record new guess
        guessX[guessCount] = columnNumber;
        guessY[guessCount] = rowNumber;
        guessCount++;
        System.out.println("New Guess Recorded");
    }

    /*
     * [This function processes flag input ('f' command)]
     * [The function gets its information (parameters) from validateUserInput]
     * [The function does not return anything]
     * [The function handles flag placement/removal and validation]
     */
    public static void processFInput(Scanner scan) {
        askForRowAndColumn(scan);

        // Check flag limit
        if (flagCount == maxGuesses) {
            System.out.println("No more flags available!, you have to guess");
            return;
        }

        // Check if position has been guessed
        for (int i = 0; i < guessCount; i++) {
            if (guessX[i] == columnNumber && guessY[i] == rowNumber) {
                System.out.println("That cell has already been guessed. No flag set!");
                return;
            }
        }

        // Check if position is already flagged (toggle flag)
        for (int i = 0; i < flagCount; i++) {
            if (flagX[i] == columnNumber && flagY[i] == rowNumber) {
                flagX[i] = -1;
                flagY[i] = -1;
                System.out.println("Flag removed");
                return;
            }
        }

        // Record new flag
        flagX[flagCount] = columnNumber;
        flagY[flagCount] = rowNumber;
        flagCount++;
        System.out.println("New Flag Recorded");
    }

    /*
     * [This function processes quit input ('q' command)]
     * [The function gets its information (parameters) from validateUserInput]
     * [The function does not return anything]
     * [The function initiates the restart/quit prompt]
     */
    public static void processQInput(Scanner scan) {
        processRestart(scan);
    }

    /*
     * [This function handles game restart/quit prompts]
     * [The function gets its information (parameters) from
     * processGInput/processQInput]
     * [The function does not return anything]
     * [The function resets game state or ends game based on user choice]
     */
    public static void processRestart(Scanner scan) {
        boolean isValid = false;
        String yesOrNo = "";
        while (!isValid) {
            System.out.print("Would you like to play again? (y/n)? ");
            yesOrNo = scan.nextLine();

            if (yesOrNo.equalsIgnoreCase("y") || yesOrNo.equalsIgnoreCase("n")) {
                isValid = true;
            } else {
                System.out.println("Invalid answer ");
            }
        }

        if (processRestartPrompt(yesOrNo) == 1) {
            // Reset game for new round
            if (gameWon) {
                adjustGameStates(); // Increase difficulty if player won
            }
            generateMines(maxMines);
            resetGuesses();
            resetFlags();
            showMines = false;
            gameWon = false;
        } else {
            gameEnded = true;
        }
    }

    /*
     * [This function resets game state variables]
     * [The function gets its information (parameters) from processRestart]
     * [The function does not return anything]
     * [The function increases difficulty by expanding board and adding more mines]
     */
    public static void adjustGameStates() {
        numRows += 2; // Increase rows for next game
        numColumns += 2; // Increase columns for next game
        maxMines += 10; // Add more mines for next game
        mineXCoordinates = new int[maxMines];
        mineYCoordinates = new int[maxMines];
        guessX = new int[maxGuesses];
        guessY = new int[maxGuesses];
        flagX = new int[maxGuesses];
        flagY = new int[maxGuesses];
        guessCount = 0;
        flagCount = 0;
        rowNumber = 0;
        columnNumber = 0;
    }

    /*
     * [This function resets guess tracking arrays]
     * [The function gets its information (parameters) from processRestart]
     * [The function does not return anything]
     * [The function clears all previous guesses]
     */
    public static void resetGuesses() {
        for (int i = 0; i < maxGuesses; i++) {
            guessX[i] = -1;
            guessY[i] = -1;
        }
        guessCount = 0;
    }

    /*
     * [This function resets flag tracking arrays]
     * [The function gets its information (parameters) from processRestart]
     * [The function does not return anything]
     * [The function clears all previous flags]
     */
    public static void resetFlags() {
        for (int i = 0; i < maxGuesses; i++) {
            flagX[i] = -1;
            flagY[i] = -1;
        }
        flagCount = 0;
    }

    /*
     * [This function validates user input commands]
     * [The function gets its information (parameters) from promptUserForInput]
     * [The function returns a boolean indicating input validity]
     * [The function processes valid commands (g, f, q) and rejects invalid ones]
     */
    public static boolean validateUserInput(String input, Scanner scan) {
        boolean isValid = true;
        if (input.length() > 1 || input.length() == 0) {
            return false;
        }
        char currentChar = input.charAt(0);
        switch (currentChar) {
            case 'g': // Guess command
                processGInput(scan);
                break;
            case 'f': // Flag command
                processFInput(scan);
                break;
            case 'q': // Quit command
                processQInput(scan);
                break;
            default:
                isValid = false;
                break;
        }
        return isValid;
    }

    /*
     * [This function draws the game board]
     * [The function gets its information (parameters) from main/processGInput]
     * [The function does not return anything]
     * [The function displays the current game state with mines, flags, and revealed
     * cells]
     */
    public static void drawGameBoard() {
        // Print column headers
        for (int i = 0; i < numColumns; i++) {
            System.out.printf("%10d", i);
        }
        System.out.println();

        // Draw each row
        for (int i = 0; i < numRows; i++) {
            System.out.printf("%-9d", i); // Print row number

            // Draw each cell in the row
            for (int j = 0; j < numColumns; j++) {
                // Check if cell contains a mine
                boolean isMine = false;
                for (int k = 0; k < maxMines; k++) {
                    if (j == mineXCoordinates[k] && i == mineYCoordinates[k]) {
                        isMine = true;
                        break;
                    }
                }

                // Check if cell has been guessed
                boolean isGuessed = false;
                for (int g = 0; g < guessCount; g++) {
                    if (guessX[g] == j && guessY[g] == i) {
                        isGuessed = true;
                    }
                }

                // Check if cell is flagged
                boolean isFlagged = false;
                for (int l = 0; l < flagCount; l++) {
                    if (flagX[l] == j && flagY[l] == i) {
                        isFlagged = true;
                    }
                }

                // Determine what to display for this cell
                if (isMine && showMines) {
                    System.out.printf("%-10s", "X"); // Show mine (when revealed)
                } else if (isGuessed) {
                    // Calculate adjacent mines count
                    int mineCount = 0;
                    for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
                        for (int colOffset = -1; colOffset <= 1; colOffset++) {
                            int neighborRow = i + rowOffset;
                            int neighborCol = j + colOffset;
                            boolean isCurrentCell = (rowOffset == 0 && colOffset == 0);

                            if (!isCurrentCell) {
                                boolean isInBounds = neighborRow >= 0 && neighborRow < numRows &&
                                        neighborCol >= 0 && neighborCol < numColumns;
                                if (isInBounds) {
                                    for (int m = 0; m < maxMines; m++) {
                                        if (mineXCoordinates[m] == neighborCol && mineYCoordinates[m] == neighborRow) {
                                            mineCount++;
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    System.out.printf("%-10d", mineCount); // Show adjacent mines count
                } else if (isFlagged) {
                    System.out.printf("%-10s", "F"); // Show flag
                } else {
                    System.out.printf("%-10s", "."); // Show unrevealed cell
                }
            }
            System.out.println();
        }
    }

    /*
     * [This function processes the restart prompt response]
     * [The function gets its information (parameters) from processRestart]
     * [The function returns 1 for yes, -1 for no]
     * [The function interprets the user's restart choice]
     */
    public static int processRestartPrompt(String input) {
        int returnValue = -1;
        if (input.equalsIgnoreCase("y")) {
            returnValue = 1;
        }
        return returnValue;
    }

    /*
     * [This function generates random mine positions]
     * [The function gets its information (parameters) from main/processRestart]
     * [The function does not return anything]
     * [The function places mines randomly ensuring no duplicates]
     */
    public static void generateMines(int numberOfMines) {
        Random rand = new Random();
        int count = 0;

        while (count < numberOfMines) {
            int col = rand.nextInt(numColumns);
            int row = rand.nextInt(numRows);

            int result = insert(mineXCoordinates, mineYCoordinates, count, col, row);
            if (result > count) {
                count++;
            }
        }
    }

    /*
     * [This function searches for a position in coordinate arrays]
     * [The function gets its information (parameters) from insert]
     * [The function returns index if found, -1 if not found]
     * [The function checks if a position already exists in the arrays]
     */
    public static int search(int[] x, int[] y, int n, int col, int row) {
        for (int i = 0; i < n; i++) {
            if (i < x.length && x[i] == col && y[i] == row) {
                return i;
            }
        }
        return -1;
    }

    /*
     * [This function inserts a position into coordinate arrays]
     * [The function gets its information (parameters) from generateMines]
     * [The function returns new count if inserted, original count if not]
     * [The function adds new positions while preventing duplicates]
     */
    public static int insert(int[] x, int[] y, int n, int col, int row) {
        if (search(x, y, n, col, row) == -1 && n < x.length) {
            x[n] = col;
            y[n] = row;
            return n + 1;
        }
        return n;
    }
}