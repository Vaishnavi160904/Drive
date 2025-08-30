import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Main {

    // Lagrange interpolation at x = 0
    static BigInteger lagrangeAtZero(List<BigInteger> x, List<BigInteger> y) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < x.size(); i++) {
            BigInteger xi = x.get(i);
            BigInteger yi = y.get(i);

            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < x.size(); j++) {
                if (i != j) {
                    num = num.multiply(x.get(j).negate());  // (0 - xj)
                    den = den.multiply(xi.subtract(x.get(j)));
                }
            }
            result = result.add(yi.multiply(num).divide(den));
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter path to JSON file: ");
        String filePath = scanner.nextLine();

        // Read JSON into string
        String jsonInput = new String(Files.readAllBytes(Paths.get(filePath)));
        jsonInput = jsonInput.replaceAll("\\s+", ""); // strip whitespace

        // Extract n and k
        int n = Integer.parseInt(jsonInput.replaceAll(".*\"n\":(\\d+).*", "$1"));
        int k = Integer.parseInt(jsonInput.replaceAll(".*\"k\":(\\d+).*", "$1"));

        List<BigInteger> xVals = new ArrayList<>();
        List<BigInteger> yVals = new ArrayList<>();

        // Regex pattern to capture shares like: "2":{"base":"2","value":"111"}
        Pattern p = Pattern.compile("\"(\\d+)\":\\{\"base\":\"(\\d+)\",\"value\":\"([0-9a-fA-F]+)\"\\}");
        Matcher m = p.matcher(jsonInput);

        while (m.find()) {
            int index = Integer.parseInt(m.group(1));     // x coordinate
            int base = Integer.parseInt(m.group(2));
            String valueStr = m.group(3);

            BigInteger value = new BigInteger(valueStr, base);

            xVals.add(BigInteger.valueOf(index));
            yVals.add(value);
        }

        if (xVals.size() < k) {
            System.out.println("Error: Not enough shares found in JSON!");
            return;
        }

        // Take first k shares
        List<BigInteger> xSubset = xVals.subList(0, k);
        List<BigInteger> ySubset = yVals.subList(0, k);

        BigInteger secret = lagrangeAtZero(xSubset, ySubset);

        System.out.println("Recovered Secret (constant term): " + secret);
    }
}
