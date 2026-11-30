package interface_adapters.InspirationalQuote;

import use_case.inspirational_quote.InspirationalQuoteInputBoundary;

public class InspirationalQuoteController {
    private final InspirationalQuoteInputBoundary inspirationalQuoteInputBoundary;


    public InspirationalQuoteController(InspirationalQuoteInputBoundary inspirationalQuoteInputBoundary) {
        this.inspirationalQuoteInputBoundary = inspirationalQuoteInputBoundary;
    }

    public void execute(){
        inspirationalQuoteInputBoundary.execute();
    }


}
