package use_case.researcher_graph_stats;

import entities.CognitiveData;
import interface_adapter.graphs.GraphData;
import use_case.get_data.get_dataDataAccessInterface;
import view.GraphGenerator;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static data_access.SupabaseCognitiveDataAccessObject.ATTENTION;
import static data_access.SupabaseCognitiveDataAccessObject.MEMORY;
import static use_case.researcher_graph_stats.ResearcherGraphInputData.GraphType.MOOD;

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

        for(CognitiveData record: records){
            boolean validDate = !record.getDate().before(inputData.getStart())&&!record.getDate().after(inputData.getFinish());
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

        GraphData graphData;

        switch(inputData.getGraphType()){
            case MOOD:
                for(CognitiveData filt: filter){
                    x1.add(filt.getMood());
                }
               graphData = new GraphData(GraphData.GraphType.BAR,"Mood vs Productivity", "Mood",
                       "Productivity", new ArrayList<>(), x1, y);
                break;

            case ATTENTION:
                for(CognitiveData filt: filter){
                    x2.add(filt.getCogTestResult());
                }
                graphData = new GraphData(GraphData.GraphType.LINE,"Attention vs Productivity", "Attention",
                        "Productivity", x2, new ArrayList<>(), y);
                break;
            case MEMORY:
                for(CognitiveData filt: filter){
                    x2.add(filt.getCogTestResult());
                }
                graphData = new GraphData(GraphData.GraphType.LINE,"Memory vs Productivity", "Memory",
                        "Productivity", x2, new ArrayList<>(), y);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + inputData.getTestType());
        }
        ResearcherGraphOutputData outputData = new ResearcherGraphOutputData(graphData);
        presenter.prepareSuccessView(outputData);

    }
}
