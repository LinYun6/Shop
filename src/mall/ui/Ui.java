package mall.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.file.FileSystemException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import mall.util.Text;
import mall.util.Text.Language;

import static mall.util.Text.*;

/** 小型界面辅助方法，负责界面展示和错误提示。 */
public class Ui {
    public static void applyLanguage(Language language) {
        Text.select(language);
        JComponent.setDefaultLocale(language.locale);
        UIManager.getDefaults().setDefaultLocale(language.locale);
        UIManager.getLookAndFeelDefaults().setDefaultLocale(language.locale);
        UIManager.put("OptionPane.okButtonText", OK.text());
        UIManager.put("OptionPane.cancelButtonText", CANCEL.text());
        UIManager.put("OptionPane.yesButtonText", YES.text());
        UIManager.put("OptionPane.noButtonText", NO.text());
        UIManager.put("FileChooser.openButtonText", OPEN.text());
        UIManager.put("FileChooser.openButtonToolTipText", OPEN.text());
        UIManager.put("FileChooser.cancelButtonText", CANCEL.text());
        UIManager.put("FileChooser.cancelButtonToolTipText", CANCEL.text());
        UIManager.put("FileChooser.lookInLabelText", FILE_LOCATION.text());
        UIManager.put("FileChooser.fileNameLabelText", FILE_NAME.text());
        UIManager.put("FileChooser.filesOfTypeLabelText", FILE_TYPE.text());
        UIManager.put("FileChooser.upFolderToolTipText", FILE_UP.text());
        UIManager.put("FileChooser.homeFolderToolTipText", FILE_HOME.text());
        UIManager.put("FileChooser.newFolderToolTipText", FILE_NEW_FOLDER.text());
        UIManager.put("FileChooser.listViewButtonToolTipText", FILE_LIST.text());
        UIManager.put("FileChooser.listViewActionLabelText", FILE_LIST.text());
        UIManager.put("FileChooser.detailsViewButtonToolTipText", FILE_DETAILS.text());
        UIManager.put("FileChooser.detailsViewActionLabelText", FILE_DETAILS.text());
        UIManager.put("FileChooser.fileNameHeaderText", FILE_COLUMN_NAME.text());
        UIManager.put("FileChooser.fileSizeHeaderText", FILE_COLUMN_SIZE.text());
        UIManager.put("FileChooser.fileTypeHeaderText", FILE_COLUMN_TYPE.text());
        UIManager.put("FileChooser.fileDateHeaderText", FILE_COLUMN_MODIFIED.text());
        UIManager.put("FileChooser.fileAttrHeaderText", FILE_COLUMN_ATTRIBUTES.text());
    }

