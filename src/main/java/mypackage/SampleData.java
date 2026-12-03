package mypackage;

/** Creates 10 sample customers with accounts. */
public final class SampleData {
    private static final String PASSWORD = "Passw0rd!";

    private SampleData() {
    }

    public static void create(Bank bank) {
        Customer thabo = customer(bank, "C001", "Thabo", "Molefe", new Address("Mmaphiri Road", 123, "Box 45", "Kopong"));
        bank.openSavingsAccount(thabo, "Gaborone Main").deposit(1500.00);
        bank.openInvestmentAccount(thabo, "Gaborone Main", 1000.00);

        Customer neo = customer(bank, "C002", "Neo", "Kgosi", new Address("Segoditshane Way", 45, "Box 310", "Mogoditshane"));
        bank.openChequeAccount(neo, "Gaborone Main", "Acme Holdings",
                new Address("Queens Road", 9, "Box 1020", "Gaborone")).deposit(8000.00);

        Customer lerato = customer(bank, "C003", "Lerato", "Sebego", new Address("Blue Jacket Street", 6, "", "Francistown"));
        bank.openSavingsAccount(lerato, "Francistown").deposit(2500.00);
        bank.openChequeAccount(lerato, "Francistown", "Francistown City Council",
                new Address("Blue Jacket Street", 1, "Private Bag 1", "Francistown")).deposit(9500.00);

        Customer kabelo = customer(bank, "C004", "Kabelo", "Mothibi", new Address("Mathiba Road", 77, "Box 12", "Maun"));
        bank.openInvestmentAccount(kabelo, "Maun", 5000.00);

        Customer boitumelo = customer(bank, "C005", "Boitumelo", "Ndlovu", new Address("Kgosi Street", 3, "Box 8", "Kanye"));
        bank.openSavingsAccount(boitumelo, "Kanye").deposit(800.00);

        Customer tshepo = customer(bank, "C006", "Tshepo", "Mogapi", new Address("Letlhakane Road", 210, "Box 77", "Molepolole"));
        bank.openChequeAccount(tshepo, "Molepolole", "Botswana Power Corporation",
                new Address("Machel Drive", 50676, "Box 48", "Gaborone")).deposit(12000.00);

        Customer mpho = customer(bank, "C007", "Mpho", "Kelebogile", new Address("Tshekedi Road", 18, "Box 5", "Serowe"));
        bank.openSavingsAccount(mpho, "Serowe").deposit(3000.00);
        bank.openInvestmentAccount(mpho, "Serowe", 2000.00);

        Customer naledi = customer(bank, "C008", "Naledi", "Seretse", new Address("Palapye Main Road", 92, "Box 140", "Palapye"));
        bank.openInvestmentAccount(naledi, "Palapye", 1500.00);

        Customer onkabetse = customer(bank, "C009", "Onkabetse", "Phiri", new Address("Hospital Way", 5, "", "Lobatse"));
        bank.openSavingsAccount(onkabetse, "Lobatse").deposit(600.00);

        Customer refilwe = customer(bank, "C010", "Refilwe", "Tau", new Address("Chobe Road", 301, "Box 22", "Kasane"));
        bank.openChequeAccount(refilwe, "Kasane", "Chobe Safari Lodge",
                new Address("Kasane Road", 14, "Box 99", "Kasane")).deposit(6500.00);
    }

    private static Customer customer(Bank bank, String id, String first, String surname, Address address) {
        Customer customer = new Customer(id, first, surname, address, first.toLowerCase(), PASSWORD);
        bank.registerCustomer(customer);
        return customer;
    }
}
