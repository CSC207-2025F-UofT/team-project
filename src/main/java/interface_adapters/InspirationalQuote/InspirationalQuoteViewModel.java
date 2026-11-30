package interface_adapters.InspirationalQuote;

import interface_adapters.candle_game.CandleGameViewModelListener;

import java.util.ArrayList;
import java.util.List;



public class InspirationalQuoteViewModel {

    private String quote = "";
    private String author = "";
    private final List<InspirationalQuoteViewModelListener> listeners = new ArrayList<>();


    public String getQuote() {
        return quote;
    }

    public void setQuote(String quote) {
        this.quote = quote;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Registers a listener to be notified when the Inspirational Quote View Model changes.
     *
     * @param listener a View
     */
    public void addListener(InspirationalQuoteViewModelListener listener) {
        listeners.add(listener);
    }

    void notifyStateChanged() {
        for (InspirationalQuoteViewModelListener listener : listeners) {
            listener.quoteStateChanged();
        }


    }
}
