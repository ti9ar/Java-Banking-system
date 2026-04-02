package presentation;

import metier.ITraitement;
import metier.TraitementImpl;
import modele.Client;
import modele.CompteBancaire;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BankingSystemGUI extends JFrame {

    private ITraitement traitement;
    private JTabbedPane tabbedPane;
    private Timer undoTimer;
    private TransactionBackup lastTransaction;
    private List<String> transactionHistory;
    private JTextArea historyArea;
    private SimpleDateFormat dateFormat;

    private class TransactionBackup {
        long idSource;
        long idDest;
        double montant;
        double soldeSourceAvant;
        double soldeDestAvant;

        TransactionBackup(long idSource, long idDest, double montant,
                          double soldeSourceAvant, double soldeDestAvant) {
            this.idSource = idSource;
            this.idDest = idDest;
            this.montant = montant;
            this.soldeSourceAvant = soldeSourceAvant;
            this.soldeDestAvant = soldeDestAvant;
        }
    }

    public BankingSystemGUI() {
        traitement = new TraitementImpl();
        transactionHistory = new ArrayList<>();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        setTitle("Banking System");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Clients", createClientPanel());
        tabbedPane.addTab("Accounts", createComptePanel());
        tabbedPane.addTab("Transfer", createTransfertPanel());
        tabbedPane.addTab("History", createHistoryPanel());

        add(tabbedPane);
    }

    private JPanel createClientPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        JTextField tfId = new JTextField();
        tfId.setEditable(false);
        tfId.setBackground(Color.LIGHT_GRAY);
        JTextField tfNom = new JTextField();
        JTextField tfPrenom = new JTextField();
        JTextField tfTelephone = new JTextField();

        formPanel.add(new JLabel("ID (auto):"));
        formPanel.add(tfId);
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(tfNom);
        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(tfPrenom);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(tfTelephone);

        JButton btnAdd = new JButton("Add");
        JButton btnModify = new JButton("Modify");
        JButton btnDelete = new JButton("Delete");
        JButton btnGetData = new JButton("Get Data");
        JButton btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnModify);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnGetData);

        formPanel.add(buttonPanel);
        panel.add(formPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "First Name", "Last Name", "Phone"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                tfId.setText(table.getValueAt(row, 0).toString());
                tfNom.setText(table.getValueAt(row, 1).toString());
                tfPrenom.setText(table.getValueAt(row, 2).toString());
                Object tel = table.getValueAt(row, 3);
                tfTelephone.setText(tel != null ? tel.toString() : "");
            }
        });

        btnAdd.addActionListener(e -> {
            String nom = tfNom.getText().trim();
            String prenom = tfPrenom.getText().trim();
            String telephone = tfTelephone.getText().trim();

            if(nom.isEmpty() || prenom.isEmpty()) {
                JOptionPane.showMessageDialog(this, "First name and last name required!");
                return;
            }

            Client client = new Client();
            client.setNom(nom);
            client.setPrenom(prenom);
            client.setTelephone(telephone);

            traitement.ajouterClient(client);
            JOptionPane.showMessageDialog(this, "Client added!");

            refreshClientTable(tableModel);
            clearForm(tfId, tfNom, tfPrenom, tfTelephone);
        });

        btnModify.addActionListener(e -> {
            String idText = tfId.getText().trim();
            if(idText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a client first!");
                return;
            }

            String nom = tfNom.getText().trim();
            String prenom = tfPrenom.getText().trim();
            String telephone = tfTelephone.getText().trim();

            if(nom.isEmpty() || prenom.isEmpty()) {
                JOptionPane.showMessageDialog(this, "First name and last name required!");
                return;
            }

            Client client = new Client();
            client.setId(Integer.parseInt(idText));
            client.setNom(nom);
            client.setPrenom(prenom);
            client.setTelephone(telephone);

            traitement.modifierClient(client);
            JOptionPane.showMessageDialog(this, "Client modified!");

            refreshClientTable(tableModel);
            clearForm(tfId, tfNom, tfPrenom, tfTelephone);
        });

        btnDelete.addActionListener(e -> {
            String idText = tfId.getText().trim();
            if(idText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select a client first!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete this client and all accounts?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if(confirm == JOptionPane.YES_OPTION) {
                traitement.supprimerClient(Integer.parseInt(idText));
                JOptionPane.showMessageDialog(this, "Client deleted!");
                refreshClientTable(tableModel);
                clearForm(tfId, tfNom, tfPrenom, tfTelephone);
            }
        });

        btnClear.addActionListener(e -> {
            clearForm(tfId, tfNom, tfPrenom, tfTelephone);
            table.clearSelection();
        });

        btnGetData.addActionListener(e -> refreshClientTable(tableModel));

        return panel;
    }

    private void refreshClientTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<Client> clients = traitement.getClients();
        for(Client c : clients) {
            model.addRow(new Object[]{c.getId(), c.getNom(), c.getPrenom(), c.getTelephone()});
        }
    }

    private JPanel createComptePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField tfId = new JTextField();
        tfId.setEditable(false);
        tfId.setBackground(Color.LIGHT_GRAY);
        JTextField tfIdClient = new JTextField();
        JTextField tfRIB = new JTextField();
        JTextField tfSolde = new JTextField();
        JCheckBox cbActif = new JCheckBox("Active");
        cbActif.setSelected(true);

        formPanel.add(new JLabel("ID (auto):"));
        formPanel.add(tfId);
        formPanel.add(new JLabel("Client ID:"));
        formPanel.add(tfIdClient);
        formPanel.add(new JLabel("RIB:"));
        formPanel.add(tfRIB);
        formPanel.add(new JLabel("Balance:"));
        formPanel.add(tfSolde);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(cbActif);

        JButton btnCreate = new JButton("Create");
        JButton btnModify = new JButton("Modify");
        JButton btnGetData = new JButton("Get Data");
        JButton btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnCreate);
        buttonPanel.add(btnModify);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnGetData);

        formPanel.add(buttonPanel);
        panel.add(formPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "RIB", "Balance", "Date", "Active", "Client"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                tfId.setText(table.getValueAt(row, 0).toString());
                tfRIB.setText(table.getValueAt(row, 1).toString());
                String soldeStr = table.getValueAt(row, 2).toString().replace(" MAD", "");
                tfSolde.setText(soldeStr);
                cbActif.setSelected(table.getValueAt(row, 4).toString().equals("Yes"));

                List<CompteBancaire> comptes = traitement.getComptes();
                long idCompte = Long.parseLong(table.getValueAt(row, 0).toString());
                for(CompteBancaire c : comptes) {
                    if(c.getId() == idCompte) {
                        tfIdClient.setText(String.valueOf(c.getClient().getId()));
                        break;
                    }
                }
            }
        });

        btnCreate.addActionListener(e -> {
            try {
                int idClient = Integer.parseInt(tfIdClient.getText().trim());
                String rib = tfRIB.getText().trim();
                double solde = Double.parseDouble(tfSolde.getText().trim());

                if(rib.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "RIB required!");
                    return;
                }

                Client client = traitement.getClient(idClient);
                if(client == null) {
                    JOptionPane.showMessageDialog(this, "Client not found!");
                    return;
                }

                CompteBancaire compte = new CompteBancaire();
                compte.setRIB(rib);
                compte.setSolde(solde);
                compte.setDatecreation(new Date());
                compte.setActif(cbActif.isSelected());
                compte.setClient(client);

                traitement.ajouterCompte(compte);
                JOptionPane.showMessageDialog(this, "Account created!");

                refreshCompteTable(tableModel);
                clearForm(tfId, tfIdClient, tfRIB, tfSolde);
                cbActif.setSelected(true);
            } catch(NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid values!");
            }
        });

        btnModify.addActionListener(e -> {
            String idText = tfId.getText().trim();
            if(idText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Select an account first!");
                return;
            }

            try {
                long id = Long.parseLong(idText);
                traitement.modifierCompte(id, cbActif.isSelected());
                JOptionPane.showMessageDialog(this, "Account modified!");
                refreshCompteTable(tableModel);
                clearForm(tfId, tfIdClient, tfRIB, tfSolde);
                cbActif.setSelected(true);
            } catch(NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID!");
            }
        });

        btnClear.addActionListener(e -> {
            clearForm(tfId, tfIdClient, tfRIB, tfSolde);
            cbActif.setSelected(true);
            table.clearSelection();
        });

        btnGetData.addActionListener(e -> refreshCompteTable(tableModel));

        return panel;
    }

    private void refreshCompteTable(DefaultTableModel model) {
        model.setRowCount(0);
        List<CompteBancaire> comptes = traitement.getComptes();
        for(CompteBancaire c : comptes) {
            String clientInfo = c.getClient() != null ?
                    c.getClient().getNom() + " " + c.getClient().getPrenom() : "N/A";
            model.addRow(new Object[]{
                    c.getId(),
                    c.getRIB(),
                    String.format("%.2f MAD", c.getSolde()),
                    c.getDatecreation(),
                    c.isActif() ? "Yes" : "No",
                    clientInfo
            });
        }
    }

    private JPanel createTransfertPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));

        JTextField tfIdClientSource = new JTextField();
        JTextField tfRIBSource = new JTextField();
        JTextField tfIdClientDest = new JTextField();
        JTextField tfRIBDest = new JTextField();
        JTextField tfMontant = new JTextField();

        formPanel.add(new JLabel("Source Client ID:"));
        formPanel.add(tfIdClientSource);
        formPanel.add(new JLabel("Source RIB:"));
        formPanel.add(tfRIBSource);
        formPanel.add(new JLabel("Dest Client ID:"));
        formPanel.add(tfIdClientDest);
        formPanel.add(new JLabel("Dest RIB:"));
        formPanel.add(tfRIBDest);
        formPanel.add(new JLabel("Amount (MAD):"));
        formPanel.add(tfMontant);

        JButton btnTransfer = new JButton("Transfer");
        JButton btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnTransfer);
        buttonPanel.add(btnClear);

        formPanel.add(buttonPanel);
        panel.add(formPanel, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(panel, BorderLayout.CENTER);

        JPanel undoPanel = new JPanel(new BorderLayout());
        undoPanel.setBackground(new Color(255, 243, 205));
        undoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 152, 0), 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        undoPanel.setVisible(false);

        JLabel undoLabel = new JLabel("⚠️ Transfer done! Undo available for 10s...");
        undoLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JButton btnUndo = new JButton("⏪ UNDO");
        btnUndo.setBackground(new Color(244, 67, 54));
        btnUndo.setForeground(Color.WHITE);
        btnUndo.setFont(new Font("Arial", Font.BOLD, 12));
        btnUndo.setFocusPainted(false);

        undoPanel.add(undoLabel, BorderLayout.CENTER);
        undoPanel.add(btnUndo, BorderLayout.EAST);
        mainPanel.add(undoPanel, BorderLayout.SOUTH);

        btnUndo.addActionListener(e -> {
            if(lastTransaction != null) {
                traitement.modifierSolde(lastTransaction.idSource, lastTransaction.soldeSourceAvant);
                traitement.modifierSolde(lastTransaction.idDest, lastTransaction.soldeDestAvant);

                textArea.append("\n\n⏪ TRANSACTION UNDONE! Balances restored.\n");

                String historyEntry = "[" + dateFormat.format(new Date()) + "] UNDO: " +
                        String.format("%.2f MAD reversed", lastTransaction.montant);
                transactionHistory.add(historyEntry);
                updateHistoryDisplay();

                JOptionPane.showMessageDialog(this, "Transaction undone!");

                if(undoTimer != null) undoTimer.stop();
                undoPanel.setVisible(false);
                lastTransaction = null;
            }
        });

        btnTransfer.addActionListener(e -> {
            try {
                int idClientSource = Integer.parseInt(tfIdClientSource.getText().trim());
                String ribSource = tfRIBSource.getText().trim();
                int idClientDest = Integer.parseInt(tfIdClientDest.getText().trim());
                String ribDest = tfRIBDest.getText().trim();
                double montant = Double.parseDouble(tfMontant.getText().trim());

                CompteBancaire compteSource = traitement.getCompte(idClientSource, ribSource);
                CompteBancaire compteDest = traitement.getCompte(idClientDest, ribDest);

                String failReason = "";

                if(compteSource == null) {
                    failReason = "Source account not found";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                if(compteDest == null) {
                    failReason = "Destination account not found";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                if(montant <= 0) {
                    failReason = "Invalid amount (must be > 0)";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                if(compteSource.getSolde() < montant) {
                    failReason = "Insufficient funds (have: " + String.format("%.2f", compteSource.getSolde()) +
                            " MAD, need: " + String.format("%.2f", montant) + " MAD)";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                if(!compteSource.isActif()) {
                    failReason = "Source account inactive";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                if(!compteDest.isActif()) {
                    failReason = "Destination account inactive";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                if(compteSource.getRIB().equals(compteDest.getRIB())) {
                    failReason = "Cannot transfer to the same account";
                    textArea.setText("❌ TRANSFER FAILED\nReason: " + failReason);
                    addFailedTransaction(montant, failReason);
                    return;
                }

                double soldeSourceAvant = compteSource.getSolde();
                double soldeDestAvant = compteDest.getSolde();

                textArea.setText("═══════════════════════════════════════\n");
                textArea.append("         TRANSFER OPERATION\n");
                textArea.append("═══════════════════════════════════════\n\n");
                textArea.append("📤 FROM: " + compteSource.getRIB() + "\n");
                textArea.append("   Client: " + compteSource.getClient().getNom() + " " +
                        compteSource.getClient().getPrenom() + "\n");
                textArea.append("   Before: " + String.format("%.2f MAD", soldeSourceAvant) + "\n\n");

                textArea.append("📥 TO: " + compteDest.getRIB() + "\n");
                textArea.append("   Client: " + compteDest.getClient().getNom() + " " +
                        compteDest.getClient().getPrenom() + "\n");
                textArea.append("   Before: " + String.format("%.2f MAD", soldeDestAvant) + "\n\n");

                textArea.append("💰 Amount: " + String.format("%.2f MAD", montant) + "\n");
                textArea.append("───────────────────────────────────────\n\n");

                boolean success = traitement.transfert(compteSource, compteDest, montant);

                if(success) {
                    textArea.append("✅ SUCCESS!\n\n");
                    textArea.append("📤 New balance: " + String.format("%.2f MAD", compteSource.getSolde()) + "\n");
                    textArea.append("📥 New balance: " + String.format("%.2f MAD", compteDest.getSolde()) + "\n");
                    textArea.append("═══════════════════════════════════════\n");

                    lastTransaction = new TransactionBackup(
                            compteSource.getId(), compteDest.getId(), montant,
                            soldeSourceAvant, soldeDestAvant
                    );

                    String historyEntry = "[" + dateFormat.format(new Date()) + "] SUCCESS: " +
                            ribSource + " → " + ribDest + " | " +
                            String.format("%.2f MAD", montant);
                    transactionHistory.add(historyEntry);
                    updateHistoryDisplay();

                    undoPanel.setVisible(true);

                    final int[] secondsLeft = {10};
                    if(undoTimer != null) undoTimer.stop();

                    undoTimer = new Timer(1000, evt -> {
                        secondsLeft[0]--;
                        undoLabel.setText("⚠️ Transfer done! Undo available for " + secondsLeft[0] + "s...");

                        if(secondsLeft[0] <= 0) {
                            undoTimer.stop();
                            undoPanel.setVisible(false);
                            lastTransaction = null;
                        }
                    });
                    undoTimer.start();

                    JOptionPane.showMessageDialog(this, "Transfer successful! 10s to undo.");

                    clearForm(tfIdClientSource, tfRIBSource, tfIdClientDest, tfRIBDest, tfMontant);
                } else {
                    textArea.append("\n❌ FAILED (unknown error)\n");
                    addFailedTransaction(montant, "Unknown error");
                }
            } catch(NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid numbers!");
            }
        });

        btnClear.addActionListener(e -> {
            clearForm(tfIdClientSource, tfRIBSource, tfIdClientDest, tfRIBDest, tfMontant);
            textArea.setText("");
        });

        return mainPanel;
    }

    private void addFailedTransaction(double montant, String reason) {
        String entry = "[" + dateFormat.format(new Date()) + "] FAILED: " +
                String.format("%.2f MAD", montant) + " | " + reason;
        transactionHistory.add(entry);
        updateHistoryDisplay();
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Transaction History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        historyArea.setText("No transactions yet...");

        JScrollPane scrollPane = new JScrollPane(historyArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton btnClearHistory = new JButton("Clear History");
        btnClearHistory.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Clear all history?", "Confirm", JOptionPane.YES_NO_OPTION);

            if(confirm == JOptionPane.YES_OPTION) {
                transactionHistory.clear();
                historyArea.setText("No transactions yet...");
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnClearHistory);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void updateHistoryDisplay() {
        if(transactionHistory.isEmpty()) {
            historyArea.setText("No transactions yet...");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════════════\n");
            sb.append("                    TRANSACTION LOG\n");
            sb.append("═══════════════════════════════════════════════════════════\n\n");

            for(int i = transactionHistory.size() - 1; i >= 0; i--) {
                sb.append(transactionHistory.get(i)).append("\n");
            }

            historyArea.setText(sb.toString());
            historyArea.setCaretPosition(0);
        }
    }

    private void clearForm(JTextField... fields) {
        for(JTextField field : fields) {
            field.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankingSystemGUI gui = new BankingSystemGUI();
            gui.setVisible(true);
        });
    }
}