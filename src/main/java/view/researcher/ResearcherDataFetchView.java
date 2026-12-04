package view.researcher;

import interface_adapter.researcher_data_fetch.*;
import use_case.researcher_graph_stats.ResearcherGraphInputData;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class ResearcherDataFetchView extends JPanel implements ResearcherDataFetchViewModelListener {
    private final ResearcherDataFetchViewModel dataFetchViewModel;
    private ResearcherDataFetchController controller;

    private final JLabel researcher = new JLabel("Researcher");
    private final JButton dataFetch = new JButton("Acess Data");

    private final JTextField txtStr = new JTextField(20);

    private final JLabel lstr = new JLabel("Start date:");

    private final JTextField txtFin = new JTextField(20);
    private final JLabel lfin = new JLabel("End date:");
    private final JButton nextMem = new JButton("Next");

    Date startDate;
    Date endDate;
    String testType;

    private final DefaultTableModel model =new DefaultTableModel(new String[]{"Date", "Mood", "Test Type",
            "Score","Productivity"}, 0);
    private final JTable table = new JTable(model);
    JScrollPane pane = new JScrollPane(table);

    JComboBox<String> dropMenu = new JComboBox<>(new String[]{"Test type", "Attention", "Memory", "All"});

    public ResearcherDataFetchView(ResearcherDataFetchViewModel dataFetchViewModel, ResearcherDataFetchController controller) throws ParseException {
        this.dataFetchViewModel = dataFetchViewModel;
        this.dataFetchViewModel.addListener(this);
        this.controller = controller;

        setLayout(new BorderLayout());
        JPanel rsr = new JPanel();
        rsr.add(researcher, BorderLayout.NORTH);
        JPanel btn = new JPanel();
        btn.add(dataFetch, BorderLayout.WEST);
        btn.add(dropMenu, BorderLayout.EAST);
        rsr.add(btn, BorderLayout.CENTER);

        JPanel strtD = new JPanel();
        strtD.add(lstr, BorderLayout.WEST);
        strtD.add(txtStr, BorderLayout.EAST);
        JPanel finD = new JPanel();
        finD.add(lfin,BorderLayout.WEST);
        finD.add(txtFin, BorderLayout.EAST);

        JPanel dateF = new JPanel();
        dateF.add(strtD,BorderLayout.WEST);
        dateF.add(finD, BorderLayout.EAST);
        BasicComboBoxRenderer renderer = new BasicComboBoxRenderer();
        renderer.setPreferredSize(new Dimension(200,30));
        dropMenu.setRenderer(renderer);
        add(dateF, BorderLayout.NORTH);
        add(btn, BorderLayout.CENTER);

        JPanel n = new JPanel(new BorderLayout());
        nextMem.setSize(70,50);
        n.add(pane,BorderLayout.NORTH);
        n.add(nextMem, BorderLayout.SOUTH);
        add(n, BorderLayout.SOUTH);

        pane.setVisible(false);

        dataFetch.addActionListener(e -> {

            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM-dd");

            format.setLenient(false);

            try {
                startDate = format.parse(txtStr.getText().trim());
                endDate = format.parse(txtFin.getText().trim());

                if (startDate.after(endDate)) {
                    JOptionPane.showMessageDialog(
                            this, "Invalid date range");
                    return;
                }

                testType = Objects.requireNonNull(dropMenu.getSelectedItem()).toString();

                controller.fetchAll(startDate, endDate,testType);

            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(
                        this, "Please enter dates in yyyy-MM-dd format");
            }
        });;

    }

    /**
     * @param records
     */
    public void updateTable(List<CognitiveDataTable> records){
        model.setRowCount(0);
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        for(CognitiveDataTable record: records){
            Object[] row = {
                    format.format(record.getDate()),
                    record.getMood(),
                    record.getTestType(),
                    record.getScore(),
                    record.getProductivity()
            };
            model.addRow(row);
        }

    }

    @Override
    public void stateChanged() {
        ResearcherDataFetchState state = dataFetchViewModel.getState();
        updateTable(state.getTable());
        pane.setVisible(true);
        revalidate();
        repaint();
        state.setStart(startDate);
        state.setFinish(endDate);
        state.setTestType(testType);
        if(testType.equals("Memory")){
            state.setType(ResearcherGraphInputData.GraphType.MEMORY);
        }
        else if(testType.equals("Attention")){
            state.setType(ResearcherGraphInputData.GraphType.ATTENTION);
        }
        else if(testType.equals("All")){
            state.setType(ResearcherGraphInputData.GraphType.MOOD);
        }

    }
    public void setGraphNavigation(Runnable navigation) {
        nextMem.addActionListener(e -> navigation.run());
    }

    public void setController(ResearcherDataFetchController controller) {
        this.controller = controller;
    }
}
