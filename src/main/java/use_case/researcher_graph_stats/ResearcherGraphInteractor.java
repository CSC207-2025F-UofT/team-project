package use_case.researcher_graph_stats;

import entities.CognitiveData;

import use_case.get_data.get_dataDataAccessInterface;


import java.util.ArrayList;
import java.util.List;



public class ResearcherGraphInteractor implements ResearcherGraphInputBoundary{
    private final get_dataDataAccessInterface dao;
    private final ResearcherGraphOutputBoundary presenter;

    public ResearcherGraphInteractor(get_dataDataAccessInterface dao,
                                     ResearcherGraphOutputBoundary presenter){
        this.dao = dao;
        this.presenter = presenter;
    }

    @Override
    public void execute(ResearcherGraphInputData inputData) {
        List<CognitiveData> filter = new ArrayList<>();
        List<CognitiveData> records = dao.fetchAll();
        ResearcherGraphOutputData outputData;

        for(CognitiveData record: records){
            boolean validDate = !record.getDate().isBefore(inputData.getStart())&&!record.getDate().isAfter(inputData.getFinish());
            boolean validType = false;
            switch(inputData.getGraphType()){
                case MOOD:
                    validType = true;
                    break;
                case MEMORY:
                    validType = "Memory".equalsIgnoreCase(record.getCogTestType());
                    break;
                case ATTENTION:
                    validType = "Attention".equalsIgnoreCase(record.getCogTestType());
                    break;
            };
            if(validDate&&validType){
                filter.add(record);
            }
        }
        List<Double> y = new ArrayList<>();

        for(CognitiveData filt: filter){
            y.add(filt.getProductivityRating());

        }
        List<String> x1 = new ArrayList<>();
        List<Double> x2 = new ArrayList<>();

        switch(inputData.getGraphType()){
            case MOOD:
                for(CognitiveData filt: filter){
                    x1.add(filt.getMood());
                }
               outputData = new ResearcherGraphOutputData("BAR","Mood vs Productivity", "Mood",
                       "Productivity",(List<Object>) (Object)x1, y);
                break;

            case ATTENTION:
                for(CognitiveData filt: filter){
                    x2.add(filt.getCogTestResult());
                }
                outputData = new ResearcherGraphOutputData("LINE","Attention vs Productivity", "Attention",
                        "Productivity", (List<Object>) (Object)x2, y);
                break;
            case MEMORY:
                for(CognitiveData filt: filter){
                    x2.add(filt.getCogTestResult());
                }
                outputData = new ResearcherGraphOutputData("LINE","Memory vs Productivity", "Memory",
                        "Productivity", (List<Object>) (Object)x2, y);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + inputData.getTestType());
        }
        presenter.prepareSuccessView(outputData);

    }
}
