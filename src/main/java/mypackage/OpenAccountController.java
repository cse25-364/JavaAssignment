package mypackage;

/** Controller for the "open account" form: asks the Bank to open the chosen account type and saves it. */
public class OpenAccountController {
    private final Bank bank;
    private final AccountDAO accountDAO;
    private final Customer customer;
    private final Navigator navigator;
    private final Runnable onOpened;
    private final OpenAccountView view = new OpenAccountView();

    /** @param onOpened what to do after an account has been opened and saved (the caller refreshes its screen) */
    public OpenAccountController(Bank bank, AccountDAO accountDAO, Customer customer,
                                 Navigator navigator, Runnable onOpened) {
        this.bank = bank;
        this.accountDAO = accountDAO;
        this.customer = customer;
        this.navigator = navigator;
        this.onOpened = onOpened;
        view.setOnOpen(this::handleOpen);
        view.setOnCancel(navigator::closeOpenAccountDialog);
    }

    /** Shows the form. Returns when the form has been closed. */
    public void show() {
        navigator.showOpenAccountDialog(view);
    }

    private void handleOpen() {
        String type = view.getSelectedType();
        if (type == null) {
            view.showError("Choose an account type.");
            return;
        }
        try {
            String branch = view.getBranch();
            Account opened = switch (type) {
                case OpenAccountView.SAVINGS -> bank.openSavingsAccount(customer, branch);
                case OpenAccountView.INVESTMENT -> bank.openInvestmentAccount(customer, branch,
                        InputParser.parseAmount(view.getInitialDepositText()));
                case OpenAccountView.CHEQUE -> bank.openChequeAccount(customer, branch,
                        view.getEmployerName(), employerAddress());
                default -> throw new IllegalArgumentException("Choose an account type.");
            };
            accountDAO.save(opened);
            navigator.closeOpenAccountDialog();
            onOpened.run();
        } catch (IllegalArgumentException | DatabaseException ex) {
            view.showError(ex.getMessage());
        }
    }

    private Address employerAddress() {
        return new Address(view.getEmployerStreet(), InputParser.parsePlotNumber(view.getEmployerPlotNumberText()),
                view.getEmployerPoBox(), view.getEmployerTown());
    }
}
