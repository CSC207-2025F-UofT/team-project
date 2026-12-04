package data_visualizer_app.use_case.load_from_csv;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVOutputBoundary;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LoadFromCSVInteractor implements LoadFromCSVInputBoundary
{
    private final LoadFromCSVDataAccessInterface loadFromCSVDataAccessObject;
    private final LoadFromCSVOutputBoundary loadFromCSVPresenter;

    public LoadFromCSVInteractor(LoadFromCSVDataAccessInterface loadFromCSVDataAccessObject,
                                 LoadFromCSVOutputBoundary loadFromCSVPresenter)
    {
        this.loadFromCSVDataAccessObject = loadFromCSVDataAccessObject;
        this.loadFromCSVPresenter = loadFromCSVPresenter;
    }

    @Override
    public void execute(LoadFromCSVInputData filePathPayload)
    {
        String filePath = filePathPayload.getFilePath();

        // Failure Checks, then call loadFromCSVPresenter.prepareFailView(msg);
        // Check if .csv
        if (checkNotCSV(filePath))
        {
            this.loadFromCSVPresenter.prepareFailView("File is not of type .csv.");
            return;
        }

        DataTable csvContentPayload = this.loadCSV(filePath);

        // Check if CSV content is loaded correctly
        if (csvContentPayload == null)
        {
            this.loadFromCSVPresenter.prepareFailView("Failed to load contents from .csv.");
            return;
        }

        // Store the data so the other use cases (filter, graph, export) can use it
        this.loadFromCSVDataAccessObject.saveWorkingSet(new WorkingSet(csvContentPayload));

        this.loadFromCSVPresenter.prepareSuccessView(new LoadFromCSVOutputData(
                csvContentPayload.getColumnNames(), csvContentPayload.getRowCount()));
    }

    private boolean checkNotCSV(String filePath)
    {
        int filePathLength = filePath.length();
        StringBuilder fileExtensionBuilder = new StringBuilder();

        for (int index = filePathLength - 1; index >= 0; index--)
        {
            if (filePath.charAt(index) == '.')
                break;

            fileExtensionBuilder.insert(0, filePath.charAt(index));
        }

        return !fileExtensionBuilder.toString().equals("csv");
    }

    /**
     * Reads the CSV into a DataTable. The first line is the column names.
     * Returns null if the file can't be read, has no header, or has a non-numeric
     * value or a row with the wrong number of values.
     */
    private DataTable loadCSV(String filePath)
    {
        final List<String> columnNames = new ArrayList<>();
        final List<List<Double>> rows = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath)))
        {
            String header = br.readLine();
            if (header == null || header.trim().isEmpty())
                return null;

            for (String name : header.split(","))
                columnNames.add(name.trim());

            String line;
            while ((line = br.readLine()) != null)
            {
                if (line.trim().isEmpty())
                    continue;

                String[] row = line.split(",");
                List<Double> values = new ArrayList<>();
                for (String s : row)
                {
                    if (!s.trim().matches("^-?(\\d+(\\.\\d*)?|\\.\\d+)$"))
                        return null;

                    values.add(Double.parseDouble(s.trim()));
                }

                rows.add(values);
            }

            return new DataTable(columnNames, rows);

        } catch (IOException | IllegalArgumentException e)
        {
            // IllegalArgumentException: a row had a different number of values than the header
            return null;
        }
    }
}
