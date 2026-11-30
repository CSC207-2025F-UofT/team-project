package interface_adapters.InspirationalQuote;

import interface_adapters.ViewManagerModel;
import use_case.inspirational_quote.InspirationalQuoteOutputBoundary;
import use_case.inspirational_quote.InspirationalQuoteOutputData;
import interface_adapters.InspirationalQuote.InspirationalQuoteViewModel;

public class InspirationalQuotePresenter implements InspirationalQuoteOutputBoundary {

    private final InspirationalQuoteViewModel inspirationalQuoteViewModel;

    public InspirationalQuotePresenter(InspirationalQuoteViewModel inspirationalQuoteViewModel) {

        this.inspirationalQuoteViewModel = inspirationalQuoteViewModel;
    }
    @Override
    public void prepareSuccessView(InspirationalQuoteOutputData inspirationalQuoteOutputData) {
        String quote = inspirationalQuoteViewModel.getQuote() +
                "  -" +
                inspirationalQuoteOutputData.getAuthor();
        inspirationalQuoteViewModel.setQuote(inspirationalQuoteOutputData.getQuote());
        inspirationalQuoteViewModel.setAuthor(inspirationalQuoteOutputData.getAuthor());
        inspirationalQuoteViewModel.notifyStateChanged();

    }
}
