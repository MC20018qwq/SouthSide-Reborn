package dev.southside.util.net;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import lombok.SneakyThrows;

public class QQAccountFetcher {
   public static final int INT_VALUE = 4300;
   public static final int INT_VALUE2 = 4319;
   public static final int INT_VALUE3 = 1500;
   public static final int INT_VALUE4 = 3000;
   public static Pattern pattern;
   public static Pattern nicknamePattern;
   public static SSLContext SSLContext;
   public static HostnameVerifier hostnameVerifier;
   public static String[] STRING_ARRAY;
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   public static String findLocalToken(CookieManager cookieManager, long controlKey) {
      String str = "pt_local_token";
      Iterator httpCookieIterator = cookieManager.getCookieStore().getCookies().iterator();
      boolean flag = false;
      boolean flag2 = flag;

      while (httpCookieIterator.hasNext()) {
         HttpCookie httpCookie = (HttpCookie)httpCookieIterator.next();
         boolean flag3 = str.equals(httpCookie.getName());
         boolean flag4;
         if (controlKey < 0L) {
            flag4 = flag3;
         } else {
            if (flag3) {
               return httpCookie.getValue();
            }

            flag4 = flag2;
         }

         if (flag4) {
            break;
         }
      }

      return null;
   }

   public static String fetchFirstUin(long l) {
      long l2 = 96185963704282L ^ l;
      long l3 = l2 ^ 53464428719446L;
      List list = fetchAccountList(l3);
      return list.isEmpty() ? null : ((QQAccountFetcher.QqAccount)list.get(0)).uin();
   }

   public static int decryptInt(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 25838;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/Cm", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public static List<QQAccountFetcher.QqAccount> fetchAccountList(long l) {
      long l2 = 96185963704282L ^ l;
      long l3 = l2 ^ 38041762820811L;
      long l4 = l2 ^ 139890328688221L;
      long l5 = l2 ^ 6384491197140L;
      LinkedHashMap linkedHashMap = new LinkedHashMap();
      CookieManager cookieManager = new CookieManager();

      String str;
      String str2;
      try {
         fetchLoginCookies(cookieManager, l5);
         str = findLocalToken(cookieManager, l4);
         str2 = buildCookieHeader(cookieManager);
         if (str == null) {
            return Collections.emptyList();
         }
      } catch (Exception exception) {
         return Collections.emptyList();
      }

      for (int i = decryptInt(31093, 2166352731088896304L ^ l2); i <= decryptInt(11340, 762050609424667655L ^ l2); i++) {
         try {
            String str3 = requestUinPage(l3, i, str, str2);
            if (str3 != null) {
               Matcher matcher = pattern.matcher(str3);
               Matcher matcher2 = nicknamePattern.matcher(str3);

               while (matcher.find()) {
                  String str4 = matcher.group(1);
                  boolean flag = matcher2.find();
                  String str5 = flag ? matcher2.group(1) : "";

                  linkedHashMap.putIfAbsent(str4, new QQAccountFetcher.QqAccount(str4, str5));
               }
            }
         } catch (Exception exception2) {
         }
      }

      return new ArrayList<>(linkedHashMap.values());
   }

   public static List fetchUinList(long l) {
      long l2 = 96185963704282L ^ l;
      long l3 = l2 ^ 94437329755443L;
      List<QQAccountFetcher.QqAccount> qqAccounts = fetchAccountList(l3);
      ArrayList arrayList = new ArrayList();

      for (QQAccountFetcher.QqAccount qqAccount : qqAccounts) {
         arrayList.add(qqAccount.uin());
      }

      return arrayList;
   }

   static {
      clinit$body();
   }

