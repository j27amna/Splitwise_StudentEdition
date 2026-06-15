/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author hp
 */
package splitwiseapp;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JOptionPane;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class User {
    private final String name;
    private double balance; 

    public User(String name) {
        this.name = name;
        this.balance = 0.0;
    }

    public String getName()                  { return name; }
    public double getBalance()               { return balance; }
    public void adjustBalance(double amount) { this.balance += amount; }

    @Override
    public String toString() { return name; }
}

class Expense {
    private final String description;
    private final double totalAmount;
    private final User paidBy;
    private Map<User, Double> shares;

    public Expense(String description, double totalAmount, User paidBy) {
        this.description = description;
        this.totalAmount = totalAmount;
        this.paidBy      = paidBy;
        this.shares      = new HashMap<>();
    }

    public String getDescription(){ 
        return description;
    }
    public double getTotalAmount(){ 
        return totalAmount;
    }
    public User   getPaidBy(){ 
        return paidBy;
    }
    public Map<User, Double> getShares(){ 
        return shares; 
    }
    public void setShares(Map<User, Double> shares) { this.shares = shares; }

    public void applyBalances() {
        for (Map.Entry<User, Double> entry : shares.entrySet()) {
            User user   = entry.getKey();
            double amount = entry.getValue();
            if (!user.equals(paidBy)) {
                user.adjustBalance(-amount);
                paidBy.adjustBalance(+amount);
            }
        }
    }

    @Override
    public String toString() {
        return description + " - Rs." + String.format("%.2f", totalAmount)
               + " (paid by " + paidBy.getName() + ")";
    }
}

class Group {
    private final String       groupName;
    private final List<User>   members;
    private final List<Expense> expenses;

    public Group(String groupName) {
        this.groupName = groupName;
        this.members   = new ArrayList<>();
        this.expenses  = new ArrayList<>();
    }

    public String        getGroupName() { return groupName; }
    public List<User>    getMembers()   { return members; }
    public List<Expense> getExpenses()  { return expenses; }

    public void addMember(User user) { members.add(user); }

    public boolean removeMember(User user) {
        if (Math.abs(user.getBalance()) > 0.01) {
            return false; 
        }
        members.remove(user);
        return true;
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        expense.applyBalances();
    }

    public void settleUp() {
        for (User u : members) {
            u.adjustBalance(-u.getBalance());
        }
    }
}

class SplitCalculator {

    public static Map<User, Double> equalSplit(double total, List<User> users) {
        Map<User, Double> shares = new LinkedHashMap<>();
        double each = total / users.size();
        for (User u : users) { shares.put(u, each); }
        return shares;
    }

    public static Map<User, Double> percentageSplit(double total, List<User> users, double[] pcts) {
        Map<User, Double> shares = new LinkedHashMap<>();
        for (int i = 0; i < users.size(); i++) {
            shares.put(users.get(i), total * pcts[i] / 100.0);
        }
        return shares;
    }

    public static Map<User, Double> exactSplit(List<User> users, double[] amounts) {
        Map<User, Double> shares = new LinkedHashMap<>();
        for (int i = 0; i < users.size(); i++) {
            shares.put(users.get(i), amounts[i]);
        }
        return shares;
    }
}
//Marwa
public class SplitwiseApp extends JFrame {

    private Group      group;
    private List<User> allUsers;   
    private JTextArea  outputArea;
    
    private JTextField  groupNameField;
    private JTextField  memberNameField;
    private JComboBox<String> removeMemberBox;

    private JTextField        expDescField;
    private JTextField        expAmountField;
    private JComboBox<String> paidByBox;
    private JComboBox<String> splitTypeBox;
    private JPanel            splitDetailsPanel;
    private JTextField[]      splitInputFields = new JTextField[0];

    private JTextField        ooDescField;
    private JTextField        ooAmountField;
    private JComboBox<String> ooFromBox;
    private JComboBox<String> ooToBox;

