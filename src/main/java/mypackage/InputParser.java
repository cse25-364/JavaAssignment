package mypackage;

/** Small helper that turns text typed on a screen into values the model can use. */
public final class InputParser {
    private InputParser() {
    }

    /** @throws IllegalArgumentException with a friendly message when the text is not a number */
    public static double parseAmount(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid amount, for example 250.00");
        }
    }

    /** @throws IllegalArgumentException with a friendly message when the text is not a whole number */
    public static int parsePlotNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("The plot number must be a whole number, for example 123.");
        }
    }
}
