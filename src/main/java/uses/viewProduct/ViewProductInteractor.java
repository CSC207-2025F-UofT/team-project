package uses.viewProduct;

import entity.Product;

import java.util.Optional;

/** Loads one product's details for its page. */
public final class ViewProductInteractor implements ViewProductInputBoundary {
    static final String PRODUCT_NOT_FOUND = "This item is no longer available.";
    static final String LOAD_FAILED = "Could not load this item. Please try again.";

    private final ViewProductDataAccessInterface dataAccess;
    private final ViewProductOutputBoundary presenter;

    public ViewProductInteractor(ViewProductDataAccessInterface dataAccess,
                                 ViewProductOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewProductInputData inputData) {
        String productId = inputData.getProductId();
        if (productId == null || productId.trim().isEmpty()) {
            presenter.prepareFailView(PRODUCT_NOT_FOUND);
            return;
        }
        Optional<Product> found;
        try {
            found = dataAccess.findProductById(productId.trim());
        } catch (RuntimeException exception) {
            presenter.prepareFailView(LOAD_FAILED);
            return;
        }
        if (found == null || found.isEmpty()) {
            presenter.prepareFailView(PRODUCT_NOT_FOUND);
            return;
        }
        presenter.prepareSuccessView(ProductDetailsMapper.toOutputData(found.get()));
    }
}
