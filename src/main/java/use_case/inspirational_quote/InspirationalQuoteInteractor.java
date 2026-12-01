package use_case.inspirational_quote;


import entities.InspirationalQuote;
import data_access.InspirationalQuoteDataAcessInterface;

public class InspirationalQuoteInteractor implements InspirationalQuoteInputBoundary {
    private static final InspirationalQuote fixQuote =
            new InspirationalQuote("A heart is a heavy Burden.",
                    "Howl's Moving Castle"); // in case API call doesn't work


    private final InspirationalQuoteDataAcessInterface dataAccess;
    private final InspirationalQuoteOutputBoundary presenter;


    public InspirationalQuoteInteractor(InspirationalQuoteDataAcessInterface dataAcess, InspirationalQuoteOutputBoundary presenter) {
        this.dataAccess = dataAcess;
        this.presenter = presenter;
    }

    @Override
    public void execute(){
        InspirationalQuote quote;
        try {
            quote = dataAccess.getRandomQuote();
        } catch (Exception e) {
            quote = fixQuote;

        }
        presenter.prepareSuccessView(new InspirationalQuoteOutputData(quote.getQuote(),quote.getAuthor()));
    }
}
