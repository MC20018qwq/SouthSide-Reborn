package dev.southside.utils.image;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import cc.polyfrost.oneconfig.utils.IOUtils;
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

   public String setImage(boolean copyLink) {
      JsonObject response = this.uploadToImgur();
      String imageLink = response.get("data").getAsJsonObject().get("link").getAsString();
      if (copyLink) {
         IOUtils.copyTextToClipboard(imageLink);
      }

      return imageLink;
   }

   public void getRGBAt(int x, int y) {
      this.image.getRGB(x, y);
   }

   public void copyToClipboard() {
      IOUtils.copyImageToClipboard(this.image);
      this.disposeGraphics();
   }

   @SneakyThrows
   public ImageWrapper(File file) throws IOException {
      this.image = ImageIO.read(Objects.requireNonNull(file));
      this.width = this.image.getWidth();
      this.height = this.image.getHeight();
   }

   public void fillRoundedRect(int x, int y, int width, int height, int cornerArcSize, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.fillRoundRect(x, y, width, height, cornerArcSize, cornerArcSize);
      this.disposeGraphics();
   }

   public void fillTriangle(Point first, Point second, Point third, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.fillPolygon(new int[]{first.x, second.x, third.x}, new int[]{first.y, second.y, third.y}, 3);
      this.disposeGraphics();
   }

   public void rotate(double degrees) {
      if (degrees != 0.0 && degrees != 360.0) {
         Graphics2D graphics = this.getGraphics();
         graphics.drawImage(this.image, new AffineTransformOp(AffineTransform.getRotateInstance(Math.toRadians(degrees)), 2), 0, 0);
         this.disposeGraphics();
      }
   }

   public ImageWrapper(int width, int height) {
      this.width = width;
      this.height = height;
      this.image = new BufferedImage(width, height, 2);
   }

   public static void setLineWidth(int value) {
      lineWidth = value;
   }

   public BufferedImage getImage() {
      return this.image;
   }

   public void fillCircle(int x, int y, int diameter, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.fillRoundRect(x, y, diameter, diameter, diameter, diameter);
      this.disposeGraphics();
   }

   public void setRGBAt(int x, int y, int argb) {
      this.image.setRGB(x, y, argb);
   }

   public ImageWrapper(BufferedImage sourceImage) {
      this.image = sourceImage;
      this.width = sourceImage.getWidth();
      this.height = sourceImage.getHeight();
   }

   public void crop(int x, int y, int width, int height) {
      this.image = this.image.getSubimage(x, y, width, height);
   }

   public void fillTexture(TexturePaint texturePaint, int x, int y, int width, int height) {
      Graphics2D graphics = this.getGraphics();
      graphics.setPaint(texturePaint);
      graphics.fillRect(x, y, width, height);
      this.disposeGraphics();
   }

   public void fillOval(int x, int y, int width, int height, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.fillOval(x, y, width, height);
      this.disposeGraphics();
   }

   public void setImage(BufferedImage newImage) {
      this.image = newImage;
   }

   public void drawRect(int x, int y, int width, int height, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.drawRect(x, y, width, height);
      this.disposeGraphics();
   }

   public void drawLine(int startX, int startY, int endX, int endY, int strokeWidth) {
      this.drawStrokeLine(new BasicStroke((float)strokeWidth), startX, startY, endX, endY);
   }

   public void drawText(String text, int x, int baselineY, Font font, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.setFont(font);
      graphics.drawString(text, x, baselineY);
      this.disposeGraphics();
   }

   public void flipHorizontal() {
      this.resize(-1.0, 1.0);
   }

   public void drawAt(int offsetX, int offsetY) {
      Graphics2D graphics = this.getGraphics();
      graphics.drawImage(this.image, new AffineTransformOp(AffineTransform.getTranslateInstance((double)offsetX, (double)offsetY), 2), 0, 0);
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
   public void savePng(String path) throws IOException {
      ImageIO.write(this.image, "png", new File(path));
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
         HttpURLConnection connection = (HttpURLConnection)url.openConnection();
         connection.setDoInput(true);
         connection.setDoOutput(true);
         connection.setRequestMethod("POST");
         connection.setRequestProperty("Authorization", "Client-ID 6cfc432a9954f4d");
         connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
         connection.connect();
         ByteArrayOutputStream pngBytes = new ByteArrayOutputStream();
         ImageIO.write(this.image, "png", pngBytes);
         String requestBody = URLEncoder.encode("image", "UTF-8") + "=" + URLEncoder.encode(Base64.getEncoder().encodeToString(pngBytes.toByteArray()), "UTF-8");
         BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream()));
         writer.write(requestBody);
         pngBytes.close();
         writer.close();
         if (connection.getResponseCode() != 200) {
            logger.error("Error uploading image to Imgur: " + connection.getResponseCode());
            return null;
         } else {
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            JsonObject response = new JsonParser().parse(reader).getAsJsonObject();
            reader.close();
            return response;
         }
      } catch (Exception exception) {
         exception.printStackTrace();
         logger.error("Error uploading image to Imgur.");
         return null;
      }
   }

   public void resize(double scaleX, double scaleY) {
      if (scaleX != 1.0 || scaleY != 1.0) {
         BufferedImage originalImage = this.image;
         this.image = new BufferedImage((int)Math.abs(scaleX * (double)this.image.getWidth()), (int)Math.abs((double)this.image.getHeight() * scaleY), 2);
         Graphics2D graphics = this.getGraphics();
         graphics.drawImage(originalImage, new AffineTransformOp(AffineTransform.getScaleInstance(scaleX, scaleY), 2), 0, 0);
         this.disposeGraphics();
      }
   }

   public void fillBlackAlpha(float alpha) {
      this.fill(new Color(0.0F, 0.0F, 0.0F, alpha));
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

   public void drawStrokeLine(Stroke stroke, int startX, int startY, int endX, int endY) {
      Graphics2D graphics = this.getGraphics();
      graphics.setStroke(stroke);
      graphics.drawLine(startX, startY, endX, endY);
      this.disposeGraphics();
   }

   public void fillPolygon(int offsetX, int offsetY, Polygon polygon, int argb) {
      Graphics2D graphics = this.getGraphics();
      graphics.setColor(new Color(argb, true));
      graphics.translate(offsetX, offsetY);
      graphics.fillPolygon(polygon);
      this.disposeGraphics();
   }

   public int getHeight() {
      return this.height;
   }

   public void resizeTo(int targetWidth, int targetHeight) {
      if (targetWidth != this.width || targetHeight != this.height) {
         this.resize((double)targetWidth / (double)this.width, (double)targetHeight / (double)this.height);
      }
   }

   public void flipVertical() {
      this.resize(1.0, -1.0);
   }

   @SneakyThrows
   public ImageWrapper(String resourcePath) throws IOException {
      this.image = ImageIO.read(Objects.requireNonNull(ImageWrapper.class.getResourceAsStream(resourcePath)));
      this.width = this.image.getWidth();
      this.height = this.image.getHeight();
   }
}
