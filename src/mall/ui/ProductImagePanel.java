package mall.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import static mall.util.Text.*;

/** 对应教材 ImageIcon、JLabel，按比例显示选中商品的照片。 */
public class ProductImagePanel extends JPanel {
    private static final long serialVersionUID=1L;
    private final JLabel image=new JLabel(SELECT_PRODUCT.text(),SwingConstants.CENTER);
    private final JLabel name=new JLabel(PRODUCT_IMAGE.text(),SwingConstants.CENTER);

    public ProductImagePanel() {
        super(new BorderLayout(8,8));
        setPreferredSize(new Dimension(300,350));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEtchedBorder(),BorderFactory.createEmptyBorder(12,10,12,10)));
        add(name,BorderLayout.NORTH); add(image,BorderLayout.CENTER);
    }

    public void clear() { name.setText(PRODUCT_IMAGE.text()); name.setToolTipText(null); image.setIcon(null); image.setText(SELECT_PRODUCT.text()); }

    public void showPhoto(String productName, File file) {
        name.setText(productName); name.setToolTipText(productName); image.setIcon(null);
        if (file==null) { image.setText(NO_PRODUCT_IMAGE.text()); return; }
        try {
            BufferedImage original=ImageIO.read(file);
            if (original==null) throw new IOException(INVALID_IMAGE.text());
            int width=original.getWidth(); int height=original.getHeight();
            double scale=Math.min(1.0,Math.min(275.0/width,320.0/height));
            Image scaled=original.getScaledInstance(Math.max(1,(int)(width*scale)),Math.max(1,(int)(height*scale)),Image.SCALE_SMOOTH);
            image.setText(""); image.setIcon(new ImageIcon(scaled));
        } catch(IOException e) { image.setText(IMAGE_DISPLAY_FAILED.text()); }
    }
}
