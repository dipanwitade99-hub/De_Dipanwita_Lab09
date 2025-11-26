import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreamsFrame extends JFrame {

    private final JTextArea originalArea = new JTextArea();
    private final JTextArea filteredArea = new JTextArea();
    private final JTextField searchField = new JTextField(20);

    private Path loadedFilePath = null;

    public DataStreamsFrame() {
        super("Data Streams – File Search");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        originalArea.setEditable(false);
        filteredArea.setEditable(false);

        JScrollPane leftScroll = new JScrollPane(originalArea);
        JScrollPane rightScroll = new JScrollPane(filteredArea);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftScroll,
                rightScroll
        );
        splitPane.setDividerLocation(450);


        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);


        JButton loadBtn = new JButton("Load File");
        JButton searchBtn = new JButton("Search File");
        JButton quitBtn = new JButton("Quit");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loadBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(quitBtn);


        loadBtn.addActionListener(e -> loadFile());
        searchBtn.addActionListener(e -> searchFile());
        quitBtn.addActionListener(e -> System.exit(0));


        setLayout(new BorderLayout());
        add(searchPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        int choice = chooser.showOpenDialog(this);

        if (choice == JFileChooser.APPROVE_OPTION) {
            loadedFilePath = chooser.getSelectedFile().toPath();
            try {
                List<String> allLines = Files.readAllLines(loadedFilePath);
                originalArea.setText(String.join("\n", allLines));
                filteredArea.setText("");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not read file.\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchFile() {
        if (loadedFilePath == null) {
            JOptionPane.showMessageDialog(this,
                    "Load a file first!",
                    "No File Loaded",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter a search string!",
                    "Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Stream<String> lineStream = Files.lines(loadedFilePath)) {

            List<String> results = lineStream
                    .filter(line -> line.toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());

            filteredArea.setText(String.join("\n", results));

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error filtering file.\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
