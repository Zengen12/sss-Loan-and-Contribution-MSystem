package sss_loginsystem;

import Admin.LoginForm;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MemberPanel extends JFrame {

    private static final String REGISTRATIONS_FILE = "Registrations.txt";
    private static final String CONTRIBUTIONS_FILE = "Contributions.txt";
    private static final String LOANS_FILE = "Loans.txt";

    private final Color NAVY = new Color(15, 44, 94);
    private final Color BLUE_ACCENT = new Color(24, 100, 171);
    private final Color BG_LIGHT = new Color(245, 247, 250);
    private DefaultTableModel profileTableModel;
    private JLabel welcomeLabel;
    private String fullName;
    private String userId;
    private String sssNumber;
    private String email;
    private String mobile;
    private String dob;

    // Contribution Loan tab components
    private JTextField sssSearchField;
    private JLabel memberInfoLabel;
    private DefaultTableModel contribModel;
    private DefaultTableModel appliedLoansModel;

    public MemberPanel(String userId, String fullName, String sssNumber, String email, String mobile, String dob) {
        setTitle("MemberPanel");
        setSize(950, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_LIGHT);
        this.userId = userId;
        this.fullName = fullName;
        this.sssNumber = sssNumber;
        this.email = email;
        this.mobile = mobile;
        this.dob = dob;
        // 1. Top Header Bar
        add(createHeader(), BorderLayout.NORTH);

        // 2. Main Content with Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        tabs.setBorder(new EmptyBorder(15, 25, 25, 25));

        JPanel contributionLoanTab = createContributionLoanTab();

        tabs.addTab("My Profile", createProfileTab());
        tabs.addTab("Contribution Loan", contributionLoanTab);
        tabs.addTab("Apply for Loan", createLoanTab());

        // Every time the Contribution Loan tab is opened, re-run the search so
        // newly applied loans (and admin status changes) are shown.
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == contributionLoanTab) {
                searchBySss(false);
            }
        });

        tabs.setSelectedIndex(0);

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel welcomeLabel = new JLabel("Welcome: " + fullName);
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Tahoma", Font.BOLD, 18));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Logged out!");
            LoginForm login = new LoginForm();
            login.setVisible(true);
            login.setLocationRelativeTo(null);
            dispose();
        });

        header.add(welcomeLabel, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel createProfileTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 10, 20, 10));

        String[][] profileData = {
            {"User ID", userId},
            {"Full Name", fullName},
            {"SS Number", sssNumber},
            {"Email", email},
            {"Contact Number", mobile},
            {"Date of Birth", dob}
        };
        String[] columns = {"Field", "Details"};

        profileTableModel = new DefaultTableModel(profileData, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(profileTableModel);
        table.setRowHeight(36);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setTableHeader(null);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(600, 200));

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setBackground(Color.WHITE);
        wrapper.add(scroll);

        panel.add(wrapper, BorderLayout.NORTH);
        return panel;
    }

    private void openEditProfileDialog() {
        String currentName = String.valueOf(profileTableModel.getValueAt(1, 1));
        String currentEmail = String.valueOf(profileTableModel.getValueAt(3, 1));
        String currentContact = String.valueOf(profileTableModel.getValueAt(4, 1));

        JTextField nameField = new JTextField(currentName, 24);
        JTextField emailField = new JTextField(currentEmail, 24);
        JTextField contactField = new JTextField(currentContact, 24);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Contact Number:"));
        formPanel.add(contactField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    formPanel,
                    "Edit Profile",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String updatedName = nameField.getText().trim();
            String updatedEmail = emailField.getText().trim();
            String updatedContact = contactField.getText().trim();

            if (updatedName.isEmpty() || updatedEmail.isEmpty() || updatedContact.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Full Name, Email, and Contact Number cannot be empty.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE
                );
                continue;
            }

            profileTableModel.setValueAt(updatedName, 1, 1);
            profileTableModel.setValueAt(updatedEmail, 3, 1);
            profileTableModel.setValueAt(updatedContact, 4, 1);
            welcomeLabel.setText("Welcome, " + updatedName);
            return;
        }
    }

    // =========================================================================
    // CONTRIBUTION LOAN TAB: search a member by SSS number, show contributions
    // and the loans that member has applied for.
    // =========================================================================
    private JPanel createContributionLoanTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 10, 20, 10));

        // --- Search row ---
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        searchRow.setBackground(Color.WHITE);

        sssSearchField = new JTextField(sssNumber == null ? "" : sssNumber, 16);
        sssSearchField.setPreferredSize(new Dimension(200, 35));

        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(BLUE_ACCENT);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);
        searchBtn.setPreferredSize(new Dimension(110, 35));
        searchBtn.addActionListener(e -> searchBySss(true));
        sssSearchField.addActionListener(e -> searchBySss(true)); // Enter key

        JPanel fieldGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        fieldGroup.setBackground(Color.WHITE);
        fieldGroup.add(new JLabel("SSS Number"));
        fieldGroup.add(sssSearchField);

        JPanel btnWrap = new JPanel(new BorderLayout());
        btnWrap.setBackground(Color.WHITE);
        btnWrap.add(new JLabel(" "), BorderLayout.NORTH);
        btnWrap.add(searchBtn, BorderLayout.SOUTH);

        searchRow.add(fieldGroup);
        searchRow.add(btnWrap);

        memberInfoLabel = new JLabel("Enter an SSS number and click Search.");
        memberInfoLabel.setFont(new Font("Tahoma", Font.BOLD, 13));
        memberInfoLabel.setForeground(NAVY);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(searchRow, BorderLayout.NORTH);
        top.add(memberInfoLabel, BorderLayout.SOUTH);

        // --- Contributions table ---
        contribModel = new DefaultTableModel(
                new String[]{"Contribution ID", "Month", "Amount", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable contribTable = new JTable(contribModel);
        contribTable.setRowHeight(28);
        contribTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane contribScroll = new JScrollPane(contribTable);
        contribScroll.setBorder(BorderFactory.createTitledBorder("Contributions"));

        // --- Applied loans table ---
        appliedLoansModel = new DefaultTableModel(
                new String[]{"Loan ID", "Type", "Amount", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable loansTable = new JTable(appliedLoansModel);
        loansTable.setRowHeight(28);
        loansTable.getTableHeader().setReorderingAllowed(false);
        JScrollPane loansScroll = new JScrollPane(loansTable);
        loansScroll.setBorder(BorderFactory.createTitledBorder("Applied Loans"));

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 12));
        tables.setBackground(Color.WHITE);
        tables.add(contribScroll);
        tables.add(loansScroll);

        panel.add(top, BorderLayout.NORTH);
        panel.add(tables, BorderLayout.CENTER);

        // Show the logged-in member's own records right away.
        searchBySss(false);
        return panel;
    }

    /**
     * Looks up the member in Registrations.txt by SSS number and fills the
     * contributions and applied-loans tables with that member's records.
     */
    private void searchBySss(boolean showMessages) {
        String sss = sssSearchField.getText().trim();
        contribModel.setRowCount(0);
        appliedLoansModel.setRowCount(0);

        if (sss.isEmpty()) {
            memberInfoLabel.setText("Enter an SSS number and click Search.");
            if (showMessages) {
                JOptionPane.showMessageDialog(this, "Please enter an SSS number.",
                        "Missing Input", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        String[] member = findMemberBySss(sss); // {userId, fullName, sssNumber}
        if (member == null) {
            memberInfoLabel.setText("No member found with SSS number: " + sss);
            if (showMessages) {
                JOptionPane.showMessageDialog(this, "No member found with SSS number " + sss + ".",
                        "Not Found", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        }

        memberInfoLabel.setText("Member: " + member[1] + "   |   SSS No.: " + member[2]
                + "   |   User ID: " + member[0]);
        loadContributionsFor(member[2], member[0], contribModel);
        loadLoansFor(member[2], member[0], appliedLoansModel);
    }

    /** Compare SSS numbers ignoring dashes and spaces (33-1234567-8 == 3312345678). */
    private static String normalizeSss(String s) {
        return s == null ? "" : s.replaceAll("[^0-9A-Za-z]", "");
    }

    private String[] findMemberBySss(String sssInput) {
        File file = new File(REGISTRATIONS_FILE);
        if (!file.exists()) {
            return null;
        }
        String wanted = normalizeSss(sssInput);
        String sss = "", name = "", uid = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String t = line.trim();
                if (t.startsWith("SSS Number: ")) {
                    sss = t.substring("SSS Number: ".length()).trim();
                } else if (t.startsWith("Full Name: ")) {
                    name = t.substring("Full Name: ".length()).trim();
                } else if (t.startsWith("User ID: ")) {
                    uid = t.substring("User ID: ".length()).trim();
                } else if (t.startsWith("====")) {
                    if (!uid.isEmpty() && normalizeSss(sss).equals(wanted)) {
                        return new String[]{uid, name, sss};
                    }
                    sss = name = uid = "";
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** A record belongs to the member if its key is their SSS number (or, for older records, their User ID). */
    private static boolean belongsTo(String key, String sss, String uid) {
        String k = key == null ? "" : key.trim();
        return normalizeSss(k).equals(normalizeSss(sss)) || k.equalsIgnoreCase(uid);
    }

    // Contributions.txt format: id|sssNumber|month|amount|status
    private void loadContributionsFor(String sss, String uid, DefaultTableModel model) {
        model.setRowCount(0);
        File file = new File(CONTRIBUTIONS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 5 && belongsTo(p[1], sss, uid)) {
                    model.addRow(new Object[]{p[0], p[2], p[3], p[4]});
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Loans.txt format: id|sssNumber|type|amount|date|status
    private void loadLoansFor(String sss, String uid, DefaultTableModel model) {
        model.setRowCount(0);
        File file = new File(LOANS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 6 && belongsTo(p[1], sss, uid)) {
                    model.addRow(new Object[]{p[0], p[2], p[3], p[4], p[5]});
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Next loan ID = highest ID already in Loans.txt + 1 (shared with the admin panel). */
    private int nextLoanId() {
        int max = 0;
        File file = new File(LOANS_FILE);
        if (!file.exists()) {
            return 1;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 6) {
                    try {
                        max = Math.max(max, Integer.parseInt(p[0].trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return max + 1;
    }

    private boolean appendLoanToFile(int id, String type, String amount, String date) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOANS_FILE, true))) {
            writer.write(id + "|" + sssNumber + "|" + type + "|" + amount + "|" + date + "|Pending");
            writer.newLine();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving loan: " + e.getMessage());
            return false;
        }
    }

    // =========================================================================
    // APPLY FOR LOAN TAB
    // =========================================================================
    private JPanel createLoanTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 10, 20, 10));

        // Top Form Row: Loan Type, Amount, Submit Button
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        formPanel.setBackground(Color.WHITE);

        JPanel typeGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        typeGroup.setBackground(Color.WHITE);
        JComboBox<String> loanTypeBox = new JComboBox<>(new String[]{
            "Salary Loan", "Emergency Loan", "Multi-Purpose Loan"
        });
        loanTypeBox.setPreferredSize(new Dimension(220, 35));
        typeGroup.add(new JLabel("Loan Type"));
        typeGroup.add(loanTypeBox);

        JPanel amountGroup = new JPanel(new GridLayout(2, 1, 0, 4));
        amountGroup.setBackground(Color.WHITE);
        JTextField amountField = new JTextField("5000.00");
        amountField.setPreferredSize(new Dimension(180, 35));
        amountGroup.add(new JLabel("Amount"));
        amountGroup.add(amountField);

        JButton submitBtn = new JButton("Submit Application");
        submitBtn.setBackground(BLUE_ACCENT);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setPreferredSize(new Dimension(160, 35));

        // Table below form
        String[] cols = {"Loan ID", "Type", "Amount", "Date", "Status"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable loanTable = new JTable(tableModel);
        loanTable.setRowHeight(32);

        // Show loans this member already applied for (saved in Loans.txt).
        loadLoansFor(sssNumber, userId, tableModel);

        submitBtn.addActionListener(e -> {
            String type = (String) loanTypeBox.getSelectedItem();
            String amountText = amountField.getText().trim();
            try {
                double amount = Double.parseDouble(amountText);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter a valid amount greater than 0.");
                    return;
                }
                if (sssNumber == null || sssNumber.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Your SSS number could not be determined. Please log in again.");
                    return;
                }
                String formattedAmount = String.format("%.2f", amount);
                String today = LocalDate.now().toString();

                // Save to Loans.txt so it appears in the Contribution Loan tab
                // and in the admin's Loans tab.
                if (!appendLoanToFile(nextLoanId(), type, formattedAmount, today)) {
                    return;
                }
                loadLoansFor(sssNumber, userId, tableModel);
                // Point the Contribution Loan tab back at this member and refresh it.
                sssSearchField.setText(sssNumber == null ? "" : sssNumber);
                searchBySss(false);
                JOptionPane.showMessageDialog(this, "Loan application submitted! You can see it in the Contribution Loan tab.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number for Amount.");
            }
        });

        // Align button near bottom of inputs
        JPanel btnWrapper = new JPanel(new BorderLayout());
        btnWrapper.setBackground(Color.WHITE);
        btnWrapper.add(new JLabel(" "), BorderLayout.NORTH);
        btnWrapper.add(submitBtn, BorderLayout.SOUTH);

        formPanel.add(typeGroup);
        formPanel.add(amountGroup);
        formPanel.add(btnWrapper);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(loanTable), BorderLayout.CENTER);
        return panel;
    }

    private static double loanRate(String loanType) {
        switch (loanType) {
            case "Emergency Loan ":
                return .050;
            case "Multi-purpose Loan":
                return 0.80;
            default:
                return 1.00;
        }
    }

}