    public SplitwiseApp() {
        allUsers = new ArrayList<>();

        setTitle("Splitwise - Student Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildGroupPanel(), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("  Add Group Expense  ", buildExpensePanel());
        tabs.addTab("  One-on-One         ", buildOneOnOnePanel());
        tabs.addTab("  Settle Up          ", buildSettlePanel());
        tabs.addTab("  Balances           ", buildBalancePanel());

        outputArea = new JTextArea(10, 40);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBorder(BorderFactory.createTitledBorder("Output / Log"));

        centerPanel.add(tabs, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        log("Welcome! Create a group and add members to get started.");
    }
    
    private JPanel buildGroupPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBorder(BorderFactory.createTitledBorder("Group Setup"));
        outer.setBackground(new Color(230, 245, 255));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        row1.setBackground(new Color(230, 245, 255));

        groupNameField  = new JTextField(10);
        memberNameField = new JTextField(10);

        JButton createGroupBtn = styledBtn("Create Group", new Color(52, 152, 219));
        JButton addMemberBtn   = styledBtn("Add Member",   new Color(46, 204, 113));

        row1.add(new JLabel("Group Name:"));
        row1.add(groupNameField);
        row1.add(createGroupBtn);
        row1.add(new JLabel("    Member Name:"));
        row1.add(memberNameField);
        row1.add(addMemberBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        row2.setBackground(new Color(230, 245, 255));

        removeMemberBox = new JComboBox<>();
        JButton removeMemberBtn = styledBtn("Remove Member (Leave Group)", new Color(192, 57, 43));

        row2.add(new JLabel("Member to Remove:"));
        row2.add(removeMemberBox);
        row2.add(removeMemberBtn);

        outer.add(row1, BorderLayout.NORTH);
        outer.add(row2, BorderLayout.SOUTH);

        createGroupBtn.addActionListener(e -> {
            String name = groupNameField.getText().trim();
            if (name.isEmpty()) { showError("Enter a group name!"); return; }
            group = new Group(name);
            log("Group \"" + name + "\" created!");
            refreshAllBoxes();
        });

        addMemberBtn.addActionListener(e -> {
            if (group == null) { showError("Create a group first!"); return; }
            String name = memberNameField.getText().trim();
            if (name.isEmpty()) { showError("Enter a member name!"); return; }

            for (User u : group.getMembers()) {
                if (u.getName().equalsIgnoreCase(name)) {
                    showError("Member already in group!"); return;
                }
            }

            User newUser = findOrCreateUser(name);
            group.addMember(newUser);
            memberNameField.setText("");
            log("\"" + name + "\" joined the group.");
            refreshAllBoxes();
        });

        removeMemberBtn.addActionListener(e -> {
            if (group == null || group.getMembers().isEmpty()) {
                showError("No members in group!"); return;
            }
            String name = (String) removeMemberBox.getSelectedItem();
            if (name == null) { showError("Select a member to remove!"); return; }

            User target = null;
            for (User u : group.getMembers()) {
                if (u.getName().equals(name)) { target = u; break; }
            }
            if (target == null) return;

            boolean removed = group.removeMember(target);
            if (removed) {
                log("\"" + name + "\" left the group.");
                refreshAllBoxes();
            } else {
                showError("\"" + name + "\" cannot leave!\n"
                        + "Outstanding balance: Rs." + String.format("%.2f", Math.abs(target.getBalance()))
                        + "\nSettle all expenses before leaving.");
            }
        });

        return outer;
    }
//Amna
    private JPanel buildExpensePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        expDescField   = new JTextField(12);
        expAmountField = new JTextField(7);
        paidByBox      = new JComboBox<>();
        splitTypeBox   = new JComboBox<>(new String[]{"Equal Split", "Percentage Split", "Exact Split"});

        topRow.add(new JLabel("Description:"));  topRow.add(expDescField);
        topRow.add(new JLabel("Amount (Rs.):"));  topRow.add(expAmountField);
        topRow.add(new JLabel("Paid By:"));       topRow.add(paidByBox);
        topRow.add(new JLabel("Split Type:"));    topRow.add(splitTypeBox);

        splitDetailsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        splitDetailsPanel.setBorder(BorderFactory.createTitledBorder("Split Details"));
        splitDetailsPanel.add(new JLabel("Add members to see split options."));

        JButton addExpBtn = styledBtn("Add Expense", new Color(231, 76, 60));
        addExpBtn.setFont(new Font("SansSerif", Font.BOLD, 13));

        splitTypeBox.addActionListener(e -> refreshSplitDetails());
        addExpBtn.addActionListener(e -> addGroupExpense());

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(splitDetailsPanel, BorderLayout.CENTER);
        panel.add(addExpBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOneOnOnePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Individual Expense (Outside Group)"));

        ooDescField   = new JTextField();
        ooAmountField = new JTextField();
        ooFromBox     = new JComboBox<>(); 
        ooToBox       = new JComboBox<>(); 

        form.add(new JLabel("Description:"));   form.add(ooDescField);
        form.add(new JLabel("Amount (Rs.):"));  form.add(ooAmountField);
        form.add(new JLabel("Paid By:"));        form.add(ooFromBox);
        form.add(new JLabel("Owes (other person):"));  form.add(ooToBox);

        JButton addOoBtn = styledBtn("Add One-on-One Expense", new Color(39, 174, 96));
        addOoBtn.addActionListener(e -> addOneOnOneExpense());

        JLabel hint = new JLabel(
            "<html><i>Tip: Both people must be added as group members first.</i></html>"
        );
        hint.setForeground(Color.GRAY);

        panel.add(form, BorderLayout.NORTH);
        panel.add(hint, BorderLayout.CENTER);
        panel.add(addOoBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildSettlePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel info = new JLabel(
            "<html><center>"
            + "Settle Up resets <b>all</b> balances to zero.<br><br>"
            + "Note: Members with an outstanding balance<br>"
            + "cannot leave the group until settled."
            + "</center></html>"
        );
        info.setHorizontalAlignment(SwingConstants.CENTER);

        JButton settleBtn = styledBtn("Settle Up All", new Color(155, 89, 182));
        settleBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        settleBtn.setPreferredSize(new Dimension(200, 45));

        settleBtn.addActionListener(e -> {
            if (group == null || group.getMembers().isEmpty()) {
                showError("No group or members found!"); return;
            }
            group.settleUp();
            log("All debts settled! Everyone's balance is now Rs.0.00");
        });

        panel.add(info, BorderLayout.CENTER);
        panel.add(settleBtn, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildBalancePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton refreshBtn = styledBtn("Show Balances", new Color(52, 73, 94));
        refreshBtn.addActionListener(e -> showBalances());

        panel.add(refreshBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void addGroupExpense() {
        if (group == null)                 { showError("Create a group first!"); return; }
        if (group.getMembers().size() < 2) { showError("Add at least 2 members!"); return; }

        String desc    = expDescField.getText().trim();
        String amtText = expAmountField.getText().trim();
        if (desc.isEmpty() || amtText.isEmpty()) { showError("Fill description and amount!"); return; }

        double total;
        try { total = Double.parseDouble(amtText); }
        catch (NumberFormatException ex) { showError("Amount must be a number!"); return; }

        String paidByName = (String) paidByBox.getSelectedItem();
        if (paidByName == null) { showError("Select who paid!"); return; }

        User paidBy = findMemberByName(paidByName);
        List<User> members = group.getMembers();
        String splitType   = (String) splitTypeBox.getSelectedItem();
        Map<User, Double> shares;

        try {
            if ("Equal Split".equals(splitType)) {
                shares = SplitCalculator.equalSplit(total, members);

            } else if ("Percentage Split".equals(splitType)) {
                double[] pcts = new double[members.size()];
                double sum = 0;
                for (int i = 0; i < members.size(); i++) {
                    pcts[i] = Double.parseDouble(splitInputFields[i].getText().trim());
                    sum += pcts[i];
                }
                if (Math.abs(sum - 100.0) > 0.01) { showError("Percentages must add up to 100!"); return; }
                shares = SplitCalculator.percentageSplit(total, members, pcts);

            } else {
                double[] amounts = new double[members.size()];
                double sum = 0;
                for (int i = 0; i < members.size(); i++) {
                    amounts[i] = Double.parseDouble(splitInputFields[i].getText().trim());
                    sum += amounts[i];
                }
                if (Math.abs(sum - total) > 0.01) {
                    showError("Exact amounts must add up to Rs." + total + "!"); return;
                }
                shares = SplitCalculator.exactSplit(members, amounts);
            }
        } catch (NumberFormatException ex) {
            showError("Invalid number in split fields!"); return;
        }

        Expense expense = new Expense(desc, total, paidBy);
        expense.setShares(shares);
        group.addExpense(expense);

        StringBuilder sb = new StringBuilder();
        sb.append("\nGroup Expense Added: ").append(expense).append("\n");
        sb.append("  Split (").append(splitType).append("):\n");
        for (Map.Entry<User, Double> entry : shares.entrySet()) {
            sb.append("  - ").append(entry.getKey().getName())
              .append(" -> Rs.").append(String.format("%.2f", entry.getValue())).append("\n");
        }
        log(sb.toString());

        expDescField.setText("");
        expAmountField.setText("");
    }
//Safa
    private void addOneOnOneExpense() {
        String desc    = ooDescField.getText().trim();
        String amtText = ooAmountField.getText().trim();
        String fromName = (String) ooFromBox.getSelectedItem();
        String toName   = (String) ooToBox.getSelectedItem();

        if (desc.isEmpty() || amtText.isEmpty()) { showError("Fill description and amount!"); return; }
        if (fromName == null || toName == null)   { showError("Select both people!"); return; }
        if (fromName.equals(toName))              { showError("Paid By and Owes must be different people!"); return; }

        double amount;
        try { amount = Double.parseDouble(amtText); }
        catch (NumberFormatException ex) { showError("Amount must be a number!"); return; }

        User payer = findOrCreateUser(fromName);
        User ower  = findOrCreateUser(toName);

        payer.adjustBalance(+amount);
        ower.adjustBalance(-amount);

        log("\nOne-on-One Expense: " + desc + " - Rs." + String.format("%.2f", amount)
            + "\n  " + payer.getName() + " paid."
            + "\n  " + ower.getName() + " owes Rs." + String.format("%.2f", amount) + " to " + payer.getName() + "\n");

        ooDescField.setText("");
        ooAmountField.setText("");
    }

    private void showBalances() {
        if (group == null || group.getMembers().isEmpty()) {
            showError("No group or members found!"); return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\nBalances in \"").append(group.getGroupName()).append("\":\n");
        for (User u : group.getMembers()) {
            double bal = u.getBalance();
            if (bal > 0.001) {
                sb.append("  [+] ").append(u.getName())
                  .append(" is owed Rs.").append(String.format("%.2f", bal)).append("\n");
            } else if (bal < -0.001) {
                sb.append("  [-] ").append(u.getName())
                  .append(" owes Rs.").append(String.format("%.2f", -bal)).append("\n");
            } else {
                sb.append("  [=] ").append(u.getName()).append(" is settled up.\n");
            }
        }
        log(sb.toString());
    }
    
    private User findOrCreateUser(String name) {
        for (User u : allUsers) {
            if (u.getName().equalsIgnoreCase(name)) return u;
        }
        User newUser = new User(name);
        allUsers.add(newUser);
        return newUser;
    }

    private User findMemberByName(String name) {
        for (User u : group.getMembers()) {
            if (u.getName().equals(name)) return u;
        }
        return null;
    }

    private void refreshAllBoxes() {
        if (group == null) return;
        List<User> members = group.getMembers();

        paidByBox.removeAllItems();
        removeMemberBox.removeAllItems();
        ooFromBox.removeAllItems();
        ooToBox.removeAllItems();

        for (User u : members) {
            paidByBox.addItem(u.getName());
            removeMemberBox.addItem(u.getName());
            ooFromBox.addItem(u.getName());
            ooToBox.addItem(u.getName());
        }
        refreshSplitDetails();
    }

    private void refreshSplitDetails() {
        if (group == null || splitDetailsPanel == null) return;
        splitDetailsPanel.removeAll();

        List<User> members = group.getMembers();
        if (members.isEmpty()) {
            splitDetailsPanel.add(new JLabel("Add members to see split options."));
            splitInputFields = new JTextField[0];
            splitDetailsPanel.revalidate();
            splitDetailsPanel.repaint();
            return;
        }

        String splitType = (String) splitTypeBox.getSelectedItem();

        if ("Equal Split".equals(splitType)) {
            splitDetailsPanel.add(new JLabel("All members split equally - no extra input needed."));
            splitInputFields = new JTextField[0];
        } else {
            String labelPrefix = "Percentage Split".equals(splitType) ? "% for " : "Rs. for ";
            splitInputFields = new JTextField[members.size()];
            for (int i = 0; i < members.size(); i++) {
                splitDetailsPanel.add(new JLabel(labelPrefix + members.get(i).getName() + ":"));
                splitInputFields[i] = new JTextField(5);
                splitDetailsPanel.add(splitInputFields[i]);
            }
        }
        splitDetailsPanel.revalidate();
        splitDetailsPanel.repaint();
    }

    private JButton styledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void log(String msg) {
        outputArea.append(msg + "\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SplitwiseApp().setVisible(true));
    }
}