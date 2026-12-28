package com.cyberwatch;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

final class AccountDialog extends JDialog {
    private final int admin;
    private final String token;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Username", "Name", "Email", "Role", "Status", "Blocked until"}, 0) {
        @Override public Class<?> getColumnClass(int column) {
            return column == 0 ? Integer.class : String.class;
        }
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField duration = new JTextField("15", 6);
    private final JComboBox<String> units = new JComboBox<>(new String[]{"minutes", "hours", "days"});
    private final JButton block = new JButton("Block");
    private final JButton delete = new JButton("Delete account");
    private final JLabel message = new JLabel();

    AccountDialog(JFrame owner, int admin, String token) {
        super(owner, "Manage accounts", true);
        this.admin = admin;
        this.token = token;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(940, 470);
        setLocationRelativeTo(owner);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(6).setPreferredWidth(155);
        add(new JScrollPane(table));
        JPanel controls = new JPanel();
        controls.add(new JLabel("Block for"));
        controls.add(duration);
        controls.add(units);
        controls.add(block);
        controls.add(delete);
        add(controls, BorderLayout.SOUTH);
        message.setBorder(BorderFactory.createEmptyBorder(14,18,14,18));
        controls.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        delete.setForeground(new Color(0xad3735));
        add(message, BorderLayout.NORTH);
        table.getSelectionModel().addListSelectionListener(event -> {
            int row = table.getSelectedRow();
            boolean allowed = row >= 0 && (int) table.getValueAt(row, 0) != admin;
            block.setEnabled(allowed);
            delete.setEnabled(allowed);
        });
        block.addActionListener(event -> submit("block", duration.getText().trim()));
        delete.addActionListener(event -> {
            String username = (String) table.getValueAt(table.getSelectedRow(), 1);
            String confirmation = JOptionPane.showInputDialog(this,
                    "Permanently delete this account and its blocks? Login and incident history will remain."
                    + "\nType " + username + " to confirm.");
            if (confirmation != null) submit("delete", confirmation);
        });
        submit(null, null);
    }

    private void submit(String action, String value) {
        int id = action == null ? 0 : (int) table.getValueAt(table.getSelectedRow(), 0);
        String unit = (String) units.getSelectedItem();
        table.clearSelection();
        table.setEnabled(false);
        block.setEnabled(false);
        delete.setEnabled(false);
        message.setText("Loading accounts...");
        new SwingWorker<List<AccountManager.Account>, Void>() {
            @Override protected List<AccountManager.Account> doInBackground() throws SQLException {
                if (!Ops.valid(admin, token)) throw new SecurityException();
                if (action != null) AccountManager.change(admin, id, action, value, unit);
                return AccountManager.list(admin);
            }

            @Override protected void done() {
                if (!isDisplayable()) return;
                try {
                    var accounts = get();
                    model.setRowCount(0);
                    for (var a : accounts) {
                        model.addRow(new Object[]{a.id(), a.username(), a.name(), a.email(),
                                a.role(), a.status(), a.until()});
                    }
                    message.setText("Select an account. A new duration replaces its previous manual block.");
                } catch (InterruptedException | java.util.concurrent.ExecutionException e) {
                    message.setText("Could not refresh accounts. Check the duration, username and admin access.");
                }
                table.setEnabled(true);
            }
        }.execute();
    }
}
