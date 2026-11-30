package use_case.inspirational_quote;


import entities.Game.InspirationalQuote;
import data_access.InspirationalQuoteDataAcessInterface;

public class InspirationalQuoteInteractor implements InspirationalQuoteInputBoundary {
    private static final InspirationalQuote fixQuote =
            new InspirationalQuote("A heart is a heavy Burden.",
                    "Howl's Moving Castle"); // in case API call doesn't work


    private final InspirationalQuoteDataAcessInterface dataAcess;
    private final InspirationalQuoteOutputBoundary presenter;


    public InspirationalQuoteInteractor(InspirationalQuoteDataAcessInterface dataAcess, InspirationalQuoteOutputBoundary presenter) {
        this.dataAcess = dataAcess;
        this.presenter = presenter;
    }

    @Override
    public void execute(){
        InspirationalQuote quote;
        try {
            quote = dataAcess.getRandomQuote();
        } catch (Exception e) {
            quote = fixQuote;

        }
        presenter.prepareSuccessView(new InspirationalQuoteOutputData(quote.getQuote(),quote.getAuthor()));
    }
}
