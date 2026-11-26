package client;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Colours, fonts and table styling shared by all screens. */
public class Theme {

    public static final Color BLUE       = new Color(30, 64, 175);
    public static final Color LIGHT_BLUE = new Color(14, 165, 233);
    public static final Color BACKGROUND = new Color(238, 242, 247);
    public static final Color BORDER     = new Color(200, 210, 225);
    public static final Color TEXT       = new Color(30, 41, 59);
    public static final Color MUTED      = new Color(100, 116, 139);
    public static final Color GREEN      = new Color(22, 163, 74);
    public static final Color RED        = new Color(220, 38, 38);

    private Theme() { }

    public static Font plain(int size) {
        return new Font("SansSerif", Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font("SansSerif", Font.BOLD, size);
    }

    /** A thin grey border with a bold title, used around panels. */
    public static TitledBorder titled(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), " " + title + " ");
        b.setTitleFont(bold(13));
        b.setTitleColor(MUTED);
        return b;
    }

    /** Blue header, no grid lines, taller rows. */
    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(plain(14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setRowSelectionAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(bold(14));
        header.setBackground(BLUE);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
    }

    /** Striped rows, centred text, and your own row in light blue. */
    public static void applyRowRenderer(JTable table, final int nameColumn) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                boolean mine = String.valueOf(t.getValueAt(row, nameColumn)).endsWith("(you)");
                if (mine) {
                    setBackground(new Color(219, 234, 254));
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(246, 248, 252));
                }
                setForeground(TEXT);
                setFont(getFont().deriveFont(mine ? Font.BOLD : Font.PLAIN));
                return this;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }
}