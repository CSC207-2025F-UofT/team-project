package view.researcher;

import interface_adapter.graphs.GraphData;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchState;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchViewModel;
import interface_adapter.researcher_graph_stats.ResearcherGraphController;
import interface_adapter.researcher_graph_stats.ResearcherGraphState;
import interface_adapter.researcher_graph_stats.ResearcherGraphViewModel;
import interface_adapter.researcher_graph_stats.ResearcherGraphViewModelListener;
import javafx.embed.swing.JFXPanel;

import view.GraphGenerator;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class ResearcherGraphAttentionView extends JPanel implements ResearcherGraphViewModelListener {
    private final ResearcherGraphViewModel model;
    private ResearcherGraphController controller;
    private GraphGenerator generator;
    private final ResearcherDataFetchViewModel fetchModel;

    private final JPanel main = new JPanel(new BorderLayout());
    private final JButton back = new JButton("Back");
    private final JButton attention = new JButton("Attention");


    private final JPanel btn = new JPanel();

    private JFXPanel memGraph = new JFXPanel();




    public ResearcherGraphAttentionView(ResearcherGraphViewModel model, ResearcherGraphController controller,
                                   GraphGenerator generator, ResearcherDataFetchViewModel fetchModel){
        this.model = model;
        this.controller = controller;
        this.fetchModel = fetchModel;
        this.generator = generator;
        setLayout(new BorderLayout());
        model.addListener(this);

        btn.add(attention, BorderLayout.WEST);
        btn.add(back,BorderLayout.EAST);

        attention.addActionListener(e->requestGraph("Attention"));

        main.add(btn, BorderLayout.NORTH);
        main.add(memGraph, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);

    }

    public void requestGraph(String type){
        ResearcherDataFetchState state = fetchModel.getState();
        controller.execute(state.getStart(), state.getFinish(), type, state.getType());
    }

    public void setGraphNavigation(Runnable navigation) {
        back.addActionListener(e -> navigation.run());
    }

    @Override
    public void stateChanged() {
        if(!isShowing()){
            return;
        }
        ResearcherGraphState state = model.getState();
        GraphData data = new GraphData.GraphDataBuilder(GraphData.GraphType.LINE)
                        .title(state.getTitle())
                        .xAxisTitle(state.getxTitle())
                        .yAxisTitle(state.getyTitle())
                        .xValuesLine((List<Double>) (Object)state.getxVal())
                        .yValuesLine(state.getyVal())
                        .build();



        if(data == null){return;}
        try {
            main.remove(memGraph);

            memGraph = generator.generateGraph(data);
            memGraph.setPreferredSize(new Dimension(700, 450));

            main.add(memGraph, BorderLayout.CENTER);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        main.revalidate();
        main.repaint();
    }
}
