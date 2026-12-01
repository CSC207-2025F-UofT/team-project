package use_case.Favorite

/** Implements the application rules for adding a movie to favourites.  */
class FavoriteInteractor(
    favoriteDataAccessObject: FavoriteMovieDataAccessInterface,
    presenter: FavoriteOutputBoundary
) : FavoriteInputBoundary {
    private val favoriteDataAccessObject: FavoriteMovieDataAccessInterface
    private val presenter: FavoriteOutputBoundary

    init {
        require(!(favoriteDataAccessObject == null || presenter == null)) { "DAO and presenter are required" }
        this.favoriteDataAccessObject = favoriteDataAccessObject
        this.presenter = presenter
    }

    override fun addFavorite(inputData: FavoriteInputData?) {
        if (inputData == null) {
            presenter.prepareFailView("No movie was selected.")
            return
        }

        val username = inputData.getUsername()
        val tmdbMovieId = inputData.getTmdbMovieId()
        if (username == null || username.trim { it <= ' ' }.isEmpty()) {
            presenter.prepareFailView("Please sign in before adding a favourite.")
            return
        }
        if (tmdbMovieId <= 0) {
            presenter.prepareFailView("The selected movie has an invalid TMDB id.")
            return
        }

        try {
            val added = favoriteDataAccessObject.addFavorite(username, tmdbMovieId)
            if (!added) {
                presenter.prepareFailView("This movie is already in your favourites.")
                return
            }
        } catch (exception: RuntimeException) {
            presenter.prepareFailView("Could not save this favourite. Please try again.")
            return
        }

        presenter.prepareSuccessView(
            FavoriteOutputData(username, tmdbMovieId, "Added to your favourites.")
        )
    }
}
