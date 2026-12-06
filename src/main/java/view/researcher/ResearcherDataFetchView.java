package view.researcher;

import interface_adapter.researcher_data_fetch.*;
import use_case.researcher_graph_stats.ResearcherGraphInputData;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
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
    private final JLabel dateFormatHint =
            new JLabel("Enter dates in the format yyyy-mm-dd (e.g. 2026-12-06)", SwingConstants.CENTER);
    private final JButton nextMem = new JButton("Next");

    LocalDate startDate;
    LocalDate endDate;
    String testType;

    private final DefaultTableModel model =new DefaultTableModel(new String[]{"Date", "Mood", "Test Type",
            "Score","Productivity"}, 0);
    private final JTable table = new JTable(model);
    JScrollPane pane = new JScrollPane(table);

    JComboBox<String> dropMenu = new JComboBox<>(new String[]{"Test type", "Attention", "Memory", "All"});

    public ResearcherDataFetchView(ResearcherDataFetchViewModel dataFetchViewModel, ResearcherDataFetchController controller){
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
        JPanel dateSection = new JPanel(new BorderLayout());
        dateSection.add(dateFormatHint, BorderLayout.NORTH);
        dateSection.add(dateF, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout());
        top.add(dateSection, BorderLayout.NORTH);
        top.add(rsr, BorderLayout.CENTER);


        nextMem.setSize(70,50);
        add(top,BorderLayout.NORTH);
        add(nextMem, BorderLayout.SOUTH);
        add(pane, BorderLayout.CENTER);

        pane.setVisible(false);

        dataFetch.addActionListener(e -> {

            DateTimeFormatter format =
                    DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);


            try {
                startDate = LocalDate.parse(txtStr.getText().trim(), format);
                endDate = LocalDate.parse(txtFin.getText().trim(), format);
            } catch(DateTimeParseException ex){
                JOptionPane.showMessageDialog(
                        this, "Invalid date format");
                return;

            }

            if (startDate.isAfter(endDate)) {
                JOptionPane.showMessageDialog(
                        this, "Invalid date range. Please enter yyyy-mm-dd.");
                return;
            }

            testType = Objects.requireNonNull(dropMenu.getSelectedItem()).toString();

            this.controller.fetchAll(startDate, endDate,testType);

        });;

    }

    /**
     * @param records
     */
    public void updateTable(List<CognitiveDataTable> records){
        model.setRowCount(0);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("uuuu-MM-dd");
        for(CognitiveDataTable record: records){
            Object[] row = {
                    record.getDate().format(format),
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
        if("Memory".equals(testType)){
            state.setType(ResearcherGraphInputData.GraphType.MEMORY);
        }
        else if("Attention".equals(testType)){
            state.setType(ResearcherGraphInputData.GraphType.ATTENTION);
        }
        else if("All".equals(testType)){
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
