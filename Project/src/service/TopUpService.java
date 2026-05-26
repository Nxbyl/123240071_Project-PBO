package service;

import dao.GameItemDao;
import dao.TransactionDao;
import dao.UserDao;
import model.GameItem;
import model.Transaction;
import model.User;
import payment.BankTransferPayment;
import payment.CreditCardPayment;
import payment.EWalletPayment;
import payment.PaymentMethod;

/**
 * TopUpService — DIUPDATE
 * loadAndPrintHistory() sekarang tidak perlu pass GameItemDAO
 * karena TransactionDao.loadHistoryIntoUser() sudah pakai JOIN.
 */
public class TopUpService {

    private final UserDao userDAO;
    private final TransactionDao transactionDAO;

    public TopUpService() {
        this.userDAO        = new UserDao();
        this.transactionDAO = new TransactionDao();
    }

    public Transaction purchaseItem(User user, GameItem item, PaymentMethod paymentMethod) {
        System.out.println("\n  ► Memulai proses top-up...");
        System.out.println("  ► Item      : " + item.getItemName());
        System.out.println("  ► Harga     : Rp " + String.format("%,.0f", item.getPrice()));
        System.out.println("  ► Pembayaran: " + paymentMethod.getMethodName());

        double adminFee = paymentMethod.getAdminFee(item.getPrice());
        double total    = item.getPrice() + adminFee;

        System.out.println("  ► Admin Fee : Rp " + String.format("%,.0f", adminFee));
        System.out.println("  ► Total     : Rp " + String.format("%,.0f", total));
        System.out.println("  ─────────────────────────────────────────────────");

        boolean success = paymentMethod.processPayment(item.getPrice());
        String  status  = success ? "SUCCESS" : "FAILED";
        String  txId    = success ? paymentMethod.getTransactionId() : "N/A";

        Transaction transaction = new Transaction(
                txId, user, item,
                paymentMethod.getMethodName(),
                item.getPrice(), adminFee, status
        );

        user.addTransaction(transaction);

        // Simpan ke database
        PaymentDetail detail = extractPaymentDetail(paymentMethod);
        userDAO.saveOrUpdate(user);
        transactionDAO.save(transaction, detail.type,
                            detail.accountSource, detail.gatewayDetail, detail.virtualAccount);

        return transaction;
    }

    /**
     * Muat riwayat dari DB lalu print.
     * TransactionDao pakai JOIN — tidak perlu GameItemDao lagi.
     */
    public void loadAndPrintHistory(User user) {
        transactionDAO.loadHistoryIntoUser(user); // ← parameter GameItemDAO dihapus
        user.printTransactionHistory();
    }

    // ── Private helpers ──────────────────────────────────────

    private static class PaymentDetail {
        String type, accountSource, gatewayDetail, virtualAccount;
        PaymentDetail(String type, String accountSource,
                      String gatewayDetail, String virtualAccount) {
            this.type           = type;
            this.accountSource  = accountSource;
            this.gatewayDetail  = gatewayDetail;
            this.virtualAccount = virtualAccount;
        }
    }

    private PaymentDetail extractPaymentDetail(PaymentMethod pm) {
        if (pm instanceof EWalletPayment) {
            String name  = pm.getMethodName();
            String wallet = name.contains("(") ? name.substring(0, name.indexOf('(')).trim() : name;
            String phone  = name.contains("(")
                ? name.substring(name.indexOf('(') + 1, name.lastIndexOf(')')) : "";
            return new PaymentDetail("EWALLET", phone, wallet, null);
        }
        if (pm instanceof BankTransferPayment) {
            String bankName = pm.getMethodName().replace("Transfer Bank ", "").trim();
            return new PaymentDetail("BANK_TRANSFER", "", bankName, pm.getTransactionId());
        }
        if (pm instanceof CreditCardPayment) {
            String name   = pm.getMethodName();
            String masked = name.contains("(")
                ? name.substring(name.indexOf('(') + 1, name.lastIndexOf(')')) : name;
            return new PaymentDetail("CREDIT_CARD", masked, "", null);
        }
        return new PaymentDetail("UNKNOWN", "", pm.getMethodName(), null);
    }
}