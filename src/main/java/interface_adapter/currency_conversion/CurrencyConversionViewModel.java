package interface_adapter.currency_conversion;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class CurrencyConversionViewModel {
    private String result = "";
    private String error = "";
    private String exchangeRate = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public void setResult(String result) {
        this.result = result;
    }

    public String getResult(){
        return result;
    }

    public String getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(String exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getError(){
        return error;
    }

    public void firePropertyChanged(){
        support.firePropertyChange("state", null, null);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener){
        support.addPropertyChangeListener(listener);
    }
}
