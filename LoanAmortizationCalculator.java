import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LoanAmortizationCalculator extends JFrame {

    // UI components
    private JLabel principalLabel = new JLabel("Loan Amount:");
    private JTextField principalField = new JTextField();
    private JLabel rateLabel = new JLabel("Annual Interest Rate (%):");
    private JTextField rateField = new JTextField();
    private JLabel termLabel = new JLabel("Loan Term (Years):");
    private JTextField termField = new JTextField();
    private JButton calculateButton = new JButton("Calculate Schedule");

    // Table to display the amortization schedule
    private JTable scheduleTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;

    // Formatter for currency and numbers
    private DecimalFormat currencyFormat = new DecimalFormat("###,##0.00");
    private DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    public LoanAmortizationCalculator() {
        // --- Frame Setup ---
        setTitle("Loan Amortization Calculator");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the frame on the screen

        // Use a BorderLayout for the main frame
        setLayout(new BorderLayout(10, 10));

        // --- Input Panel ---
        // Create a panel for the input fields and button
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.add(principalLabel);
        inputPanel.add(principalField);
        inputPanel.add(rateLabel);
        inputPanel.add(rateField);
        inputPanel.add(termLabel);
        inputPanel.add(termField);
        inputPanel.add(new JLabel("")); // Empty cell for alignment
        inputPanel.add(calculateButton);
        add(inputPanel, BorderLayout.NORTH);

        // --- Table Panel ---
        // Define the column names for the table in the specified order
        String[] columnNames = { "Date", "Opening Balance", "Installment", "Interest", "Principal", "Closing Balance" };
        tableModel = new DefaultTableModel(columnNames, 0);
        scheduleTable = new JTable(tableModel);

        // Set column widths and make table non-editable
        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(100);
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        scheduleTable.getColumnModel().getColumn(3).setPreferredWidth(80);
        scheduleTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        scheduleTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        scheduleTable.setEnabled(false);

        // Put the table in a scroll pane
        scrollPane = new JScrollPane(scheduleTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- Event Listener ---
        // Add an action listener to the calculate button
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateSchedule();
            }
        });

        // Make the frame visible
        setVisible(true);
    }

    private void calculateSchedule() {
        try {
            // Get user input and parse to numeric types
            double principal = Double.parseDouble(principalField.getText());
            double annualRate = Double.parseDouble(rateField.getText()) / 100.0;
            int termInYears = Integer.parseInt(termField.getText());

            // Check for valid input
            if (principal <= 0 || annualRate <= 0 || termInYears <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter positive values for all fields.", "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Convert to monthly values
            double monthlyRate = annualRate / 12.0;
            int numberOfPayments = termInYears * 12;

            // --- Calculate Monthly Installment ---
            // Formula: M = P [ r(1+r)^n ] / [ (1+r)^n – 1]
            double monthlyPayment = ((principal * monthlyRate) * Math.pow(1 + monthlyRate, numberOfPayments))
                    / (Math.pow(1 + monthlyRate, numberOfPayments) - 1);

            // --- Generate Amortization Table ---
            // Clear existing table data
            tableModel.setRowCount(0);

            double remainingBalance = principal;
            LocalDate currentDate = LocalDate.now();

            for (int i = 1; i <= numberOfPayments; i++) {
                // Calculate interest for the current month
                double interest = remainingBalance * monthlyRate;

                // Calculate principal paid this month
                double principalPaid = monthlyPayment - interest;

                // Calculate new remaining balance
                double closingBalance = remainingBalance - principalPaid;

                // Create a row of data with the specified order
                Object[] rowData = {
                        dateFormat.format(currentDate.plusMonths(i - 1)), // Date
                        currencyFormat.format(remainingBalance), // Opening Balance
                        currencyFormat.format(monthlyPayment), // Installment
                        currencyFormat.format(interest), // Interest
                        currencyFormat.format(principalPaid), // Principal
                        currencyFormat.format(Math.max(0, closingBalance)) // Closing Balance (ensure it's not negative)
                };

                // Add the row to the table model
                tableModel.addRow(rowData);

                // Update the remaining balance for the next iteration
                remainingBalance = closingBalance;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Run the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LoanAmortizationCalculator();
            }
        });
    }
}
