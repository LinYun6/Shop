package mall.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

import static mall.util.Text.*;

/** 管理员商品表单中的可选照片控件，确认保存前不复制文件。 */
public class ImagePicker extends JPanel implements ActionListener {
    private static final long serialVersionUID=1L;
    private final JLabel filename=new JLabel();
    private File selectedFile;
    private boolean removeRequested;

    public ImagePicker(boolean hasPhoto) {
        super(new BorderLayout());
        JPanel buttons=new JPanel();
        buttons.add(Ui.button(PICK_PHOTO.text(),"choose",this)); buttons.add(Ui.button(REMOVE_PHOTO.text(),"remove",this));
        add(buttons,BorderLayout.NORTH); add(filename,BorderLayout.CENTER);
        filename.setText((hasPhoto ? PHOTO_SAVED : PHOTO_NOT_SELECTED).text());
    }

    public File getSelectedFile() { return selectedFile; }
    public boolean isRemoveRequested() { return removeRequested; }

    @Override
    public void actionPerformed(ActionEvent e) {
        if ("remove".equals(e.getActionCommand())) {
            selectedFile=null; removeRequested=true; filename.setText(REMOVE_PHOTO_ON_SAVE.text()); return;
        }
        JFileChooser chooser=new JFileChooser();
        chooser.setDialogTitle(PICK_PRODUCT_PHOTO.text());
        chooser.setFileFilter(new FileNameExtensionFilter(PHOTO_FILTER.text(),"jpg","jpeg","png","gif"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog((Component)this)==JFileChooser.APPROVE_OPTION) {
            selectedFile=chooser.getSelectedFile(); removeRequested=false;
            filename.setText(selectedFile.getName()); filename.setToolTipText(selectedFile.getAbsolutePath());
        }
    }
}