   @SneakyThrows
   public static String requestUinPage(long l, int n, String str, String str2) throws Exception {
      long l2 = 96185963704282L ^ l;
      String str3 = "https://localhost.ptlogin2.qq.com:" + n + "/pt_get_uins?callback=ptui_getuins_CB&r=0.8987470931280881&pt_local_tk=" + str;
      URL url = new URL(str3);
      HttpsURLConnection httpsURLConnection = (HttpsURLConnection)url.openConnection();
      httpsURLConnection.setSSLSocketFactory(SSLContext.getSocketFactory());
      httpsURLConnection.setHostnameVerifier(hostnameVerifier);
      httpsURLConnection.setConnectTimeout(decryptInt(2453, 8459938105547467981L ^ l2));
      httpsURLConnection.setReadTimeout(decryptInt(14805, 1138533101088808073L ^ l2));
      httpsURLConnection.setRequestMethod("GET");
      httpsURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36");
      httpsURLConnection.setRequestProperty("Referer", "https://xui.ptlogin2.qq.com/");
      httpsURLConnection.setRequestProperty("Host", "localhost.ptlogin2.qq.com:" + n);
      httpsURLConnection.setRequestProperty("Cookie", str2);

      Object obj;
      try {
         int responseCode = httpsURLConnection.getResponseCode();
         if (responseCode == decryptInt(4229, 8308615434822006235L ^ l2)) {
            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpsURLConnection.getInputStream(), StandardCharsets.UTF_8))) {
               StringBuilder stringBuilder = new StringBuilder();

               while (true) {
                  String line = bufferedReader.readLine();
                  if (line == null) {
                     return stringBuilder.toString();
                  }

                  stringBuilder.append(line);
               }
            }
         }

         obj = null;
      } finally {
         httpsURLConnection.disconnect();
      }

      return (String)obj;
   }

   public static boolean verifyHostname(String str, SSLSession sslSession) {
      return true;
   }

   public static String buildCookieHeader(CookieManager cookieManager) {
      StringBuilder stringBuilder = new StringBuilder();

      for (HttpCookie httpCookie : cookieManager.getCookieStore().getCookies()) {
         if (stringBuilder.length() > 0) {
            stringBuilder.append("; ");
         }

         stringBuilder.append(httpCookie.getName()).append("=").append(httpCookie.getValue());
      }

      return stringBuilder.toString();
   }

   @SneakyThrows
   public static void fetchLoginCookies(CookieManager cookieManager, long l) throws Exception {
      long l2 = 96185963704282L ^ l;
      URL url = new URL("https://xui.ptlogin2.qq.com/cgi-bin/xlogin?s_url=https://qzs.qq.com/qzone/v5/loginsucc.html?para=izone");
      HttpsURLConnection httpsURLConnection = (HttpsURLConnection)url.openConnection();
      httpsURLConnection.setSSLSocketFactory(SSLContext.getSocketFactory());
      httpsURLConnection.setHostnameVerifier(hostnameVerifier);
      httpsURLConnection.setConnectTimeout(decryptInt(27481, 7023375508034080273L ^ l2));
      httpsURLConnection.setReadTimeout(decryptInt(31873, 5485717130255489473L ^ l2));
      httpsURLConnection.setRequestMethod("GET");
      httpsURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36");
      httpsURLConnection.setInstanceFollowRedirects(true);

      try {
         httpsURLConnection.getResponseCode();
         Map<String, List<String>> istMap = httpsURLConnection.getHeaderFields();
         List<String> strings = istMap.get("Set-Cookie");
         if (strings != null) {
            for (String str : strings) {
               try {
                  cookieManager.getCookieStore().add(url.toURI(), HttpCookie.parse(str).get(0));
               } catch (Exception exception) {
               }
            }
         }
      } finally {
         httpsURLConnection.disconnect();
      }
   }

   private static void clinit$body() {
      STRING_ARRAY = new String[]{
         "Cookie",
         "GET",
         "https://xui.ptlogin2.qq.com/cgi-bin/xlogin?s_url=https://qzs.qq.com/qzone/v5/loginsucc.html?para=izone",
         "Referer",
         "TLS",
         "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36",
         "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/123.0.0.0 Safari/537.36",
         "/pt_get_uins?callback=ptui_getuins_CB&r=0.8987470931280881&pt_local_tk=",
         "https://xui.ptlogin2.qq.com/",
         "Host",
         "https://localhost.ptlogin2.qq.com:",
         "https://xui.ptlogin2.qq.com/cgi-bin/xlogin?s_url=https://qzs.qq.com/qzone/v5/loginsucc.html?para=izone",
         "localhost.ptlogin2.qq.com:",
         "GET",
         "User-Agent",
         "\"nickname\"\\s*:\\s*\"(.*?)\"",
         "Failed to init SSL context",
         "Set-Cookie",
         "User-Agent",
         "pt_local_token",
         "; ",
         "\"uin\"\\s*:\\s*(\\d{5,12})"
      };
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{
         4734381626179178640L,
         5827951343924198847L,
         2844708093800880975L,
         -7142795099240740836L,
         -7557708598648187797L,
         -8523320014975812392L,
         -2282195226558791437L,
         6991141496124673242L,
         7210188393200419839L,
         -9222148661237419521L,
         2323999776471937139L
      };
      decodedIntConstants = new Integer[11];
      String[] strs = STRING_ARRAY;
      pattern = Pattern.compile(strs[21]);
      nicknamePattern = Pattern.compile(strs[15]);
      hostnameVerifier = QQAccountFetcher::verifyHostname;

      try {
         SSLContext = javax.net.ssl.SSLContext.getInstance(strs[4]);
         SSLContext.init(null, new TrustManager[]{new QQAccountFetcher.TrustAllTrustManager()}, null);
      } catch (Exception exception) {
         throw new RuntimeException(STRING_ARRAY[16], exception);
      }
   }

   public static record QqAccount(String uin, String nickname) {

      @Override
      public String toString() {
         return this.uin + " (" + this.nickname + ")";
      }
   }

   public static class TrustAllTrustManager implements X509TrustManager {
      @Override
      public void checkClientTrusted(X509Certificate[] x509Certificates, String str) {
      }

      @Override
      public void checkServerTrusted(X509Certificate[] x509Certificates, String str) {
      }

      TrustAllTrustManager() {
      }

      @Override
      public X509Certificate[] getAcceptedIssuers() {
         return new X509Certificate[0];
      }
   }
}
