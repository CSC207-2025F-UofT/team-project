package view.researcher;

import interface_adapter.graphs.GraphData;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchState;
import interface_adapter.researcher_data_fetch.ResearcherDataFetchViewModel;
import interface_adapter.researcher_graph_stats.ResearcherGraphController;
import interface_adapter.researcher_graph_stats.ResearcherGraphViewModel;
import interface_adapter.researcher_graph_stats.ResearcherGraphViewModelListener;
import javafx.embed.swing.JFXPanel;

import view.GraphGenerator;

import javax.swing.*;
import java.awt.*;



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
        model.addListener(this);

        btn.add(attention, BorderLayout.WEST);
        btn.add(back,BorderLayout.EAST);

        attention.addActionListener(e->requestGraph("Attention"));

        main.add(btn, BorderLayout.NORTH);
        add(main);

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
        GraphData data = model.getState().getData();
        if(data == null){return;}
        try {
            memGraph = generator.generateGraph(data);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        main.add(memGraph, BorderLayout.SOUTH);
        main.revalidate();
        main.repaint();
    }
}
