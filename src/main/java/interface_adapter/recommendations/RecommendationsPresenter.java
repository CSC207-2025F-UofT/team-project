package interface_adapter.recommendations;

import entity.WalkRoute;
import interface_adapter.route_planner.MapPoint;
import use_case.recommend_routes.RecommendRoutesOutputBoundary;
import use_case.recommend_routes.RecommendRoutesOutputData;
import use_case.recommendation.ScoredRoute;
import use_case.recommendation.ScoredWalker;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// The Presenter for the Recommend Routes Use Case: turns each tab's routes into labelled path lines.
public class RecommendationsPresenter implements RecommendRoutesOutputBoundary {

    private final RecommendationsViewModel viewModel;

    public RecommendationsPresenter(RecommendationsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(RecommendRoutesOutputData outputData) {
        final List<RecommendationsViewModel.RouteItem> yourRoutes = new ArrayList<>();
        for (WalkRoute route : outputData.getYourRoutes()) {
            yourRoutes.add(itemFor(route, nameOf(route)));
        }

        final List<RecommendationsViewModel.RouteItem> recommended = new ArrayList<>();
        for (ScoredRoute similar : outputData.getSimilarRoutes()) {
            recommended.add(itemFor(similar.route(), String.format("Similar: %s (%.0f%% match)",
                    nameOf(similar.route()), similar.score() * 100)));
        }
        for (ScoredRoute popular : outputData.getPopularRoutes()) {
            recommended.add(itemFor(popular.route(), String.format("Popular nearby: %s (%.0f walks)",
                    nameOf(popular.route()), popular.score())));
        }

        final List<RecommendationsViewModel.RouteItem> hikerRoutes = new ArrayList<>();
        for (ScoredWalker hiker : outputData.getSimilarWalkers()) {
            for (WalkRoute route : hiker.walker().savedRoutes()) {
                hikerRoutes.add(itemFor(route, String.format("%s (%.0f%% alike): %s",
                        hiker.walker().username(), hiker.score() * 100, nameOf(route))));
            }
        }
        show(yourRoutes, recommended, hikerRoutes, null);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        show(List.of(), List.of(), List.of(), errorMessage);
    }

    private void show(List<RecommendationsViewModel.RouteItem> yourRoutes,
                      List<RecommendationsViewModel.RouteItem> recommended,
                      List<RecommendationsViewModel.RouteItem> hikerRoutes, String message) {
        viewModel.setYourRoutes(yourRoutes);
        viewModel.setRecommendedRoutes(recommended);
        viewModel.setHikerRoutes(hikerRoutes);
        viewModel.setMessage(message);
        viewModel.notifyStateChanged();
    }

    private static String nameOf(WalkRoute route) {
        return route.name() == null ? "Untitled route" : route.name();
    }

    private static RecommendationsViewModel.RouteItem itemFor(WalkRoute route, String label) {
        return new RecommendationsViewModel.RouteItem(label, route.points().stream()
                .map(point -> new MapPoint(point.lat(), point.lng())).collect(Collectors.toList()));
    }
}
