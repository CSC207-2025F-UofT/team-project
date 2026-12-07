
package use_case.upload_receipt;

import java.math.BigDecimal;
import java.time.LocalDate;


 // Holds the information extracted from a receipt.

public final class ReceiptScanOutputData {

    private final String merchant;
    private final BigDecimal total;            // Avoids Floating point precision problems
    private final LocalDate date;
    private final String currency;

    public ReceiptScanOutputData(
            String merchant,
            BigDecimal total,
            LocalDate date,
            String currency) {

        this.merchant = merchant;
        this.total = total;
        this.date = date;
        this.currency = currency;
    }

    public String getMerchant() {
        return merchant;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCurrency() {
        return currency;
    }
}
