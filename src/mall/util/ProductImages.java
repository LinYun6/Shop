package mall.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.UUID;
import javax.imageio.IIOException;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import static mall.util.Text.*;

/** 本地图片文件管理。补充知识：ImageIO读取图片信息、Files复制文件。 */
public class ProductImages {
    private final File directory;

    public ProductImages(String dataPath) {
        directory=new File(new File(dataPath).getAbsoluteFile().getParentFile(),"images");
    }

    public String importFile(File source) throws IOException {
        if (source==null || !source.isFile()) throw new IOException(PHOTO_NOT_FOUND.text());
        if (source.length()>10L*1024*1024) throw new IOException(PHOTO_SIZE.text());
        String format;
        try (ImageInputStream input=ImageIO.createImageInputStream(source)) {
            if (input==null) throw new IOException(PHOTO_UNREADABLE.text());
            Iterator<ImageReader> readers=ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException(PHOTO_SELECT_FORMAT.text());
            ImageReader reader=readers.next();
            try {
                reader.setInput(input);
                format=reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                if (!format.equals("jpeg") && !format.equals("jpg") && !format.equals("png") && !format.equals("gif")) throw new IOException(PHOTO_FORMAT.text());
                int width=reader.getWidth(0); int height=reader.getHeight(0);
                if (width<1 || height<1 || width>4000 || height>4000) throw new IOException(PHOTO_DIMENSIONS.text());
                // 真正解码一次，防止只包含文件头的损坏文件被保存。
                reader.read(0);
            } finally { reader.dispose(); }
        } catch (IIOException ex) {
            throw new IOException(PHOTO_UNREADABLE.text(), ex);
        }
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException(PHOTO_FOLDER_FAILED.text());
        String name=UUID.randomUUID().toString()+"."+(format.equals("jpeg") ? "jpg" : format);
        Files.copy(source.toPath(),new File(directory,name).toPath());
        return name;
    }

    public File resolve(String name) throws IOException {
        if (name==null || name.length()==0) return null;
        File file=new File(directory,name).getCanonicalFile();
        if (!file.getParentFile().equals(directory.getCanonicalFile())) throw new IOException(PHOTO_PATH_INVALID.text());
        return file;
    }

    /** 仅在保存商品失败时清理本次新复制的图片。 */
    public void discard(String name) {
        try { File file=resolve(name); if (file!=null) Files.deleteIfExists(file.toPath()); }
        catch(IOException e) { e.printStackTrace(); }
    }
}
