import org.json.*;
import java.nio.file.*;
import java.io.*;
import java.math.BigInteger;

public class PolySolver {

    // Convert string in given base to BigInteger
    public static BigInteger baseToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Multiply polynomial by (x - root)
    public static BigInteger[] multiplyPolynomials(BigInteger[] poly, int degree, BigInteger root) {
        BigInteger[] newPoly = new BigInteger[degree + 2];
        for (int i = 0; i < newPoly.length; i++) newPoly[i] = BigInteger.ZERO;

        for (int i = 0; i <= degree; i++) {
            newPoly[i]     = newPoly[i].add(poly[i].multiply(root.negate())); // -root * coeff
            newPoly[i + 1] = newPoly[i + 1].add(poly[i]);                     // shift by x
        }
        return newPoly;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java PolySolver <input.json>");
            return;
        }

        try {
            // Read JSON file
            String content = new String(Files.readAllBytes(Paths.get(args[0])));
            JSONObject obj = new JSONObject(content);

            JSONObject keys = obj.getJSONObject("keys");
            int n = keys.getInt("n");
            int k = keys.getInt("k");

            System.out.println("n = " + n + ", k = " + k);

            BigInteger[] roots = new BigInteger[n];
            int rootCount = 0;

            // Extract roots
            for (String key : obj.keySet()) {
                if (key.equals("keys")) continue;
                JSONObject rootObj = obj.getJSONObject(key);
                int base = Integer.parseInt(rootObj.getString("base"));
                String value = rootObj.getString("value");

                BigInteger decimal = baseToDecimal(value, base);
                roots[rootCount++] = decimal;
            }

            System.out.print("Extracted roots (decimal): ");
            for (int i = 0; i < rootCount; i++) {
                System.out.print(roots[i] + " ");
            }
            System.out.println();

            // Build polynomial
            BigInteger[] poly = new BigInteger[1000];
            for (int i = 0; i < poly.length; i++) poly[i] = BigInteger.ZERO;
            poly[0] = BigInteger.ONE;
            int degree = 0;

            for (int i = 0; i < k; i++) {
                poly = multiplyPolynomials(poly, degree, roots[i]);
                degree++;
            }

            System.out.println("Polynomial coefficients (lowest degree first):");
            for (int i = 0; i <= degree; i++) {
                System.out.println("Coeff of x^" + i + " = " + poly[i]);
            }

            System.out.println("Constant term c = " + poly[0]);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

