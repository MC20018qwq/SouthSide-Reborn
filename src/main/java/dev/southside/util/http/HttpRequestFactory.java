package dev.southside.util.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.southside.util.DateJsonDeserializer;
import dev.southside.util.JsonUtil;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;
import lombok.SneakyThrows;
import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.HttpResponse;
import org.apache.http.client.CookieStore;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.config.RequestConfig.Builder;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;

public class HttpRequestFactory {
   public static final Gson gson = new GsonBuilder()
      .setExclusionStrategies(new JsonUtil.AnnotationExclusionStrategy())
      .registerTypeAdapter(Date.class, new DateJsonDeserializer())
      .create();

   public static HttpRequestFactory.HttpRequestBuilder createPost(String str) {
      return new HttpRequestFactory.HttpRequestBuilder(HttpRequestFactory.HttpMethod.POST, str);
   }

   public static HttpRequestFactory.HttpRequestBuilder createRequest(HttpRequestFactory.HttpMethod httpMethod, String str) {
      return new HttpRequestFactory.HttpRequestBuilder(httpMethod, str);
   }

   public static HttpRequestFactory.HttpRequestBuilder createGet(String str) {
      return new HttpRequestFactory.HttpRequestBuilder(HttpRequestFactory.HttpMethod.GET, str);
   }

   public interface HttpEntityMapper<T> {
      T mapEntity(HttpEntity httpEntity);
   }

   public static enum HttpMethod {
      GET,
      POST;

      public static final HttpRequestFactory.HttpMethod[] valuesCache = valuesArray();

      public static HttpRequestFactory.HttpMethod fromName(String str) {
         return Enum.valueOf(HttpRequestFactory.HttpMethod.class, str);
      }

      public static HttpRequestFactory.HttpMethod[] valuesArray() {
         return new HttpRequestFactory.HttpMethod[]{GET, POST};
      }
   }

   public static class HttpRequestBuilder {
      public final HttpClientContext httpClientContext = HttpClientContext.create();
      public final CookieStore cookieStore = new BasicCookieStore();
      public final HttpRequestBase httpRequestBase;
      public final Builder requestConfigBuilder = RequestConfig.custom();
      public boolean keepAlive = true;
      public String charset = "UTF-8";

      public HttpRequestFactory.HttpRequestBuilder setProxy(String str, int n) {
         this.requestConfigBuilder.setProxy(new HttpHost(str, n));
         return this;
      }

      public Object mapBytes(Function function) {
         return function.apply(this.getBytes());
      }

      public Object mapBodyWithArg(BiFunction biFunction, Object obj) {
         return biFunction.apply(this.getBody(), obj);
      }

      public byte[] readBytesWithBufferSize(int n) {
         return (byte[])this.executeWithEntityMapper(var1x -> readEntityBytes(n, var1x));
      }

      public Object parseJson(Function function, Type type) {
         String str = (String)function.apply(this.getBytes());
         Object obj;
         if (str == null) {
            obj = null;
         } else {
            obj = HttpRequestFactory.gson.fromJson(str, type);
         }

         return obj;
      }

      public InputStream getInputStream() {
         return (InputStream)this.executeWithEntityMapper(HttpRequestFactory.HttpRequestBuilder::getEntityStream);
      }

      public HttpRequestFactory.HttpRequestBuilder setBinaryBodyFromJson(Function function, Object obj) {
         return this.setBinaryBody((byte[])function.apply(HttpRequestFactory.gson.toJson(obj)));
      }

      @SneakyThrows
      public static byte[] readEntityBytes(int n, HttpEntity httpEntity) {
         try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            byte[] bs = new byte[n];

            while (true) {
               int n2 = httpEntity.getContent().read(bs);
               if (n2 <= 0) {
                  return byteArrayOutputStream.toByteArray();
               }

               byteArrayOutputStream.write(bs, 0, n2);
            }
         } catch (IOException ioException) {
            return null;
         }
      }

      public HttpRequestFactory.HttpRequestBuilder setHeader(String str, Object obj) {
         this.httpRequestBase.setHeader(str, obj.toString());
         return this;
      }

