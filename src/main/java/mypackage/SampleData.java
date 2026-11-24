/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mypackage;

/**
 *
 * @author me
 */

/** Creates 10 sample customers with accounts (the assignment asks for 10 records at the presentation). */
public final class SampleData {
    private static final String PASSWORD = "Passw0rd!";

    private SampleData() {
    }

    public static void create(Bank bank) {
        Customer thabo = customer(bank, "C001", "Thabo", "Molefe", "Plot 123, Kopong", "71234567");
        bank.openSavingsAccount(thabo).deposit(1500.00);
        bank.openInvestmentAccount(thabo, 1000.00);

        Customer neo = customer(bank, "C002", "Neo", "Kgosi", "Plot 45, Mogoditshane", "72345678");
        bank.openChequeAccount(neo, "Acme Holdings", "Plot 9, Gaborone").deposit(8000.00);

        Customer lerato = customer(bank, "C003", "Lerato", "Sebego", "Block 6, Francistown", "73456789");
        bank.openSavingsAccount(lerato).deposit(2500.00);
        bank.openChequeAccount(lerato, "Francistown City Council", "Blue Jacket Street, Francistown").deposit(9500.00);

        Customer kabelo = customer(bank, "C004", "Kabelo", "Mothibi", "Plot 77, Maun", "74567890");
        bank.openInvestmentAccount(kabelo, 5000.00);

        Customer boitumelo = customer(bank, "C005", "Boitumelo", "Ndlovu", "Ward 3, Kanye", "75678901");
        bank.openSavingsAccount(boitumelo).deposit(800.00);

        Customer tshepo = customer(bank, "C006", "Tshepo", "Mogapi", "Plot 210, Molepolole", "76789012");
        bank.openChequeAccount(tshepo, "Botswana Power Corporation", "Plot 50676, Gaborone").deposit(12000.00);

        Customer mpho = customer(bank, "C007", "Mpho", "Kelebogile", "Plot 18, Serowe", "77890123");
        bank.openSavingsAccount(mpho).deposit(3000.00);
        bank.openInvestmentAccount(mpho, 2000.00);

        Customer naledi = customer(bank, "C008", "Naledi", "Seretse", "Plot 92, Palapye", "78901234");
        bank.openInvestmentAccount(naledi, 1500.00);

        Customer onkabetse = customer(bank, "C009", "Onkabetse", "Phiri", "Plot 5, Lobatse", "79012345");
        bank.openSavingsAccount(onkabetse).deposit(600.00);

        Customer refilwe = customer(bank, "C010", "Refilwe", "Tau", "Plot 301, Kasane", "70123456");
        bank.openChequeAccount(refilwe, "Chobe Safari Lodge", "Kasane Road, Kasane").deposit(6500.00);
    }

    private static Customer customer(Bank bank, String id, String first, String surname, String address, String phone) {
        Customer customer = new Customer(id, first, surname, address, phone, first.toLowerCase(), PASSWORD);
        bank.registerCustomer(customer);
        return customer;
    }
}

