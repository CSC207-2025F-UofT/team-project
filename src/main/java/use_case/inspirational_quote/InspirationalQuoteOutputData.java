package use_case.inspirational_quote;

public class InspirationalQuoteOutputData {
    private String quote;
    private String author;

    public InspirationalQuoteOutputData(String quote, String author){
        this.quote = quote;
        this.author = author;
    }

    public String getQuote() {
        return quote;
    }

    public String getAuthor() {
        return author;
    }


}
