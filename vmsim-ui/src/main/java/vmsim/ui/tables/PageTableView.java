package vmsim.ui.tables;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import vmsim.api.PageTableRow;
import vmsim.api.TableSnapshot;

public final class PageTableView extends JPanel {

    private final PageTableModel model = new PageTableModel();
    private final JTable table = new JTable(model);

    public PageTableView() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Tabela de páginas"));
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void update(TableSnapshot snapshot) {
        List<PageTableRow> rows = new ArrayList<>();
        for (Map.Entry<Integer, List<PageTableRow>> entry : snapshot.pageTables().entrySet()) {
            rows.addAll(entry.getValue());
        }
        model.setRows(rows);
        if (snapshot.highlightPage() != null) {
            selectPage(snapshot.highlightPage());
        }
    }

    private void selectPage(int page) {
        for (int row = 0; row < model.getRowCount(); row++) {
            if (model.pageAt(row) == page) {
                table.setRowSelectionInterval(row, row);
                return;
            }
        }
        table.clearSelection();
    }

    private static final class PageTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Página", "Válido", "Frame", "Ref"};
        private List<PageTableRow> rows = new ArrayList<>();

        void setRows(List<PageTableRow> rows) {
            this.rows = rows;
            fireTableDataChanged();
        }

        int pageAt(int row) {
            return rows.get(row).pageNumber();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            PageTableRow row = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> row.pageNumber();
                case 1 -> row.valid() ? "sim" : "não";
                case 2 -> row.valid() ? row.frame() : "-";
                case 3 -> row.referenced() ? "sim" : "não";
                default -> "";
            };
        }
    }
}
