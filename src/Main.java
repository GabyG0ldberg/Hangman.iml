// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.


import java.awt.*;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;


public class Main {

    /**
     * Create the GUI window and show it.  Must be run from the Swing Event Dispatch Thread.
     */
    private static void setupGUI() throws FileNotFoundException {

        GameData.lives = 10;
        String word = GameData.word;
        int length = GameData.word.length();
        String blanks = printBlanks(length);
        StringBuilder sb = new StringBuilder(blanks);
        AtomicReference<String> spacedWord = new AtomicReference<>(blanks.replaceAll(".", "$0 "));
        Set<String> alreadyGuessed = new HashSet<>();


        JFrame window = new JFrame("Hangman");

        // Reminder: Program will exit if all windows have been disposed and no other (non-daemon)
        // threads are still running.
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Fill window with a "box" for laying out next layer of components horizontally.
        Box windowBox = new Box(BoxLayout.Y_AXIS);
        window.add(windowBox);

        // Place a WorldView and a Panel next to each other in the box.
        WorldView worldView = new WorldView();
        windowBox.add(worldView);

        JPanel controlPanel = new JPanel();  // Panel of controls
        windowBox.add(controlPanel);

        JLabel text = new JLabel("Lives: " + GameData.lives);
        text.setFont(new Font("Arial", Font.BOLD, 15));
        controlPanel.add(text);
        controlPanel.add(Box.createRigidArea(new Dimension(60, 0))); // Spacer

        JLabel label = new JLabel("Guess a Letter", SwingConstants.LEFT);
        label.setFont(new Font("Arial", Font.BOLD, 20));
        controlPanel.add(label);
        JTextField nameField = new JTextField(2);
        controlPanel.add(nameField);
        controlPanel.add(Box.createRigidArea(new Dimension(60, 0))); // Spacer

        JLabel wordField = new JLabel(String.valueOf(spacedWord), SwingConstants.CENTER);
        wordField.setFont(new Font("Arial", Font.BOLD, 28));
        controlPanel.add(wordField);

        controlPanel.add(Box.createRigidArea(new Dimension(60, 0))); // Spacer
        var quitButton = new JButton("Quit");
        controlPanel.add(quitButton);
        //When you do System.exit it kills the main thread and window.dispose makes the window go away but the
        //program keeps going
        quitButton.addActionListener(e -> {
            System.exit(1);
        });

        controlPanel.add(Box.createRigidArea(new Dimension(60, 0))); // Spacer
        var restartButton = new JButton("Restart");
        controlPanel.add(restartButton);
        restartButton.addActionListener(e -> {
            SwingUtilities.getWindowAncestor(restartButton).dispose(); // Close current window
            try {
                setupGUI();
            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
        });

        controlPanel.add(Box.createRigidArea(new Dimension(60, 0))); // Spacer
        var playAgain = new JButton("New Game");
        controlPanel.add(playAgain);
        playAgain.addActionListener(e -> {
            SwingUtilities.getWindowAncestor(playAgain).dispose(); // Close current window
            try {
                resetGame();
            } catch (FileNotFoundException ex) {
                throw new RuntimeException(ex);
            }
        });


        controlPanel.add(Box.createRigidArea(new Dimension(60, 0))); // Spacer
        JLabel guessed = new JLabel("Letter's Guessed: " + alreadyGuessed.toString());
        guessed.setFont(new Font("Arial", Font.BOLD, 15));
        controlPanel.add(guessed);

        nameField.addActionListener(e -> {

            String input = nameField.getText().trim(); // Get and trim input
            if (!input.isEmpty()) {
                char[] theLetter = input.toCharArray();
                alreadyGuessed.add(input);
                if (GameData.lives > 0) {
                    guessed.setText("Letter's Guessed: " + alreadyGuessed.toString());
                }

                if (!sb.toString().equals(word) && GameData.lives > 0) {
                    ArrayList<Integer> occurrences = new ArrayList<Integer>();
                    if (word.contains(input)) {
                        for (int i = 0; i < length; i++) {
                            //makes a list of all the indices where the letter is present in the word
                            if (word.charAt(i) == theLetter[0]) {
                                occurrences.add(i);
                            }
                        }

                        for (Integer occurrence : occurrences) {
                            sb.setCharAt(occurrence, theLetter[0]);
                        }

                        spacedWord.set(String.valueOf(sb).replaceAll(".", "$0 "));
                        wordField.setText(spacedWord.get());

                        if (sb.toString().equals(word)) {
                            int result = JOptionPane.showOptionDialog(
                                    window,
                                    "YOU WON! GOOD JOB!",
                                    "WINNER",
                                    JOptionPane.YES_NO_OPTION,
                                    JOptionPane.PLAIN_MESSAGE,
                                    null,
                                    new String[]{"Play Again", "Exit"},
                                    "Play Again"
                            );

                            if (result == JOptionPane.YES_OPTION) {
                                // Restart the game
                                try {
                                    SwingUtilities.getWindowAncestor(playAgain).dispose();
                                    resetGame();
                                } catch (FileNotFoundException ex) {
                                    throw new RuntimeException(ex);
                                }
                            } else {
                                System.exit(0); // Exit the program
                            }
                        }
                    } else {
                        GameData.lives--;
                        text.setText("Lives: " + GameData.lives);
                        worldView.repaint();
                        if (GameData.lives == 0) {
                            JOptionPane.showMessageDialog(window,
                                    "You Lose!",
                                    "Game Over",
                                    JOptionPane.ERROR_MESSAGE);
                        }

                    }
                }

                wordField.setText(spacedWord.get());
                nameField.setText(""); // Optional: clear field after input
            }
        });


        window.setSize(800, 500);
        window.setVisible(true);
    }

    public static void main(String[] args) throws FileNotFoundException {

        Reader in = new FileReader("words.txt");
        Scanner wholeFile = new Scanner(in);
        GameData.word = findRandomLine(wholeFile);
        System.out.println(GameData.word);

        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                try {
                    setupGUI();
                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        /**
         Scanner scan = new Scanner(System.in);
         String word = "hello";
         Set<String> alreadyGuessed = new HashSet<>();
         int lives = Lives.lives;

         int length = word.length();
         String blanks = printBlanks(length);


         String letter = "";
         StringBuilder sb = new StringBuilder(blanks);

         System.out.println("Enter 0 to see the letters you have already guessed!");

         while (!sb.toString().equals(word) && Lives.lives > 0) {
         System.out.print("Guess a letter: ");
         letter = scan.nextLine();
         if (letter.equals("0")) {
         System.out.print("Already guessed: ");
         System.out.println(alreadyGuessed.toString());
         } else {
         alreadyGuessed.add(letter);
         char[] theLetter = letter.toCharArray();

         ArrayList<Integer> occurrences = new ArrayList<Integer>();
         if (word.contains(letter)) {
         for (int i = 0; i < length; i++) {
         //makes a list of all the indices where the letter is present in the word
         if (word.charAt(i) == theLetter[0]) {
         occurrences.add(i);
         }
         }

         for (Integer occurrence : occurrences) {
         sb.setCharAt(occurrence, theLetter[0]);
         }

         System.out.println(sb);


         } else {
         Lives.lives--;
         System.out.println("NO! Lives left: " + Lives.lives);
         }

         if (sb.toString().equals(word)) {
         break;
         }
         }

         }


         System.out.println("Good job!");
         **/
    }

    public static String printBlanks(int length) {
        String blanks = "";
        for (int i = 0; i < length; i++) {
            blanks += "_";
        }
        return blanks;
    }

    public static String findRandomLine(Scanner file) {
        int rand = (int) ((Math.random() * 500) + 1);
        String line = "";
        for (int i = 0; i != rand; i++) {
            line = file.nextLine();
        }
        return line;
    }

    public static void resetGame() throws FileNotFoundException {
        Reader in = new FileReader("words.txt");
        Scanner wholeFile = new Scanner(in);
        GameData.word = findRandomLine(wholeFile);
        System.out.println(GameData.word);
        setupGUI();
    }

}