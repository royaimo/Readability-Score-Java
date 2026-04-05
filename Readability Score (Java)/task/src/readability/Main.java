package readability;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        String text = "";

        //1.read args and convert it to string
        try(Scanner sc = new Scanner(new File(args[0]))){
            StringBuilder builder = new StringBuilder();

            while (sc.hasNextLine()){
                builder.append(sc.nextLine()).append(" ");
            }

            text = builder.toString().trim();

        }catch (FileNotFoundException e){
            System.out.println("File not found");
        }

        //2.Get the text and output it
        System.out.println("The text is: \n" + text);

        //3. Couting words separated by " " empty spaces(REGEX)
        String[] wordsArray = text.split("\\s+");
        int words = wordsArray.length;
        System.out.println("Words: " + words);

        //4. Separar oraciones en un '.', o en un '!', o en un '?'(REGEX real)
        String[] sentencesArray = text.split("[.!?]+");
        int sentenceCounter = sentencesArray.length;
        System.out.println("Sentences: " + sentenceCounter);

        //5.counting characters
        int charCounter = text.replaceAll("[ \\n\\t]", "").length();
        System.out.println("Characters: " + charCounter);

        //final indexes for Automated readability index (ARI)
        final double index1 = 4.71;
        final double index2 = 0.5;
        final double index3 = 21.43;

        //6. ARI formula
        double score = (index1 * ((double) charCounter / words) + index2 * ((double) words / sentenceCounter) - index3);
        System.out.printf("""
                The score is: %.2f
                """,score);


        //show age needed to comprehend the text
        int scoreRounded = (int) Math.ceil(score);
        String brackets = switch (scoreRounded){
            case 1 -> "5-6";
            case 2 -> "6-7";
            case 3 -> "7-8";
            case 4 -> "8-9";
            case 5 -> "9-10";
            case 6 -> "10-11";
            case 7 -> "11-12";
            case 8 -> "12-13";
            case 9 -> "13-14";
            case 10 -> "14-15";
            case 11 -> "15-16";
            case 12 -> "16-17";
            case 13 -> "17-18";
            case 14 -> "18-22";
            default -> "default";
        };
        System.out.printf("""
                This text should be understood by %s year-olds.
                """,brackets);

    }
}
