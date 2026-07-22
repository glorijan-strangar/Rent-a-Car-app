package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import app.DataStore;
import enums.PriceItemType;
import model.PriceListItem;

public class AdminPricePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private DataStore dataStore;
    private DefaultTableModel priceModel;
    private JTable priceTable;

    public AdminPricePanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
        add(createButtonPanel(), BorderLayout.NORTH);
        add(new JScrollPane(createTable()), BorderLayout.CENTER);
        refresh();
    }

    private JPanel createButtonPanel() {
        JPanel buttons = AdminUi.actionBar("Cenovnik", "Aktivne i buduce cene usluga");
        JButton add = new JButton("Dodaj stavku");
        JButton edit = new JButton("Izmeni");
        JButton delete = new JButton("Obrisi stavku");
        JButton refresh = new JButton("Osvezi");
        add.addActionListener(e -> addPriceItem());
        edit.addActionListener(e -> editSelectedPriceItem());
        delete.addActionListener(e -> deleteSelectedPriceItem());
        refresh.addActionListener(e -> refresh());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
        return buttons;
    }

    private JTable createTable() {
        priceModel = new DefaultTableModel(new Object[]{"ID", "Tip", "Sifra", "Naziv", "Cena", "Od", "Do"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        priceTable = new JTable(priceModel);
        priceTable.setAutoCreateRowSorter(true);
        return priceTable;
    }

    private void refresh() {
        priceModel.setRowCount(0);
        for (PriceListItem item : dataStore.getPriceItems()) {
            priceModel.addRow(new Object[]{
                    item.getId(),
                    item.getType(),
                    item.getCode(),
                    item.getName(),
                    item.getPrice(),
                    item.getValidFrom(),
                    item.getValidTo()
            });
        }
    }

    private void addPriceItem() {
        PriceForm form = new PriceForm();
        if (confirm(form.panel, "Dodavanje stavke cenovnika") && form.isValid()) {
            dataStore.getPriceItems().add(new PriceListItem(
                    "p" + (dataStore.getPriceItems().size() + 1),
                    (PriceItemType) form.type.getSelectedItem(),
                    form.code.getText(),
                    form.name.getText(),
                    form.amount,
                    form.validFrom,
                    form.validTo
            ));
            refresh();
        }
    }

    private void editSelectedPriceItem() {
        PriceListItem item = getSelectedPriceItem();
        if (item == null) {
            return;
        }
        PriceForm form = new PriceForm(item);
        if (confirm(form.panel, "Izmena stavke cenovnika") && form.isValid()) {
            item.setType((PriceItemType) form.type.getSelectedItem());
            item.setCode(form.code.getText());
            item.setName(form.name.getText());
            item.setPrice(form.amount);
            item.setValidFrom(form.validFrom);
            item.setValidTo(form.validTo);
            refresh();
        }
    }

    private void deleteSelectedPriceItem() {
        PriceListItem item = getSelectedPriceItem();
        if (item != null) {
            dataStore.getPriceItems().remove(item);
            refresh();
        }
    }

    private PriceListItem getSelectedPriceItem() {
        int row = priceTable.getSelectedRow();
        if (row < 0) {
            show("Izaberite stavku.");
            return null;
        }
        String id = priceModel.getValueAt(priceTable.convertRowIndexToModel(row), 0).toString();
        for (PriceListItem item : dataStore.getPriceItems()) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    private boolean confirm(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private class PriceForm {
        JComboBox<PriceItemType> type = new JComboBox<>(PriceItemType.values());
        JTextField code = new JTextField();
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        JTextField from = new JTextField(LocalDate.now().toString());
        JTextField to = new JTextField(LocalDate.now().plusYears(1).toString());
        JPanel panel;
        Double amount;
        LocalDate validFrom;
        LocalDate validTo;

        PriceForm() {
            createPanel();
        }

        PriceForm(PriceListItem item) {
            type.setSelectedItem(item.getType());
            code.setText(item.getCode());
            name.setText(item.getName());
            price.setText(String.valueOf(item.getPrice()));
            from.setText(item.getValidFrom().toString());
            to.setText(item.getValidTo().toString());
            createPanel();
        }

        void createPanel() {
            panel = new JPanel(new GridLayout(0, 2));
            panel.add(new JLabel("Sifra"));
            panel.add(code);
            panel.add(new JLabel("Naziv"));
            panel.add(name);
            panel.add(new JLabel("Cena"));
            panel.add(price);
            panel.add(new JLabel("Vazi od"));
            panel.add(from);
            panel.add(new JLabel("Vazi do"));
            panel.add(to);
            panel.add(new JLabel("Tip"));
            panel.add(type);
        }

        boolean isValid() {
            try {
                amount = Double.parseDouble(price.getText().trim());
                validFrom = LocalDate.parse(from.getText().trim());
                validTo = LocalDate.parse(to.getText().trim());
                if (validTo.isBefore(validFrom)) {
                    show("Datum kraja ne sme biti pre datuma pocetka.");
                    return false;
                }
                return true;
            } catch (Exception e) {
                show("Proverite cenu i datume.");
                return false;
            }
        }
    }
}

