package entity;

import java.time.LocalDate;

/**
 * Represents a user's rating, written review, and watch date for a {@link Movie}.
 */
public class Review {
  private final Movie movie;
  private double rating;
  private String review;
  private LocalDate dateWatched;

  /**
   * Creates a review without a watch date.
   *
   * @param movie the reviewed movie
   * @param rating the numeric rating
   * @param review the written review text
   */
  public Review(Movie movie, double rating, String review) {
    this(movie, rating, review, null);
  }

  /**
   * Creates a review with an optional watch date.
   *
   * @param movie the reviewed movie
   * @param rating the numeric rating
   * @param review the written review text
   * @param dateWatched the date the movie was watched, or {@code null}
   */
  public Review(Movie movie, double rating, String review, LocalDate dateWatched) {
    this.movie = movie;
    this.rating = rating;
    this.review = review;
    this.dateWatched = dateWatched;
  }

  public LocalDate getDateWatched() {
    return dateWatched;
  }

  public void setDateWatched(LocalDate dateWatched) {
    this.dateWatched = dateWatched;
  }

  public double getRating() {
    return rating;
  }

  /**
   * Updates the numeric rating for this review.
   *
   * @param rating the new rating value
   */
  public void updateRating(double rating) {
    this.rating = rating;
  }

  public String getReview() {
    return review;
  }

  public void setReview(String review) {
    this.review = review;
  }

  public Movie getMovie() {
    return movie;
  }
}
