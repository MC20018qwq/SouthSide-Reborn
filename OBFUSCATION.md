# Southside / Java 25 / Swift 混淆构建

源码位于 `build-logic/veil`，配置入口 `gradle/veil.gradle`。`gradlew.bat build` 自动执行 Java 25 编译、Loom remapJar 和 obfuscateJar，发布产物为 `build/libs/southside-2.3.3-veil.jar`。

已启用 `javaVirtualize=true`：非热路径中符合条件的对象调用、字段、数组、浮点和异常处理方法进入 Java 解释器；数值方法优先交给 Swift VM。`@JavaVirtualize` 可以强制选择 Java VM。程序使用独立 native 加密分页，移除原 opcode 字典/原指令顺序，并加入融合指令和处理器拆组；native 池和 Swift 程序使用随机密钥/nonce 的 ChaCha20，剩余非热路径调用使用 invokedynamic、整数常量使用 native 支持的 ConstantDynamic。支持边界和成本详见 README，不能将变换数量等同于“强百倍”。

当前对 `dev`、`wtf`、`cc`、`meteordevelopment` 全部选中的顶层类启用 EXTREME、包路径重排、共享类拆分重组、Swift VM 和 native 字符串池。`keepClasses=[]`；public 成员同样改名；只按外部 override、Mixin、记录/注解等具体契约保留，并在 member-keeps.json 中列原因。枚举字段也改名，数据值保留。Mixin 配置在语义兼容时跨原包合并并保持顺序，Mixin 类名/refmap 同步改写。

渲染、GUI、颜色工具、Mixin 和 render/draw 回调通过 `hotPrefixes/hotMethodPatterns` 配置为性能入口，静态追踪到的调用链跳过自动 VM、区域合并和反射改写，仍参与成员/枚举改名、全部数字类型及字符串保护，并对适用方法重排基本块和编码 switch。冷方法先合并为共享执行区域，再使用业务整数表示与状态耦合的控制流/VM 变换。`ColorUtil.withAlphaInt/toArgb` 已移除 `@Native`，避免每次颜色运算跨 JNI。`ModuleManager.matchesName` 的 `@Reflective` 对非热点调用仍有效。所有工具配置注解在输出中移除。

native 字符串经 ConstantDynamic 首次解析后由 JVM 缓存，不在每次渲染读取时查表。`@Native` 类、运行库和 JNI 入口仍正常改名。性能策略及支持范围见 `build-logic/veil/README.md`。

包/类映射与控制流跳过说明位于 `build/veil/mapping.json`；VM、重组、字符串覆盖计数在 `build/veil/coverage.json`；生成 Swift 和 ABI 检查结果在 `build/veil/native/`。不要随发布 JAR 分发这些逆向映射和源码。

## 本机工具链

Swift 6.1.3 位于 F 盘，机器配置放在 Git 忽略的 `gradle/veil.local.properties`。新机器参考 `gradle/veil.local.properties.example`，也可设置 VEIL_SWIFTC / VEIL_SWIFT_RUNTIME / VEIL_SWIFT_SDK。本机可直接构建；需要显式初始化链接工具时：

```bat
call "F:\VisualStudio\18\BuildTools\VC\Auxiliary\Build\vcvars64.bat"
gradlew.bat build
```

发布 JAR 的 Veil native 目录仅含 Windows x86_64 `veil.dll` 和 `swiftCore.dll`；VC++ 运行库使用系统已安装版本，不再打包 VC DLL，也没有 `libraries.list`。Swift 6.1.3 Windows SDK 当前使用动态标准库，尚未实现单 DLL 静态链接。这不是 Linux/macOS 通用 native 包。客户端使用 Java 25，并加 `--enable-native-access=ALL-UNNAMED`。

## 验证

```bat
gradlew.bat -p build-logic/veil test validatePlugins
java -Xverify:all -Xcheck:jni --enable-native-access=ALL-UNNAMED tools/veil/VerifyColor.java build/libs/southside-2.3.3.jar build/libs/southside-2.3.3-veil.jar build/veil/mapping.json
```

首个命令要设置 VEIL_TEST_SWIFTC / VEIL_TEST_SWIFT_RUNTIME / VEIL_TEST_SWIFT_SDK 才运行真实 native 测试。第二个命令对真实项目做 4,000 次结果比较，不启动游戏。

nativeStrings 不调用 intern；同一产物内有缓存，但不保证与未处理依赖字面量的字符串身份一致。注解、JVMS 元数据和 native 加载器引导字符串仍需存在。Swift VM 当前支持整数子集；Java VM 支持普通对象调用、字段、数组、浮点、异常表，但仍有 NEW/monitor/indy 等限制。其余方法使用 Java 控制流与类重组。编译/差分测试不代表全部 Minecraft Mixin、渲染、登录或模块已完成实机验证。

独立 server 项目不在本次客户端混淆范围。按要求不继续修改 Config.validate()。
