package mall.dao;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.locks.ReentrantLock;

import static mall.util.Text.*;

/** 每次操作先加锁，再读出数据。保存时以同目录临时文件替换整份文本。 */
public final class TextStore {
    private static final ReentrantLock PROCESS_LOCK = new ReentrantLock();
    private final Path path;
    private final Path lockPath;

    public TextStore(String filename) {
        path = Paths.get(filename).toAbsolutePath().normalize();
        if (path.getFileName() == null) throw new IllegalArgumentException(DATA_PATH_REQUIRED.text());
        lockPath = path.resolveSibling(path.getFileName() + ".lock");
    }

    public String getPath() { return path.toString(); }

    public void initialize() throws IOException {
        Files.createDirectories(path.getParent());
        try (Access access = open(true)) {
            if (access.newFile) access.save();
        }
    }

    public Access open() throws IOException {
        return open(false);
    }

    private Access open(boolean initialize) throws IOException {
        PROCESS_LOCK.lock();
        FileChannel channel = null;
        boolean opened = false;
        try {
            channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock lock = channel.lock();
            boolean newFile = initialize && Files.notExists(path);
            ShopData data = newFile ? ShopData.demo() : TextFormat.read(path);
            Access access = new Access(channel, lock, data, newFile);
            opened = true;
            return access;
        } finally {
            if (!opened) {
                try {
                    if (channel != null) channel.close();
                } finally {
                    PROCESS_LOCK.unlock();
                }
            }
        }
    }

    public final class Access implements AutoCloseable {
        private final FileChannel channel;
        private final FileLock lock;
        private final ShopData data;
        private final boolean newFile;

        private Access(FileChannel channel, FileLock lock, ShopData data, boolean newFile) {
            this.channel = channel;
            this.lock = lock;
            this.data = data;
            this.newFile = newFile;
        }

        public ShopData data() { return data; }

        public void save() throws IOException {
            if (!lock.isValid()) throw new IOException(DATA_LOCK_REQUIRED.text());
            Path temp = Files.createTempFile(path.getParent(), ".shop-", ".tmp");
            try {
                TextFormat.write(temp, data);
                try (FileChannel output = FileChannel.open(temp, StandardOpenOption.WRITE)) {
                    output.force(true);
                }
                Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException | RuntimeException failure) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException cleanup) {
                    failure.addSuppressed(cleanup);
                }
                throw failure;
            }
        }

        @Override
        public void close() throws IOException {
            try {
                channel.close(); 
            } finally {
                PROCESS_LOCK.unlock();
            }
        }
    }
}
