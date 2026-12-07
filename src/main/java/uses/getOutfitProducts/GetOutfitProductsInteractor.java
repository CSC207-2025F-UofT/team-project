package uses.getOutfitProducts;

import entity.Product;
import entity.User;
import uses.browse.ProductSummary;
import uses.browse.ProductSummaryMapper;
import uses.session.UserSession;

import java.util.ArrayList;
import java.util.List;

/** Interactor for the get-outfit-products use case, which lists the products in one collection. */
public class GetOutfitProductsInteractor implements GetOutfitProductsInputBoundary {
  private final UserSession session;
  private final GetOutfitProductsOutputBoundary presenter;

  public GetOutfitProductsInteractor(UserSession session, GetOutfitProductsOutputBoundary presenter) {
    this.session = session;
    this.presenter = presenter;
  }

  @Override
  public void execute(GetOutfitProductsInputData input) {
    User user = session.getCurrentUser();
    List<ProductSummary> products = new ArrayList<>();
    for (Product product : user.getOutfitProducts(input.getOutfitName())) {
      products.add(ProductSummaryMapper.toSummary(product));
    }
    presenter.prepareSuccessView(new GetOutfitProductsOutputData(products, input.getOutfitName()));
  }
}
