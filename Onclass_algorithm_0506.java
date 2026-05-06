import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Onclass_algorithm_0506 {

    // 定義轉換後的圖片大小，例如 32x32，這樣向量長度就是 1024
    private static final int TARGET_SIZE = 32;

    public static void main(String[] args) {
        try {
            // 1. 載入 5 張圖片並轉為特徵向量 (這就是簡報中的 D(x))
            double[] vector1 = imageToVector("img1.png"); // Anchor: 原圖 (ICE)
            double[] vector2 = imageToVector("img2.png"); // Positive 1: 相似但有明顯差異
            double[] vector3 = imageToVector("img3.png"); // Positive 2: 幾乎一模一樣 (彩虹塗裝/微小差異)
            double[] vector4 = imageToVector("img4.png"); // Negative 1: 完全不同的列車 (DB S-Bahn)
            double[] vector5 = imageToVector("img5.png"); // Negative 2: 完全不同的場景與物件 (火箭)

            // 2. 計算所有圖片與 img1 (Anchor) 的 L2 距離
            double dist1_3 = calculateL2Distance(vector1, vector3);
            double dist1_2 = calculateL2Distance(vector1, vector2);
            double dist1_4 = calculateL2Distance(vector1, vector4);
            double dist1_5 = calculateL2Distance(vector1, vector5);

            System.out.println("========== L2 距離比較 (值越小代表越相似) ==========");
            System.out.printf("1. img1 與 img3 (微小差異/彩虹塗裝) 的距離 : %.4f (預期最小)\n", dist1_3);
            System.out.printf("2. img1 與 img2 (相似但有差異) 的距離     : %.4f\n", dist1_2);
            System.out.printf("3. img1 與 img4 (不同列車 DB S) 的距離    : %.4f\n", dist1_4);
            System.out.printf("4. img1 與 img5 (完全不同/火箭) 的距離      : %.4f (預期最大)\n", dist1_5);
            System.out.println("===================================================\n");

            // 3. 計算簡報中的對比學習負樣本 Loss
            // 公式：L = max(0, C - ||D(x1) - D(x2)||2)
            double marginC = 10.0; // 設定安全邊界值 C
            System.out.println("========== 負樣本 Loss 計算 (設定邊界 C = " + marginC + ") ==========");
            
            double loss4 = Math.max(0, marginC - dist1_4);
            double loss5 = Math.max(0, marginC - dist1_5);

            System.out.printf("img4 (DB S) 的 Loss : %.4f\n", loss4);
            System.out.printf("img5 (火箭) 的 Loss : %.4f\n", loss5);
            
            System.out.println("\n[結果分析]");
            if(loss5 == 0) {
                System.out.println("火箭的特徵差異極大，距離已經超過邊界 C，模型不需要再針對它進行優化 (Loss = 0)。");
            } else {
                System.out.println("火箭的距離還沒有大於邊界 C，Loss 大於 0。");
            }

        } catch (Exception e) {
            System.err.println("發生錯誤，請確認圖片 (img1.jpg ~ img5.jpg) 是否都在專案目錄下：" + e.getMessage());
        }
    }

    /**
     * 函數 D(x)：將圖片轉為一維特徵向量 (基礎灰階法)
     */
    public static double[] imageToVector(String imagePath) throws Exception {
        BufferedImage originalImage = ImageIO.read(new File(imagePath));
        if (originalImage == null) {
            throw new Exception("找不到圖片: " + imagePath);
        }

        BufferedImage resizedImage = new BufferedImage(TARGET_SIZE, TARGET_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(originalImage.getScaledInstance(TARGET_SIZE, TARGET_SIZE, Image.SCALE_SMOOTH), 0, 0, null);
        g2d.dispose();

        double[] vector = new double[TARGET_SIZE * TARGET_SIZE];
        int index = 0;
        for (int y = 0; y < TARGET_SIZE; y++) {
            for (int x = 0; x < TARGET_SIZE; x++) {
                int rgb = resizedImage.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                double gray = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                vector[index++] = gray;
            }
        }
        return vector;
    }

    /**
     * 計算兩個向量的 L2 距離 (歐幾里得距離)
     */
    public static double calculateL2Distance(double[] v1, double[] v2) {
        double sum = 0.0;
        for (int i = 0; i < v1.length; i++) {
            double diff = v1[i] - v2[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }
}