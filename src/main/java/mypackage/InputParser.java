/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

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
}
