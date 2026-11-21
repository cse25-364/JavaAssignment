package mypackage;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

/**
 *
 * @author me
 */

/** Capability of accounts that allow withdrawals. */
public interface Withdrawable {
    /** @return true if the withdrawal was made, false if the amount was invalid or too large. */
    boolean withdraw(double amount);
}


