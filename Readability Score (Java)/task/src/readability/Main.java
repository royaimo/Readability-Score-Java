package readability;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        String text = "";

        //1.read args and convert it to string
        try (Scanner sc = new Scanner(new File(args[0]))) {
            StringBuilder builder = new StringBuilder();

            while (sc.hasNextLine()) {
                builder.append(sc.nextLine()).append(" ");
            }

            text = builder.toString().trim();

        } catch (FileNotFoundException e) {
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
        int sentences = sentencesArray.length;
        System.out.println("Sentences: " + sentences);

        //5.counting characters
        int charCounter = text.replaceAll("[ \\n\\t]", "").length();
        System.out.println("Characters: " + charCounter);

        //6.counting syllables
        int syllables = calculateSyllables(wordsArray);
        System.out.printf("""
                Syllables: %d
                """, syllables);

        //7.counting pollysylables
        int polysyllables = calculatePollysylables(wordsArray);
        System.out.println("Polysilables: " + polysyllables);

        //todo print menu after you finish with formulas.
        //todo Enter the score you want to calculate (ARI, FK, SMOG, CL, all): all You have to use Scanner and loop
        System.out.println("Enter the score you want to calculate (ARI, FK, SMOG, CL, all): TO PUT AN SCANNER HERE");

        //8. final indexes for Automated readability index (ARI)
        final double index1 = 4.71;
        final double index2 = 0.5;
        final double index3 = 21.43;

        //8.1 ARI formula
        double score = (index1 * ((double) charCounter / words) + index2 * ((double) words / sentences) - index3);
        System.out.printf("""
                \nThe score is: %.2f
                """, score);

        //8.2 show age needed to comprehend the text
        String ariAge = calculateAge(score);
        printMessage("ari", score, ariAge);


        //9. Flesch–Kincaid readability tests.
        double fleshKincaidScore = executeFleschKincaidTests(words, sentences, syllables);
        String fleshKincaidAge = calculateAge(fleshKincaidScore);
        printMessage("flesh", fleshKincaidScore, fleshKincaidAge);

        //10. Simple Measure of Gobbledygook(SMOG)
        double smogScore = executeSmogTest(polysyllables, sentences);
        String smogeAge = calculateAge(smogScore);
        printMessage("gobble", smogScore, smogeAge);

        //11. Coleman–Liau index.
        double colemanLiauScore = executeColemanLiauTest(charCounter,words, sentences);
        String colemanLiauAge = calculateAge(colemanLiauScore);
        printMessage("coleman",colemanLiauScore, colemanLiauAge);
    }

    private static void printMessage(String testName, double score, String age) {
        String name = switch (testName){
            case "ari" -> "Automated Readability Index:";
            case "flesh" -> "Flesch–Kincaid readability tests:";
            case "gobble" -> "Simple Measure of Gobbledygook:";
            case "coleman" -> "Coleman–Liau index:";
            default -> "default";
        };
        if (testName.equals("coleman")){
            int age2 = Integer.parseInt(age);
            age2++;
            age = String.valueOf(age2);
        }

        System.out.printf("""
                %s %.2f (about %s-year-olds).
                """,name, score, age);
    }


    private static double executeColemanLiauTest(int charCounter,int words, int sentences) {
        final double index1 = 0.0588;
        final double index2 = 0.296;
        final double index3 = 15.8;
        double L = ((double) charCounter / words) * 100;
        double S = ((double) sentences / words) * 100;

        return  (index1 * L) - (index2 * S) - index3;
    }

    private static double executeSmogTest(int polysyllables, int sentences) {
        final double index1 = 1.043;
        final double index2 = 30;
        final double index3 = 3.1291;

        return index1 * Math.sqrt(polysyllables * (index2 / sentences)) + index3;
    }

    private static String calculateAge(double score) {
        int scoreRounded = (int) Math.ceil(score);
        String brackets = switch (scoreRounded) {
            case 1 -> "6";
            case 2 -> "7";
            case 3 -> "8";
            case 4 -> "9";
            case 5 -> "10";
            case 6 -> "11";
            case 7 -> "12";
            case 8 -> "13";
            case 9 -> "14";
            case 10 -> "15";
            case 11 -> "16";
            case 12 -> "17";
            case 13 -> "18";
            case 14 -> "22";
            default -> "default";
        };
        return brackets;
    }

    private static double executeFleschKincaidTests(int words, int sentences, int syllables) {
        final double index1 = 0.39;
        final double index2 = 11.8;
        final double index3 = 15.59;
        return  (index1 * ((double) words / sentences) + index2 * ((double) syllables / words) - index3);
    }

    private static int calculatePollysylables(String[] wordsArray) {

        int polysillables = 0;
        for (int i = 0; i < wordsArray.length; i++) {
            String word = wordsArray[i].toLowerCase().replaceAll("[^a-z]","");

            boolean previousWasVowel = false;
            int countSyllable = 0;
            for (int j = 0; j < word.length(); j++) {
                char c = word.charAt(j);

                boolean isVowel = "aeiouy".indexOf(c) != -1;
                if (isVowel) {
                    if (!previousWasVowel) {
                        countSyllable++;
                        previousWasVowel = true;
                    }
                } else {
                    previousWasVowel = false;
                }
            }
            if (word.endsWith("e") && countSyllable > 1) {
                countSyllable--;
            }

            if (countSyllable >= 3) {
                polysillables++;
            }

        }
        return polysillables;
    }


    private static int calculateSyllables(String[] wordsArray) {
        int totalSyllables = 0;

        //1.calculate syllables
        for (int i = 0; i < wordsArray.length; i++) {
            String word = wordsArray[i].toLowerCase().replaceAll("[^a-z]","");;
            boolean previosWasVowel = false;
            int countVowel = 0;

            for (int j = 0; j < word.length(); j++) {
                char c = word.charAt(j);

                boolean isVowel = "aeiouy".indexOf(c) != -1;
                if (isVowel) {
                    if (!previosWasVowel) {
                        countVowel++;
                        previosWasVowel = true;
                    }
                } else {
                    previosWasVowel = false;
                }
            }
            // regla de la "e". "e" al final no cuenta como vocal
            if (word.endsWith("e") && countVowel > 1) {
                countVowel--;
            }
            totalSyllables += Math.max(countVowel, 1);
        }
        return totalSyllables;
    }

}