      @SneakyThrows
      public Object setHeader(HttpRequestFactory.HttpResultCallback httpResultCallback) {
         try {
            Object obj;
            try (CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build()) {
               if (!this.keepAlive) {
                  this.httpRequestBase.setHeader("Connection", "close");
               }

               this.httpRequestBase.setConfig(this.requestConfigBuilder.build());
               closeableHttpClient.execute(this.httpRequestBase);
               obj = httpResultCallback.getResult();
            }

            return obj;
         } catch (IOException ioException) {
            ioException.printStackTrace();
            return null;
         }
      }

      public HttpRequestFactory.HttpRequestBuilder setAccept(String str) {
         this.httpRequestBase.setHeader("Accept", str);
         return this;
      }

      public Object mapBodyThenParseJson(BiFunction biFunction, String str, Type type) {
         String str2 = (String)biFunction.apply(this.getBody(), str);
         Object obj;
         if (str2 == null) {
            obj = null;
         } else {
            obj = HttpRequestFactory.gson.fromJson(str2, type);
         }

         return obj;
      }

      @SneakyThrows
      public Object executeWithResponseMapper(HttpRequestFactory.HttpResponseMapper httpResponseMapper) {
         try {
            Object obj;
            try (CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build()) {
               if (!this.keepAlive) {
                  this.httpRequestBase.setHeader("Connection", "close");
               }

               this.httpRequestBase.setConfig(this.requestConfigBuilder.build());
               CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(this.httpRequestBase);
               obj = httpResponseMapper.mapResponse(closeableHttpResponse);
            }

            return obj;
         } catch (IOException ioException) {
            ioException.printStackTrace();
            return null;
         }
      }

      public HttpRequestFactory.HttpRequestBuilder acceptJson() {
         return this.setAccept("application/json, text/json, text/x-json, text/javascript");
      }

      public HttpRequestFactory.HttpRequestBuilder setJsonFrom(Object obj) {
         return this.setJsonBody(HttpRequestFactory.gson.toJson(obj));
      }

      public HttpRequestFactory.HttpRequestBuilder closeConnection() {
         this.keepAlive = false;
         return this;
      }

      public Object mapBytesThenParseJson(BiFunction biFunction, String str, Type type) {
         String str2 = (String)biFunction.apply(this.getBytes(), str);
         Object obj;
         if (str2 == null) {
            obj = null;
         } else {
            obj = HttpRequestFactory.gson.fromJson(str2, type);
         }

         return obj;
      }

      public static Object ignoreEntity(HttpEntity httpEntity) {
         return null;
      }

      public HttpRequestFactory.HttpRequestBuilder setAuthorization(String str) {
         this.httpRequestBase.setHeader("Authorization", str);
         return this;
      }

      public HttpRequestFactory.HttpRequestBuilder setBinaryBodyFromString(Function function, String str) {
         return this.setBinaryBody((byte[])function.apply(str));
      }

      public Object getJson(Type type) {
         String body = this.getBody();
         Object obj;
         if (body == null) {
            obj = null;
         } else {
            obj = HttpRequestFactory.gson.fromJson(body, type);
         }

         return obj;
      }

      public Object mapBody(Function function) {
         return function.apply(this.getBody());
      }

      public HttpRequestFactory.HttpRequestBuilder defaultCookieSpec() {
         String str = "default";
         this.requestConfigBuilder.setCookieSpec(str);
         return this;
      }

      public Object mapBytesWithArg(BiFunction biFunction, Object obj) {
         return biFunction.apply(this.getBytes(), obj);
      }

      public Object mapBodyThenParseJsonWithType(Function function, Type type) {
         String str = (String)function.apply(this.getBody());
         Object obj;
         if (str == null) {
            obj = null;
         } else {
            obj = HttpRequestFactory.gson.fromJson(str, type);
         }

         return obj;
      }

      public Stream getLines() {
         return Stream.of(this.getBody().split("\\r?\\n"));
      }

      public HttpRequestFactory.HttpRequestBuilder setUserAgent(String str) {
         this.httpRequestBase.setHeader("User-Agent", str);
         return this;
      }

      public HttpRequestFactory.HttpRequestBuilder acceptAll() {
         return this.setAccept("*/*");
      }

      public byte[] getBytes() {
         return (byte[])this.executeWithEntityMapper(HttpRequestFactory.HttpRequestBuilder::readEntityBytesDefault);
      }

