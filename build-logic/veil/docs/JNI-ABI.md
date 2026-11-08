# JNI 表核对

核对源：实际构建 JDK 的 `include/jni.h`，本次验证为 Zulu Java 25.0.2、Windows x86_64。生成器在 native 编译前执行 `JniAbi.verifyCurrentJdk()`，逐槽核对所使用的函数，并将完整解析结果写到 `build/veil/native/jni-layout.json`。核对失败会停止构建。

下标是**从整个 JNINativeInterface_ 表开头计算的零基槽号**，包含开头四个保留指针，不是从第一个函数开始计算，也不是字节偏移。

| 槽号 | 内容 |
| ---: | --- |
| 0–3 | reserved0、reserved1、reserved2、reserved3 |
| 4 | GetVersion |
| 6 | FindClass |
| 14 | ThrowNew |
| 23 | DeleteLocalRef |
| 94 | GetFieldID |
| 95 | GetObjectField（生成器不使用） |
| 96–101 | GetBoolean/Byte/Char/Short/Int/LongField |
| 104 | SetObjectField（生成器不使用） |
| 105–110 | SetBoolean/Byte/Char/Short/Int/LongField |
| 144 | GetStaticFieldID |
| 145 | GetStaticObjectField（生成器不使用） |
| 146–151 | GetStaticBoolean/Byte/Char/Short/Int/LongField |
| 154 | SetStaticObjectField（生成器不使用） |
| 155–160 | SetStaticBoolean/Byte/Char/Short/Int/LongField |
| 228 | ExceptionCheck |

例如 `GetIntField` 是第 100 槽，64 位进程的字节位置为 `100 × 8 = 800`，不能把 100 当成字节位置。Swift 用 `UnsafePointer<UnsafeRawPointer?>` 的下标运算，步长为指针大小。

C 接口中 `JNIEnv` 本身定义为函数表指针，native 入口收到的是 `JNIEnv*`。所以：

```text
native 参数 env
  └─ load 一次 → JNINativeInterface_ 函数表
                  └─ table[JNI.GetIntField] → 函数指针
```

Swift 的 `env.load(as: UnsafePointer<UnsafeRawPointer?>.self)` 对应这一次解引用。C++ 包装的 `JNIEnv_` 首字段也是 `functions`，ABI 前缀一致。

类型按头文件匹配：`jboolean=UInt8`、`jbyte=Int8`、`jchar=UInt16`、`jshort=Int16`、`jint=Int32`、`jlong=Int64`；JNI 对象/类/fieldID 均为指针。当前后端只允许 64 位 x86_64/arm64，实际验证平台为 Windows x86_64，不把 32 位 Windows 调用约定当成已支持。

Swift 生成源码现在引用 `JNI.GetIntField` 等命名常量，不再在字段访问处直接写裸下标。回归测试还故意向头文件表前插入一个槽，确认构建检查能够拒绝偏移后的表。

除头文件核对外，真实 Java→Swift→JNI 测试覆盖了六种整数类字段的实例/静态读写、NullPointerException、ArithmeticException 与 `-Xcheck:jni` 检查。没有仅靠“数字看起来正确”判断 ABI 成立。
