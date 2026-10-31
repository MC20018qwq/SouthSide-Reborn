package dev.southside.util.image;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.util.misc.IOUtil;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.TexturePaint;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.Objects;
import javax.imageio.ImageIO;
import lombok.SneakyThrows;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public class ImageWrapper {
   public static final Logger logger = LogManager.getLogger("OneConfig Images");
   public BufferedImage image;
   public Graphics2D graphics = null;
   public final int width;
   public final int height;
   public static int lineWidth = 122;

   public String setImage(boolean flag) {
      JsonObject jsonObject = this.uploadToImgur();
      String asString = jsonObject.get("data").getAsJsonObject().get("link").getAsString();
      if (flag) {
         IOUtil.copyTextToClipboard(asString);
      }

      return asString;
   }

   public void getRGBAt(int n, int n2) {
      this.image.getRGB(n, n2);
   }

   public void copyToClipboard() {
      IOUtil.copyImageToClipboard(this.image);
      this.disposeGraphics();
   }

   @SneakyThrows
   public ImageWrapper(File file) throws IOException {
      this.image = ImageIO.read(Objects.requireNonNull(file));
      this.width = this.image.getWidth();
      this.height = this.image.getHeight();
   }

   public void fillRoundedRect(int n, int n2, int n3, int n4, int n5, int n6) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n6, true));
      graphics.fillRoundRect(n, n2, n3, n4, n5, n5);
      this.disposeGraphics();
   }

   public void fillTriangle(Point point, Point point2, Point point3, int n) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n, true));
      graphics.fillPolygon(new int[]{point.x, point2.x, point3.x}, new int[]{point.y, point2.y, point3.y}, 3);
      this.disposeGraphics();
   }

   public void rotate(double d) {
      if (d != 0.0 && d != 360.0) {
         Graphics2D graphics = this.getGraphics();
         graphics.drawImage(this.image, new AffineTransformOp(AffineTransform.getRotateInstance(Math.toRadians(d)), 2), 0, 0);
         this.disposeGraphics();
      }
   }

   public ImageWrapper(int n, int n2) {
      this.width = n;
      this.height = n2;
      this.image = new BufferedImage(n, n2, 2);
   }

   public static void setImage(int n) {
      lineWidth = n;
   }

   public BufferedImage getImage() {
      return this.image;
   }

   public void fillCircle(int n, int n2, int n3, int n4) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n4, true));
      graphics.fillRoundRect(n, n2, n3, n3, n3, n3);
      this.disposeGraphics();
   }

   public void setRGBAt(int n, int n2, int n3) {
      this.image.setRGB(n, n2, n3);
   }

   public ImageWrapper(BufferedImage bufferedImage) {
      this.image = bufferedImage;
      this.width = bufferedImage.getWidth();
      this.height = bufferedImage.getHeight();
   }

   public void crop(int n, int n2, int n3, int n4) {
      this.image = this.image.getSubimage(n, n2, n3, n4);
   }

   public void fillTexture(TexturePaint texturePaint, int n, int n2, int n3, int n4) {
      Graphics2D graphics = this.getGraphics();
      graphics.setPaint(texturePaint);
      graphics.fillRect(n, n2, n3, n4);
      this.disposeGraphics();
   }

   public void fillOval(int n, int n2, int n3, int n4, int n5) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n5, true));
      graphics.fillOval(n, n2, n3, n4);
      this.disposeGraphics();
   }

   public void setImage(BufferedImage bufferedImage) {
      this.image = bufferedImage;
   }

   public void drawRect(int n, int n2, int n3, int n4, int n5) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n5, true));
      graphics.drawRect(n, n2, n3, n4);
      this.disposeGraphics();
   }

   public void drawLine(int n, int n2, int n3, int n4, int n5) {
      this.drawStrokeLine(new BasicStroke((float)n5), n, n2, n3, n4);
   }

   public void drawText(String str, int n, int n2, Font font, int n3) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n3, true));
      graphics.setFont(font);
      graphics.drawString(str, n, n2);
      this.disposeGraphics();
   }

   public void flipHorizontal() {
      this.resize(71450783003977L, -1.0, 1.0);
   }

   public void drawAt(int n, int n2) {
      Graphics2D graphics = this.getGraphics();
      graphics.drawImage(this.image, new AffineTransformOp(AffineTransform.getTranslateInstance((double)n, (double)n2), 2), 0, 0);
      this.disposeGraphics();
   }

   @SneakyThrows
   public ImageWrapper(InputStream inputStream) throws IOException {
      this.image = ImageIO.read(inputStream);
      this.width = this.image.getWidth();
      this.height = this.image.getHeight();
   }

   public Graphics2D getGraphics() {
      if (this.graphics == null) {
         this.graphics = this.image.createGraphics();
         this.graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      }

      return this.graphics;
   }

   @SneakyThrows
   public void savePng(String str) throws IOException {
      ImageIO.write(this.image, "png", new File(str));
   }

   public void fill(Color color) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(color);
      graphics.fillRect(0, 0, this.width, this.height);
      this.disposeGraphics();
   }

   public JsonObject uploadToImgur() {
      try {
         URL url = new URL("https://api.imgur.com/3/image");
         HttpURLConnection httpURLConnection = (HttpURLConnection)url.openConnection();
         httpURLConnection.setDoInput(true);
         httpURLConnection.setDoOutput(true);
         httpURLConnection.setRequestMethod("POST");
         httpURLConnection.setRequestProperty("Authorization", "Client-ID 6cfc432a9954f4d");
         httpURLConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
         httpURLConnection.connect();
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         ImageIO.write(this.image, "png", byteArrayOutputStream);
         String str = URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(Base64.getEncoder().encodeToString(byteArrayOutputStream.toByteArray()), "UTF-8");
         BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(httpURLConnection.getOutputStream()));
         bufferedWriter.write(str);
         byteArrayOutputStream.close();
         bufferedWriter.close();
         if (httpURLConnection.getResponseCode() != 200) {
            logger.error("Error uploading image to Imgur: " + httpURLConnection.getResponseCode());
            return null;
         } else {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            JsonObject jsonObject = new JsonParser().parse(bufferedReader).getAsJsonObject();
            bufferedReader.close();
            return jsonObject;
         }
      } catch (Exception exception) {
         exception.printStackTrace();
         logger.error("Error uploading image to Imgur.");
         return null;
      }
   }

   public void resize(long l, double d, double d2) {
      if (d != 1.0 || d2 != 1.0) {
         BufferedImage image = this.image;
         this.image = new BufferedImage((int)Math.abs(d * (double)this.image.getWidth()), (int)Math.abs((double)this.image.getHeight() * d2), 2);
         Graphics2D graphics = this.getGraphics();
         graphics.drawImage(image, new AffineTransformOp(AffineTransform.getScaleInstance(d, d2), 2), 0, 0);
         this.disposeGraphics();
      }
   }

   public void fillBlackAlpha(float f) {
      this.fill(new Color(0.0F, 0.0F, 0.0F, f));
   }

   public void fillWithPaint(Paint paint) {
      Graphics2D graphics = this.getGraphics();
      graphics.setPaint(paint);
      graphics.fillRect(0, 0, this.width, this.height);
      this.disposeGraphics();
   }

   public int getWidth() {
      return this.width;
   }

   public void disposeGraphics() {
      if (this.graphics != null) {
         this.graphics.dispose();
         this.graphics = null;
      }
   }

   public void drawStrokeLine(Stroke stroke, int n, int n2, int n3, int n4) {
      Graphics2D graphics = this.getGraphics();
      graphics.setStroke(stroke);
      graphics.drawLine(n, n2, n3, n4);
      this.disposeGraphics();
   }

   public void fillPolygon(int n, int n2, Polygon polygon, int n3) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(n3, true));
      graphics.translate(n, n2);
      graphics.fillPolygon(polygon);
      this.disposeGraphics();
   }

   public int getHeight() {
      return this.height;
   }

   public void resizeTo(int n, int n2) {
      if (n != this.width || n2 != this.height) {
         this.resize(99490698425824L, (double)n / (double)this.width, (double)n2 / (double)this.height);
      }
   }

   public void flipVertical() {
      this.resize(62357230838300L, 1.0, -1.0);
   }

   @SneakyThrows
   public ImageWrapper(String str) throws IOException {
      this.image = ImageIO.read(Objects.requireNonNull(ImageWrapper.class.getResourceAsStream(str)));
      this.width = this.image.getWidth();
      this.height = this.image.getHeight();
   }
}
