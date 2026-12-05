package interface_adapter.researcher_graph_stats;


import use_case.researcher_graph_stats.ResearcherGraphInputBoundary;
import use_case.researcher_graph_stats.ResearcherGraphInputData;

import java.time.LocalDate;
import java.util.Date;

public class ResearcherGraphController {
    private final ResearcherGraphInputBoundary UseCaseInteractor;

    public ResearcherGraphController(ResearcherGraphInputBoundary UseCaseInteractor) {
        this.UseCaseInteractor = UseCaseInteractor;
    }

    public void execute(LocalDate start, LocalDate finish, String testType, ResearcherGraphInputData.GraphType type) {
        final ResearcherGraphInputData inputData = new ResearcherGraphInputData(
                start, finish,testType,type);

        UseCaseInteractor.execute(inputData);
    }


    }