    static JPanel header(Component leading, Runnable onLanguageChanged) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.add(leading, BorderLayout.CENTER);
        JPanel languageBar = bar();
        JComboBox<Language> choice = new JComboBox<>(Language.values());
        choice.setSelectedItem(Text.language());
        JLabel label = new JLabel("Language");
        label.setLabelFor(choice);
        languageBar.add(label);
        languageBar.add(choice);
        header.add(languageBar, BorderLayout.EAST);
        choice.addActionListener(event -> {
            Language language = (Language) choice.getSelectedItem();
            if (language != null && language != Text.language()) {
                applyLanguage(language);
                onLanguageChanged.run();
            }
        });
        return header;
    }

    /** 更新文字时保留现有控件、输入内容和标签页。 */
    static class Labels {
        private final List<Runnable> updates = new ArrayList<>();

        void bind(Runnable update) {
            updates.add(update);
            update.run();
        }

        void refresh() {
            updates.forEach(Runnable::run);
        }

        JLabel label(Text text) {
            JLabel label = new JLabel();
            bind(() -> label.setText(text.text()));
            return label;
        }

        JButton button(Text text, String command, ActionListener listener) {
            JButton button = Ui.button(text.text(), command, listener);
            bind(() -> button.setText(text.text()));
            return button;
        }

        void tab(JTabbedPane tabs, Text text, Component content) {
            int index = tabs.getTabCount();
            tabs.addTab(text.text(), content);
            bind(() -> tabs.setTitleAt(index, text.text()));
        }

        JTable table(Text... columns) {
            DefaultTableModel model = new DefaultTableModel(0, columns.length) {
                private static final long serialVersionUID = 1L;

                @Override
                public String getColumnName(int column) {
                    return columns[column].text();
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            JTable table = new JTable(model);
            table.setRowHeight(30);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.getTableHeader().setReorderingAllowed(false);
            table.setFillsViewportHeight(true);
            bind(() -> {
                for (int i = 0; i < columns.length; i++) {
                    table.getColumnModel().getColumn(i).setHeaderValue(columns[i].text());
                }
                table.getTableHeader().resizeAndRepaint();
            });
            return table;
        }
    }

    public static void clear(JTable table) { ((DefaultTableModel)table.getModel()).setRowCount(0); }
    public static void row(JTable table, Object[] values) { ((DefaultTableModel)table.getModel()).addRow(values); }

    static Runnable rememberSelection(JTable... tables) {
        Integer[] ids = new Integer[tables.length];
        for (int i = 0; i < tables.length; i++) {
            int row = tables[i].getSelectedRow();
            if (row >= 0) ids[i] = (Integer) tables[i].getValueAt(row, 0);
        }
        return () -> {
            for (int i = 0; i < tables.length; i++) {
                JTable table = tables[i];
                Integer id = ids[i];
                if (id == null) continue;
                for (int row = 0; row < table.getRowCount(); row++) {
                    if (id.equals(table.getValueAt(row, 0))) {
                        table.setRowSelectionInterval(row, row);
                        break;
                    }
                }
            }
        };
    }

    public static int selectedId(JTable table) {
        int row=table.getSelectedRow();
        if (row < 0) throw new IllegalArgumentException(SELECT_ROW.text());
        return ((Number)table.getValueAt(row,0)).intValue();
    }

    public static JButton button(String text, String command, ActionListener listener) {
        JButton b=new JButton(text); b.setActionCommand(command); b.addActionListener(listener); return b;
    }

    public static JPanel bar() { return new JPanel(new FlowLayout(FlowLayout.LEFT,8,8)); }

    public static boolean form(Component parent, String title, Text[] labels, JComponent[] fields) {
        JPanel panel=new JPanel(new GridLayout(labels.length,2,8,8));
        for (int i=0;i<labels.length;i++) { panel.add(new JLabel(labels[i].text())); panel.add(fields[i]); }
        panel.setPreferredSize(new Dimension(560,Math.max(160,labels.length*64)));
        return JOptionPane.showConfirmDialog(parent,panel,title,JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    static String input(Component parent, String prompt) {
        return input(parent, prompt, null);
    }

    static String input(Component parent, String prompt, Object initialValue) {
        return (String) JOptionPane.showInputDialog(parent, prompt, INPUT_TITLE.text(),
                JOptionPane.QUESTION_MESSAGE, null, null, initialValue);
    }

    static void message(Component parent, String value) {
        JOptionPane.showMessageDialog(parent, value, NOTICE_TITLE.text(), JOptionPane.INFORMATION_MESSAGE);
    }

    public static void detail(Component parent, String title, String value) {
        JTextArea area=new JTextArea(value,18,55); area.setEditable(false); area.setLineWrap(true); area.setWrapStyleWord(true); area.setCaretPosition(0);
        JOptionPane.showMessageDialog(parent,new JScrollPane(area),title,JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String text) {
        return JOptionPane.showConfirmDialog(parent,text,CONFIRM_TITLE.text(),JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void error(Component parent, Exception e) {
        String message=e.getMessage();
        if (e instanceof IOException) {
            e.printStackTrace();
            if (message == null || e instanceof FileSystemException) message=FILE_OPERATION_FAILED.text();
        }
        if (e instanceof NumberFormatException) message=ENTER_INTEGER.text();
        if (message == null) message=OPERATION_FAILED.text();
        JOptionPane.showMessageDialog(parent,message,OPERATION_FAILED.text(),JOptionPane.WARNING_MESSAGE);
    }

    private Ui() { }
}