      @SneakyThrows
      public Object executeWithEntityMapper(HttpRequestFactory.HttpEntityMapper httpEntityMapper) {
         try {
            Object obj;
            try (CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build()) {
               if (!this.keepAlive) {
                  this.httpRequestBase.setHeader("Connection", "close");
               }

               this.httpRequestBase.setConfig(this.requestConfigBuilder.build());
               CloseableHttpResponse closeableHttpResponse = closeableHttpClient.execute(this.httpRequestBase, this.httpClientContext);
               obj = httpEntityMapper.mapEntity(closeableHttpResponse.getEntity());
            }

            return obj;
         } catch (IOException ioException) {
            ioException.printStackTrace();
            return null;
         }
      }

      public String getBody() {
         return new String(this.getBytes(), Charset.forName(this.charset));
      }

      public HttpRequestFactory.HttpRequestBuilder setCharset(String str) {
         this.charset = str;
         return this;
      }

      public void executeAndDiscard() {
         this.executeWithEntityMapper(HttpRequestFactory.HttpRequestBuilder::ignoreEntity);
      }

      public static HttpEntity identityEntity(HttpEntity httpEntity) {
         return httpEntity;
      }

      @SneakyThrows
      public static byte[] readEntityBytesDefault(HttpEntity httpEntity) {
         try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            byte[] bs = new byte[4096];

            while (true) {
               int n = httpEntity.getContent().read(bs);
               if (n <= 0) {
                  return byteArrayOutputStream.toByteArray();
               }

               byteArrayOutputStream.write(bs, 0, n);
            }
         } catch (IOException ioException) {
            return null;
         }
      }

      public static InputStream getEntityStream(HttpEntity httpEntity) {
         try {
            return httpEntity.getContent();
         } catch (IOException ioException) {
            return null;
         }
      }

      public HttpRequestBuilder(HttpRequestFactory.HttpMethod httpMethod, String str) {
         Object obj;
         if (!httpMethod.equals(HttpRequestFactory.HttpMethod.GET)) {
            obj = new HttpPost(str);
         } else {
            obj = new HttpGet(str);
         }

         this.httpRequestBase = (HttpRequestBase)obj;
         this.defaultCookieSpec().httpClientContext.setCookieStore(this.cookieStore);
         this.setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/112.0.0.0 Safari/537.36");
      }

      public HttpRequestFactory.HttpRequestBuilder setFormBody(String str) {
         this.httpRequestBase.setHeader("Content-Type", ContentType.APPLICATION_FORM_URLENCODED.getMimeType());
         if (this.httpRequestBase instanceof HttpPost httpPost) {
            httpPost.setEntity(new StringEntity(str, ContentType.APPLICATION_FORM_URLENCODED.withCharset(this.charset)));
         }

         return this;
      }

      public HttpRequestFactory.HttpRequestBuilder setFormEntity(StringEntity stringEntity) {
         this.httpRequestBase.setHeader("Content-Type", ContentType.APPLICATION_FORM_URLENCODED.getMimeType());
         if (this.httpRequestBase instanceof HttpPost httpPost) {
            httpPost.setEntity(stringEntity);
         }

         return this;
      }

      public HttpEntity getEntity() {
         return (HttpEntity)this.executeWithEntityMapper(HttpRequestFactory.HttpRequestBuilder::identityEntity);
      }

      public HttpRequestFactory.HttpRequestBuilder setBearerToken(String str) {
         return this.setAuthorization("Bearer " + str);
      }

      public HttpRequestFactory.HttpRequestBuilder setJsonBody(String str) {
         this.httpRequestBase.setHeader("Content-Type", ContentType.APPLICATION_JSON.getMimeType());
         if (this.httpRequestBase instanceof HttpPost httpPost) {
            httpPost.setEntity(new StringEntity(str, ContentType.APPLICATION_JSON.withCharset(this.charset)));
         }

         return this;
      }

      public HttpRequestFactory.HttpRequestBuilder setCookie(String str) {
         this.httpRequestBase.setHeader("Cookie", str);
         return this;
      }

      public HttpRequestFactory.HttpRequestBuilder setBinaryBody(byte[] bs) {
         this.httpRequestBase.setHeader("Content-Type", ContentType.DEFAULT_BINARY.getMimeType());
         if (this.httpRequestBase instanceof HttpPost httpPost) {
            httpPost.setEntity(new ByteArrayEntity(bs));
         }

         return this;
      }
   }

   public interface HttpResponseMapper<T> {
      T mapResponse(HttpResponse httpResponse);
   }

   public interface HttpResultCallback<T> {
      Object getResult();
   }
}
