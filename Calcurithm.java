import java.util.Scanner;

public class Calcurithm {
   static int[] pages;  
    static int n;        

    static boolean isInFrames(int[] frames, int page) {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == page) {
                return true;
            }
        }
        return false;
    }

    static int findEmpty(int[] frames) {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == -1) {
                return i;
            }
        }
        return -1;
    }

    static void printTitle(String name) {
        System.out.println();
        System.out.println("---------- " + name + " ----------");
        System.out.print("Step\tRef\t");
        for (int i = 0; i < n; i++) {
            System.out.print("F" + (i + 1) + "\t");
        }
        System.out.println("Result");
    }

    static void printRow(int step, int page, int[] frames, String result) {
        System.out.print(step + "\t" + page + "\t");
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == -1) {
                System.out.print("-\t");
            } else {
                System.out.print(frames[i] + "\t");
            }
        }
        System.out.println(result);
    }

    static void printTotals(int[] frames, int hits, int faults) {
        int total = pages.length;
        System.out.print("\nFinal frames: ");
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == -1) {
                System.out.print("- ");
            } else {
                System.out.print(frames[i] + " ");
            }
        }
        System.out.println();
        System.out.println("Total hits   = " + hits);
        System.out.println("Total faults = " + faults);
        double hitPercent = (double) hits / total * 100;
        double faultPercent = (double) faults / total * 100;
        System.out.println("Hit ratio    = " + hits + "/" + total + " = " + String.format("%.2f", hitPercent) + "%");
        System.out.println("Fault ratio  = " + faults + "/" + total + " = " + String.format("%.2f", faultPercent) + "%");
    }

    static int[] fifo() {
        int[] frames = new int[n];
        for (int i = 0; i < n; i++) {
            frames[i] = -1;
        }
        int pointer = 0; 
        int hits = 0;
        int faults = 0;
        printTitle("FIFO");

        for (int i = 0; i < pages.length; i++) {
            String result;
            if (isInFrames(frames, pages[i])) {
                hits++;
                result = "HIT";
            } else {
                faults++;
                result = "FAULT";
                frames[pointer] = pages[i];
                pointer = (pointer + 1) % n;
            }
            printRow(i + 1, pages[i], frames, result);
        }

        printTotals(frames, hits, faults);
        return new int[] { hits, faults };
    }

    static int[] lru() {
        int[] frames = new int[n];
        int[] lastUsed = new int[n];
        for (int i = 0; i < n; i++) {
            frames[i] = -1;
        }
        int hits = 0;
        int faults = 0;
        printTitle("LRU");

        for (int i = 0; i < pages.length; i++) {
            String result;
            if (isInFrames(frames, pages[i])) {
                hits++;
                result = "HIT";
                
                for (int j = 0; j < n; j++) {
                    if (frames[j] == pages[i]) {
                        lastUsed[j] = i;
                    }
                }
            } else {
                faults++;
                result = "FAULT";
                int spot = findEmpty(frames);
                if (spot == -1) {
                    spot = 0;
                    for (int j = 1; j < n; j++) {
                        if (lastUsed[j] < lastUsed[spot]) {
                            spot = j;
                        }
                    }
                }
                frames[spot] = pages[i];
                lastUsed[spot] = i;
            }
            printRow(i + 1, pages[i], frames, result);
        }

        printTotals(frames, hits, faults);
        return new int[] { hits, faults };
    }

    static int[] optimal() {
        int[] frames = new int[n];
        for (int i = 0; i < n; i++) {
            frames[i] = -1;
        }
        int hits = 0;
        int faults = 0;
        printTitle("OPTIMAL");

        for (int i = 0; i < pages.length; i++) {
            String result;
            if (isInFrames(frames, pages[i])) {
                hits++;
                result = "HIT";
            } else {
                faults++;
                result = "FAULT";
                int spot = findEmpty(frames);
                if (spot == -1) {
                    int farthest = -1;
                    spot = 0;
                    for (int j = 0; j < n; j++) {
                        int k;
                        for (k = i + 1; k < pages.length; k++) {
                            if (pages[k] == frames[j]) {
                                break;
                            }
                        }

                        if (k > farthest) {
                            farthest = k;
                            spot = j;
                        }
                    }
                }
                frames[spot] = pages[i];
            }
            printRow(i + 1, pages[i], frames, result);
        }

        printTotals(frames, hits, faults);
        return new int[] { hits, faults };
    }

    static int readNumber(Scanner input) {
        while (true) {
            String line = input.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Please enter ONE whole number: ");
            }
        }
    }

    static int[] readPages(Scanner input, int count) {
        while (true) {
            String line = input.nextLine().replace(",", " ").trim();
            String[] parts = line.split("\\s+");
            boolean ok = (parts.length == count);
            int[] result = new int[count];
            for (int i = 0; i < parts.length && ok; i++) {
                try {
                    result[i] = Integer.parseInt(parts[i]);
                } catch (NumberFormatException e) {
                    ok = false;
                }
            }
            if (ok) {
                return result;
            }
            System.out.print("Please enter exactly " + count + " whole numbers: ");
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int choice = 0;

        while (choice != 4) {
            System.out.println();
            System.out.println("===== PAGE REPLACEMENT =====");
            System.out.println("1. FIFO");
            System.out.println("2. LRU");
            System.out.println("3. OPTIMAL");
            System.out.println("4. EXIT");
            System.out.print("Enter your choice: ");
            choice = readNumber(input);

            if (choice == 4) {
                System.out.println("Bye!");
            } else if (choice < 1 || choice > 4) {
                System.out.println("Wrong choice, try again.");
            } else {
                System.out.print("Enter number of pages in the reference string: ");
                int count = readNumber(input);
                while (count < 1) {
                    System.out.print("Must be at least 1, enter again: ");
                    count = readNumber(input);
                }
                System.out.print("Enter the reference string: ");
                pages = readPages(input, count);

                System.out.print("Enter number of frames: ");
                n = readNumber(input);
                while (n < 1) {
                    System.out.print("Must be at least 1, enter again: ");
                    n = readNumber(input);
                }

                if (choice == 1) {
                    fifo();
                } else if (choice == 2) {
                    lru();
                } else {
                    optimal();
                }
            }
        }
    }
}