package parking;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * 数据持久化类：使用对象序列化（ObjectOutputStream / ObjectInputStream）
 * 将整个停车场对象保存到文件，程序启动时自动加载。
 */
public class DataStorage {

    /** 数据文件路径 */
    private final File file;

    /**
     * @param path 数据文件路径
     */
    public DataStorage(String path) {
        this.file = new File(path);
    }

    /**
     * 保存停车场数据到文件（目录不存在时自动创建）。
     *
     * @param lot 停车场对象
     * @throws IOException 写文件失败时抛出
     */
    public void save(ParkingLot lot) throws IOException {
        File dir = file.getAbsoluteFile().getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(lot);
        }
    }

    /**
     * 从文件加载停车场数据。文件不存在时返回 null。
     *
     * @return 停车场对象；文件不存在返回 null
     * @throws IOException            读文件失败时抛出
     * @throws ClassNotFoundException 类定义不匹配时抛出
     */
    public ParkingLot load() throws IOException, ClassNotFoundException {
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (ParkingLot) in.readObject();
        }
    }

    /** @return 数据文件绝对路径 */
    public String getPath() {
        return file.getAbsolutePath();
    }
}
