package Reviews;
import data_access.GetMovieData;
import data_access.ReviewsDataAccessObject;
import entities.MovieReview;
import java.io.IOException;
import java.util.List;

public class ReviewsDataAccessManualTest {
    public static void main(String[] args){
        String token = System.getenv("TMDB_ACCESS_TOKEN");
        GetMovieData movieData = new GetMovieData(token);
        ReviewsDataAccessObject reviewsDataAccessObject = new ReviewsDataAccessObject(movieData);
        try{
            List<MovieReview> reviews = reviewsDataAccessObject.getReviews(550);

            System.out.println("Total reviews: " + reviews.size());

            for(MovieReview review: reviews){
                System.out.println("Author: " + review.getAuthor());
                System.out.println("Rating: " + review.getRating());
                System.out.println("Content: " + review.getContent());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
