package greedycashier;
import java.io.*;
import java.util.*;

//							   dP             dP                                                       
//	   						   88             88                                                       
//   88d8b.d8b. .d8888b. .d888b88 .d8888b.    88d888b. dP    dP    88d888b. .d8888b. dP   .dP .d8888b. 
//   88'`88'`88 88'  `88 88'  `88 88ooood8    88'  `88 88    88    88'  `88 88ooood8 88   d8' 88ooood8 
//   88  88  88 88.  .88 88.  .88 88.  ...    88.  .88 88.  .88    88       88.  ... 88 .88'  88.  ... 
//   dP  dP  dP `88888P8 `88888P8 `88888P'    88Y8888' `8888P88    dP       `88888P' 8888P'   `88888P' 
// 	          												.88                                        
//						   								 d8888P

public class GreedyHW {
    public static void main(String[] args) {
        long startTime = System.nanoTime();
        try {
            FileOperator fo = new FileOperator("input.txt");
            List<ResultData> results = fo.processAll();

            // Print results (what will go to output.txt) to console
            for (ResultData rd : results) {
                System.out.println(String.format(Locale.US, "%.2f", rd.result));
            }

            fo.writeResults(results, "output.txt");
            System.out.println("Finished writing output.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
        long endTime = System.nanoTime();
        double elapsedMs = (endTime - startTime) / 1_000_000.0;
        System.out.printf("Execution time: %.2f ms%n", elapsedMs);
        System.out.println("Algorithmic complexity: O(T * C), where T = number of transactions, C = number of cashiers");
    }
}

class FileOperator {
    private List<String> lines;
    private int currentLine;

    public FileOperator(String filename) throws IOException {
        lines = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }
        br.close();
        currentLine = 0;
    }

    public List<ResultData> processAll() {
        List<ResultData> results = new ArrayList<>();
        while (currentLine + 3 < lines.size()) {
            int baseCost = Integer.parseInt(lines.get(currentLine));
            int cashierCount = Integer.parseInt(lines.get(currentLine + 1));
            int maxTypes = Integer.parseInt(lines.get(currentLine + 2));
            String transLine = lines.get(currentLine + 3);

            currentLine += 4;

            String[] parts = transLine.split("\\s*,\\s*");
            List<Integer> transactions = new ArrayList<>();
            for (String p : parts) {
                p = p.trim();
                if (p.toLowerCase().startsWith("type")) {
                    String[] tok = p.split("\\s+");
                    if (tok.length == 2) {
                        int tnum = Integer.parseInt(tok[1]);
                        transactions.add(tnum);
                    }
                }
            }

            double result = GreedySolver.solveSingle(baseCost, cashierCount, maxTypes, transactions);
            results.add(new ResultData(result));
        }
        return results;
    }

    public void writeResults(List<ResultData> results, String filename) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(filename));
        for (ResultData rd : results) {
            bw.write(String.format(Locale.US, "%.2f", rd.result));
            bw.newLine();
        }
        bw.close();
    }
}

class GreedySolver {
    public static double solveSingle(int baseCostStart, int cashierCount, int maxTypes, List<Integer> trans) {
        Cashier[] cashiers = new Cashier[cashierCount];
        for (int i = 0; i < cashierCount; i++) {
            cashiers[i] = new Cashier(i, maxTypes);
        }

        int baseCost = baseCostStart;
        int processedCount = 0;
        double totalCost = 0.0;

        for (int t : trans) {
            double bestCost = Double.POSITIVE_INFINITY;
            int chosenCashier = -1;

            for (Cashier c : cashiers) {
                if (!c.coveredTypes.contains(t) && c.coveredTypes.size() >= c.maxTypes) {
                    continue;
                }

                double cost;
                if (c.lastType == 0) {
                    cost = 0.0;
                } else if (c.lastType == t) {
                    cost = c.consecutiveCount >= 2 ? baseCost * 1.5 : 0.0;
                } else {
                    cost = baseCost;
                    if (c.mostComplexTypeHandled >= t) {
                        cost *= 0.8;
                    }
                }

                if (cost < bestCost || (Math.abs(cost - bestCost) < 1e-6 && c.id < chosenCashier)) {
                    bestCost = cost;
                    chosenCashier = c.id;
                }
            }

            if (chosenCashier < 0) {
                return -1.00;
            }

            Cashier sel = cashiers[chosenCashier];
            sel.coveredTypes.add(t);
            if (sel.lastType == t) {
                sel.consecutiveCount++;
            } else {
                sel.lastType = t;
                sel.consecutiveCount = 1;
            }
            sel.mostComplexTypeHandled = Math.max(sel.mostComplexTypeHandled, t);

            totalCost += bestCost;
            processedCount++;
            if (processedCount % 5 == 0) {
                baseCost++;
            }
        }

        return Math.round(totalCost * 100.0) / 100.0;
    }
}

class ResultData {
    public double result;
    public ResultData(double result) {
        this.result = result;
    }
}

class Cashier {
    int id;
    int maxTypes;
    Set<Integer> coveredTypes;
    int mostComplexTypeHandled;
    int lastType;
    int consecutiveCount;

    public Cashier(int id, int maxTypes) {
        this.id = id;
        this.maxTypes = maxTypes;
        this.coveredTypes = new HashSet<>();
        this.mostComplexTypeHandled = 0;
        this.lastType = 0;
        this.consecutiveCount = 0;
    }
}
