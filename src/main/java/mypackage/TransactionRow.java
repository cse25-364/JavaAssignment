/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */
/** Display-only row of the transaction history table (plain text, no model classes). */
public record TransactionRow(String date, String type, String amount) {
}

