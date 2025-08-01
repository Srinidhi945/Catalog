import org.json.JSONObject;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {

    static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            String xStr = x.toString();
            String yStr = y.toString().length() > 15 ? y.toString().substring(0, 15) + "..." : y.toString();
            return "(" + xStr + ", " + yStr + ")";
        }
    }

    public static void main(String[] args) {
        try {
            String fileName = "sample2.json";
            String content = new String(Files.readAllBytes(Paths.get(fileName)));
            JSONObject json = new JSONObject(content);

            int k = json.getJSONObject("keys").getInt("k");
            List<Point> allPoints = new ArrayList<>();

            for (String key : json.keySet()) {
                if (key.equals("keys")) {
                    continue;
                }
                JSONObject pointData = json.getJSONObject(key);
                
                BigInteger x = new BigInteger(key);
                int base = Integer.parseInt(pointData.getString("base"));
                String valueStr = pointData.getString("value");
                BigInteger y = new BigInteger(valueStr, base);
                
                allPoints.add(new Point(x, y));
            }

            allPoints.sort(Comparator.comparing(p -> p.x));

            System.out.println("Successfully decoded and sorted " + allPoints.size() + " points.");
            System.out.println("Required number of points (k): " + k);

            if (allPoints.size() < k) {
                System.out.println("Error: Not enough points in file to solve the polynomial.");
                return;
            }

            List<Point> pointsToUse = allPoints.subList(0, k);
            
            BigInteger constantC = calculateConstant(pointsToUse);

            System.out.println("\n------------------------------------");
            System.out.println(" The calculated constant c is: " + constantC);
            System.out.println("------------------------------------");

        } catch (Exception e) {
            System.err.println(" An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Calculates the constant 'c' using a computationally stable BigInteger method.
     */
    public static BigInteger calculateConstant(List<Point> points) {
        BigInteger totalNumerator = BigInteger.ZERO;
        BigInteger totalDenominator = BigInteger.ONE;
        
        int k = points.size();

        for (int j = 0; j < k; j++) {
            Point currentPoint = points.get(j);
            
            BigInteger termNumerator = currentPoint.y;
            BigInteger termDenominator = BigInteger.ONE;

            for (int i = 0; i < k; i++) {
                if (i == j) {
                    continue;
                }
                Point otherPoint = points.get(i);
                
                termNumerator = termNumerator.multiply(otherPoint.x.negate());
                termDenominator = termDenominator.multiply(currentPoint.x.subtract(otherPoint.x));
            }

            // =======================================================================
            // == THE COMPUTATIONAL FIX IS HERE:                                  ==
            // == Simplify the new term's fraction *before* adding it to the total. ==
            BigInteger termGcd = termNumerator.gcd(termDenominator);
            termNumerator = termNumerator.divide(termGcd);
            termDenominator = termDenominator.divide(termGcd);
            // =======================================================================

            // Add the simplified fraction to the total
            totalNumerator = totalNumerator.multiply(termDenominator).add(termNumerator.multiply(totalDenominator));
            totalDenominator = totalDenominator.multiply(termDenominator);
            
            // Simplify the final result
            BigInteger totalGcd = totalNumerator.gcd(totalDenominator);
            totalNumerator = totalNumerator.divide(totalGcd);
            totalDenominator = totalDenominator.divide(totalGcd);
        }

        return totalNumerator.divide(totalDenominator);
    }
}