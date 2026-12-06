package use_case.body_code_search;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class SearchInteractorTest {

    /**
     * Tests to ensure data and outputs are properly delegated into and by the search use case interactor.
     */
    @Test
    void testSearchGatewayDelegationOutput() {
        SearchInputData inputData = new SearchInputData.SearchInputDataBuilder(false).build();
        SearchOutputData gatewayOutput = new SearchOutputData(java.util.List.of("ID"), java.util.List.of());
        SearchInputData[] receivedInput = new SearchInputData[1];
        SearchOutputData[] presentedOutput = new SearchOutputData[1];
        SearchGateway gateway = input -> {
            receivedInput[0] = input;
            return gatewayOutput;
        };
        SearchOutputBoundary outputBoundary = output -> presentedOutput[0] = output;
        SearchInteractor interactor = new SearchInteractor(gateway, outputBoundary);

        interactor.execute(inputData);

        assertSame(inputData, receivedInput[0]);
        assertSame(gatewayOutput, presentedOutput[0]);
    }
}