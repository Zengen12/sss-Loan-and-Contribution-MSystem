package sss_loginsystem;

import Admin.LoginForm;
import Admin.UserStore;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AdminPanel extends JFrame {

    private static final String REGISTRATIONS_FILE = "Registrations.txt";
    private static final String CONTRIBUTIONS_FILE = "Contributions.txt";
    private static final String LOANS_FILE = "Loans.txt";

    private final Color NAVY = new Color(15, 44, 94);
    private final Color BLUE_ACCENT = new Color(24, 100, 171);
    private final Color BG_LIGHT = new Color(245, 247, 250);

    private final String adminUsername;

    private DefaultTableModel membersModel;
    private DefaultTableModel contributionsModel;
    private DefaultTableModel loansModel;

    public AdminPanel(String adminUsername) {
        this.adminUsername = (adminUsername != null && !adminUsername.isEmpty())
                ? adminUsername : "admin";

        setTitle("Admin Dashboard - SSS Monitoring System");
        setSize(1020, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_LIGHT);

        add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Tahoma", Font.BOLD, 13));
        tabs.setBackground(Color.WHITE);
        tabs.setBorder(new EmptyBorder(15, 25, 25, 25));

        tabs.addTab("Members", createMembersTab());
        tabs.addTab("Contributions", createContributionsTab());
        tabs.addTab("Loans", createLoansTab());

        add(tabs, BorderLayout.CENTER);

        loadMembersFromFile();
        loadContributionsFromFile();
        loadLoansFromFile();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel titleLabel = new JLabel("Admin Dashboard — Signed in as: " + adminUsername);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 18));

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

        header.add(titleLabel, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }

    // =========================================================================
    // TAB 1: ADD OR DELETE MEMBERS
    // =========================================================================
    private JPanel createMembersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 8));
        formPanel.setBackground(Color.WHITE);

        JTextField txtSss = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtDob = new JTextField();
        JTextField txtMobile = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtUserId = new JTextField();
        JPasswordField txtPassword = new JPasswordField();

        formPanel.add(labeledField("SSS Number", txtSss));
        formPanel.add(labeledField("Full Name", txtName));
        formPanel.add(labeledField("DOB (MM-DD-YYYY)", txtDob));
        formPanel.add(labeledField("Mobile Number", txtMobile));
        formPanel.add(labeledField("Email Address", txtEmail));
        formPanel.add(labeledField("User ID", txtUserId));
        formPanel.add(labeledField("Password", txtPassword));

        JButton addBtn = styledButton("Add Member", BLUE_ACCENT);
        addBtn.addActionListener(e -> {
            String sss = txtSss.getText().trim();
            String name = txtName.getText().trim();
            String dob = txtDob.getText().trim();
            String mobile = txtMobile.getText().trim();
            String email = txtEmail.getText().trim();
            String userId = txtUserId.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();

            if (sss.isEmpty() || name.isEmpty() || dob.isEmpty()
                    || mobile.isEmpty() || email.isEmpty()
                    || userId.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all member fields.",
                        "Missing Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (userIdExists(userId)) {
                JOptionPane.showMessageDialog(this, "A member with User ID '" + userId + "' already exists.",
                        "Duplicate Member", JOptionPane.WARNING_MESSAGE);
                return;
            }

            appendRegistrationRecord(sss, name, dob, mobile, email, userId, password);
            UserStore.addUser(userId, password);
            membersModel.addRow(new Object[]{userId, name, sss, dob, mobile, email});

            txtSss.setText("");
            txtName.setText("");
            txtDob.setText("");
            txtMobile.setText("");
            txtEmail.setText("");
            txtUserId.setText("");
            txtPassword.setText("");

            JOptionPane.showMessageDialog(this, "Member added.");
        });

        JPanel addWrapper = new JPanel(new BorderLayout());
        addWrapper.setBackground(Color.WHITE);
        addWrapper.add(new JLabel(" "), BorderLayout.NORTH);
        addWrapper.add(addBtn, BorderLayout.SOUTH);
        formPanel.add(addWrapper);

        String[] cols = {"User ID", "Full Name", "SSS Number", "Date of Birth", "Mobile", "Email"};
        membersModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(membersModel);
        table.setRowHeight(30);
        table.getTableHeader().setReorderingAllowed(false);

        JButton deleteBtn = styledButton("Delete Selected Member", new Color(176, 32, 32));
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a member row to delete.");
                return;
            }
            String targetUserId = String.valueOf(membersModel.getValueAt(row, 0));
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete member '" + targetUserId + "' from Registrations.txt?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                deleteMemberFromFile(targetUserId);
                membersModel.removeRow(row);
                JOptionPane.showMessageDialog(this, "Member deleted.");
            }
        });

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(Color.WHITE);
        bottomBar.add(deleteBtn);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // TAB 2: ADD CONTRIBUTIONS & MARK PAID
    // =========================================================================
    private JPanel createContributionsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        formPanel.setBackground(Color.WHITE);

        JTextField txtSss = new JTextField(12);
        JTextField txtMonth = new JTextField(10);
        txtMonth.setText(LocalDate.now().toString().substring(0, 7));
        JTextField txtAmount = new JTextField("1000.00", 10);

        JButton addContribBtn = styledButton("Add Contribution", BLUE_ACCENT);
        addContribBtn.addActionListener(e -> {
            String sssInput = txtSss.getText().trim();
            String month = txtMonth.getText().trim();
            String amountStr = txtAmount.getText().trim();

            if (sssInput.isEmpty() || month.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter SSS Number and Month.");
                return;
            }
            String[] member = findMemberBySss(sssInput);
            if (member == null) {
                JOptionPane.showMessageDialog(this, "No member found with SSS number " + sssInput + ".",
                        "Member Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double amount;
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric amount.");
                return;
            }

            String id = "C-" + (contributionsModel.getRowCount() + 1);
            String formattedAmount = String.format("%.2f", amount);
            contributionsModel.addRow(new Object[]{id, member[1], month, formattedAmount, "Unpaid"});
            saveContributionsToFile();
            txtSss.setText("");
        });

        formPanel.add(labeledField("SSS Number", txtSss));
        formPanel.add(labeledField("Month (YYYY-MM)", txtMonth));
        formPanel.add(labeledField("Amount", txtAmount));

        JPanel btnWrap = new JPanel(new BorderLayout());
        btnWrap.setBackground(Color.WHITE);
        btnWrap.add(new JLabel(" "), BorderLayout.NORTH);
        btnWrap.add(addContribBtn, BorderLayout.SOUTH);
        formPanel.add(btnWrap);

        String[] cols = {"Contribution ID", "SSS Number", "Month", "Amount", "Status"};
        contributionsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(contributionsModel);
        table.setRowHeight(30);
        table.getTableHeader().setReorderingAllowed(false);

        JButton markPaidBtn = styledButton("Mark Paid", new Color(24, 128, 56));
        markPaidBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a contribution row first.");
                return;
            }
            contributionsModel.setValueAt("Paid", row, 4);
            saveContributionsToFile();
        });

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(Color.WHITE);
        bottomBar.add(markPaidBtn);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // TAB 3: APPROVE OR REJECT LOANS
    // =========================================================================
    private JPanel createLoansTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        topForm.setBackground(Color.WHITE);

        JTextField txtSss = new JTextField(12);
        JComboBox<String> loanTypeBox = new JComboBox<>(new String[]{
            "Salary Loan", "Emergency Loan", "Multi-Purpose Loan"
        });
        JTextField txtAmount = new JTextField("5000.00", 10);

        JButton addLoanBtn = styledButton("Record Loan Request", BLUE_ACCENT);
        addLoanBtn.addActionListener(e -> {
            String sssInput = txtSss.getText().trim();
            String type = (String) loanTypeBox.getSelectedItem();
            String amtText = txtAmount.getText().trim();

            if (sssInput.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter SSS Number.");
                return;
            }
            String[] member = findMemberBySss(sssInput);
            if (member == null) {
                JOptionPane.showMessageDialog(this, "No member found with SSS number " + sssInput + ".",
                        "Member Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double amt;
            try {
                amt = Double.parseDouble(amtText);
                if (amt <= 0) {
                    JOptionPane.showMessageDialog(this, "Amount must be greater than 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid loan amount.");
                return;
            }

            int nextId = loansModel.getRowCount() + 1;
            loansModel.addRow(new Object[]{
                nextId, member[1], type, String.format("%.2f", amt), LocalDate.now().toString(), "Pending"
            });
            saveLoansToFile();
            txtSss.setText("");
        });

        topForm.add(labeledField("SSS Number", txtSss));
        topForm.add(labeledField("Loan Type", loanTypeBox));
        topForm.add(labeledField("Amount", txtAmount));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Color.WHITE);
        wrap.add(new JLabel(" "), BorderLayout.NORTH);
        wrap.add(addLoanBtn, BorderLayout.SOUTH);
        topForm.add(wrap);

        String[] cols = {"Loan ID", "SSS Number", "Type", "Amount", "Date", "Status"};
        loansModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(loansModel);
        table.setRowHeight(30);
        table.getTableHeader().setReorderingAllowed(false);

        JButton approveBtn = styledButton("Approve Loan", new Color(24, 128, 56));
        approveBtn.addActionListener(e -> updateLoanStatus(table, "Approved"));

        JButton rejectBtn = styledButton("Reject Loan", new Color(176, 32, 32));
        rejectBtn.addActionListener(e -> updateLoanStatus(table, "Rejected"));

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomBar.setBackground(Color.WHITE);
        bottomBar.add(approveBtn);
        bottomBar.add(rejectBtn);

        panel.add(topForm, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottomBar, BorderLayout.SOUTH);
        return panel;
    }

    private void updateLoanStatus(JTable table, String newStatus) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a loan row first.");
            return;
        }
        loansModel.setValueAt(newStatus, row, 5);
        saveLoansToFile();
    }

    // =========================================================================
    // FILE PERSISTENCE HELPERS
    // =========================================================================
    /** Compare SSS numbers ignoring dashes and spaces. */
    private static String normalizeSss(String s) {
        return s == null ? "" : s.replaceAll("[^0-9A-Za-z]", "");
    }

    /** Returns {userId, sssNumber as registered} or null if no member has that SSS number. */
    private String[] findMemberBySss(String sssInput) {
        File file = new File(REGISTRATIONS_FILE);
        if (!file.exists()) {
            return null;
        }
        String wanted = normalizeSss(sssInput);
        String sss = "", uid = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String t = line.trim();
                if (t.startsWith("SSS Number: ")) {
                    sss = t.substring("SSS Number: ".length()).trim();
                } else if (t.startsWith("User ID: ")) {
                    uid = t.substring("User ID: ".length()).trim();
                } else if (t.startsWith("====")) {
                    if (!uid.isEmpty() && normalizeSss(sss).equals(wanted)) {
                        return new String[]{uid, sss};
                    }
                    sss = uid = "";
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private boolean userIdExists(String userId) {
        for (int i = 0; i < membersModel.getRowCount(); i++) {
            if (userId.equalsIgnoreCase(String.valueOf(membersModel.getValueAt(i, 0)))) {
                return true;
            }
        }
        return false;
    }

    private void appendRegistrationRecord(String sss, String name, String dob,
            String mobile, String email, String userId, String password) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REGISTRATIONS_FILE, true))) {
            writer.write("SSS REGISTRATION RECORD");
            writer.newLine();
            writer.write("============================");
            writer.newLine();
            writer.write("SSS Number: " + sss);
            writer.newLine();
            writer.write("Full Name: " + name);
            writer.newLine();
            writer.write("Date of Birth: " + dob);
            writer.newLine();
            writer.write("Mobile Number: " + mobile);
            writer.newLine();
            writer.write("Email Address: " + email);
            writer.newLine();
            writer.write("User ID: " + userId);
            writer.newLine();
            writer.write("Password: " + password);
            writer.newLine();
            writer.write("============================");
            writer.newLine();
            writer.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving member: " + e.getMessage());
        }
    }

    private void loadMembersFromFile() {
        membersModel.setRowCount(0);
        File file = new File(REGISTRATIONS_FILE);
        if (!file.exists()) {
            return;
        }

        String sss = "", name = "", dob = "", mobile = "", email = "", userId = "";
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String t = line.trim();
                if (t.startsWith("SSS Number: ")) {
                    sss = t.substring("SSS Number: ".length()).trim();
                } else if (t.startsWith("Full Name: ")) {
                    name = t.substring("Full Name: ".length()).trim();
                } else if (t.startsWith("Date of Birth: ")) {
                    dob = t.substring("Date of Birth: ".length()).trim();
                } else if (t.startsWith("Mobile Number: ")) {
                    mobile = t.substring("Mobile Number: ".length()).trim();
                } else if (t.startsWith("Email Address: ")) {
                    email = t.substring("Email Address: ".length()).trim();
                } else if (t.startsWith("User ID: ")) {
                    userId = t.substring("User ID: ".length()).trim();
                } else if (t.startsWith("====") && !userId.isEmpty()) {
                    membersModel.addRow(new Object[]{userId, name, sss, dob, mobile, email});
                    sss = name = dob = mobile = email = userId = "";
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void deleteMemberFromFile(String targetUserId) {
        File file = new File(REGISTRATIONS_FILE);
        if (!file.exists()) {
            return;
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        List<String> block = new ArrayList<>();
        List<String> updated = new ArrayList<>();
        boolean inRecord = false;
        boolean matchesTarget = false;

        for (String line : lines) {
            String t = line.trim();
            if ("SSS REGISTRATION RECORD".equals(t)) {
                if (inRecord && !matchesTarget) {
                    updated.addAll(block);
                }
                block.clear();
                inRecord = true;
                matchesTarget = false;
                block.add(line);
            } else if (inRecord) {
                block.add(line);
                if (t.equals("User ID: " + targetUserId)) {
                    matchesTarget = true;
                }
                if (t.startsWith("====")) {
                    if (!matchesTarget) {
                        updated.addAll(block);
                    }
                    block.clear();
                    inRecord = false;
                    matchesTarget = false;
                }
            } else {
                updated.add(line);
            }
        }
        if (inRecord && !matchesTarget) {
            updated.addAll(block);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (String line : updated) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveContributionsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CONTRIBUTIONS_FILE, false))) {
            for (int i = 0; i < contributionsModel.getRowCount(); i++) {
                writer.write(
                        contributionsModel.getValueAt(i, 0) + "|"
                        + contributionsModel.getValueAt(i, 1) + "|"
                        + contributionsModel.getValueAt(i, 2) + "|"
                        + contributionsModel.getValueAt(i, 3) + "|"
                        + contributionsModel.getValueAt(i, 4)
                );
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadContributionsFromFile() {
        contributionsModel.setRowCount(0);
        File file = new File(CONTRIBUTIONS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5) {
                    contributionsModel.addRow(new Object[]{parts[0], parts[1], parts[2], parts[3], parts[4]});
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveLoansToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOANS_FILE, false))) {
            for (int i = 0; i < loansModel.getRowCount(); i++) {
                writer.write(
                        loansModel.getValueAt(i, 0) + "|"
                        + loansModel.getValueAt(i, 1) + "|"
                        + loansModel.getValueAt(i, 2) + "|"
                        + loansModel.getValueAt(i, 3) + "|"
                        + loansModel.getValueAt(i, 4) + "|"
                        + loansModel.getValueAt(i, 5)
                );
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadLoansFromFile() {
        loansModel.setRowCount(0);
        File file = new File(LOANS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    loansModel.addRow(new Object[]{parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]});
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private JPanel labeledField(String labelText, JComponent field) {
        JPanel box = new JPanel(new GridLayout(2, 1, 0, 3));
        box.setBackground(Color.WHITE);
        box.add(new JLabel(labelText));
        box.add(field);
        return box;
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(170, 34));
        return btn;
    }
}