package entities.Game;

public class InspirationalQuote {
    private String quote;
    private String author;

    public InspirationalQuote(String quote, String author){
        this.quote = quote;
        this.author = author;
    }

    /**
     * Returns the quote.
     * @return the quote.
     */
    public String getQuote() {
        return quote;
    }

    /**
     * Returns the author.
     * @return the author.
     */
    public String getAuthor() {
        return author;
    }


}
