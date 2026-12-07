
package interface_adapter.upload_receipt;

import java.math.BigDecimal;
import java.time.LocalDate;


 //Holds receipt scanning results for the Swing view.

public final class ReceiptScanViewModel {

    private String merchant = "";
    private BigDecimal total;
    private LocalDate date;
    private String currency = "";
    private String message = "";
    private boolean error;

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

    public String getMessage() {
        return message;
    }

    public boolean isError() {
        return error;
    }

    void setReceiptData(String merchant, BigDecimal total,
                        LocalDate date, String currency) {
        this.merchant = merchant == null ? "" : merchant;
        this.total = total;
        this.date = date;
        this.currency = currency == null ? "" : currency;
        this.error = false;
        this.message = "";
    }

    void setMessage(String message) {
        this.message = message == null ? "" : message;
    }

    void setError(boolean error) {
        this.error = error;
    }
}
