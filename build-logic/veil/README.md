# Veil Fabric · Java 25 / Swift JNI

Gradle 混淆插件，使用 ASM 9.9 处理 Java 25 / Fabric / Mixin，使用 Swift 生成 native 数值状态机、共享字节码解释器和加密字符串池；没有 C/C++ 实现。

## Gradle 接入

要求 JDK 25、支持 Java 25 的 Gradle，以及项目原有版本对应的 Fabric Loom。在 `settings.gradle` 的 `pluginManagement` 内和外各加入 `includeBuild('../veil-fabric')`；前者解析插件，后者解析注解依赖。

```groovy
plugins { id 'dev.veil.fabric' } // 加入现有 plugins 块
java { toolchain { languageVersion = JavaLanguageVersion.of(25) } }
dependencies { compileOnly 'dev.veil:annotations:0.1.0' }
veil {
    includePrefixes = ['dev', 'wtf', 'cc', 'meteordevelopment'] // 改为实际需要处理的范围
    strength = 'EXTREME'
    seed = 918273645L
    relocatePackages = true
    reassemble = true
    mergeRegions = true
    renameMembers = true
    hotControlFlow = true
    virtualize = true
    javaVirtualize = true
    nativeStrings = true
    encodeStrings = false
    mergeMixinConfigs = true
    reflectionPrefixes = ['com.example.reflect']
    hotPrefixes = ['com.example.render']
    hotMethodPatterns = ['render*', 'draw*', 'onRender*']
    compileNative = true
    swiftCompiler = 'swiftc'
}
```

`gradlew build` 自动执行 `remapJar → obfuscateJar`。原 remapped JAR 保留，发布 `build/libs/<项目名>-veil.jar`。映射在 `build/veil/mapping.json`；实际覆盖率和 VM 跳过原因在 `coverage.json`；Swift 源码、编译日志、JNI 表核对结果在 `build/veil/native/`。这些调试资料不打进发布 JAR。

插件的 `relocatePackages/reassemble/virtualize/javaVirtualize/nativeStrings` 默认关闭，需像上面显式开启；Southside 的接入配置已经全部开启。可用 `:engine:run --args="config.json"` 单独处理 JAR。

## 注解

```java
@Obfuscate(Strength.EXTREME)
public class Logic {
    private int A = 7, B = 13;
    public int getA() { return A; }
    @Native public int compute(int x) { A = x; return A * 31 + B; }
    @Virtualize public static long mix(long x) { return (x * 31) ^ (x >>> 9); }
    @JavaVirtualize public static double length(String text) { return Math.sqrt(text.length()); }
}
@Reflective
public class Module {
    public static long call(int a, long b) { return a + b; }
}
```

* `@Native` 标在类/方法上，将普通 Java 方法转换为 Swift 实现；开启 `virtualize` 时走共享 Swift VM，否则走独立 Swift 状态机。**不会保留原类名或包名**。只有输入里已经存在 `native` 声明、绑定外部二进制的类才保留原 JNI 名称，并记录原因。
* `@Virtualize` 在开启 `virtualize` 后强制使用 Swift VM。类级应用于声明的普通方法；构造器与 clinit 保留 Java。显式要求遇到不支持的签名/指令会明确失败；自动选择会记入 `vmSkipped`。
* `@JavaVirtualize` 在开启 `javaVirtualize` 后强制使用 Java 解释器，支持对象调用、数组、浮点与异常表；不支持的指令明确失败。与 @Native/@Virtualize 同时出现时优先选择 Java VM。
* `@Obfuscate(STANDARD|STRONG|EXTREME)` 控制 Java 方法体强度；EXTREME 使用密集分块和补充边路由，并对类启用拆分重组及字段名置换。
* `@Reflective` 把处理范围内指向公开类公开方法的普通调用转成反射，也可用 `reflectionPrefixes` 指定模块。保留装箱、返回类型、虚调用和目标异常传播；不改构造器、invokespecial 或 indy 内的方法句柄。
* `@Keep` 保留类/成员名称，用于动态反射、外部 API 和序列化协议。不会禁用所有方法体变换。配置注解在变换完成后从发布 class 中移除。

## Java 变换

包路径重排到随机根和随机子包，类名随机化。保留原包成员关系以维持包访问权限和 nest 规则；Mixin 使用独立的随机子树。固定名称的类会固定其所在包。包相对资源同步复制到新路径。

`renameMembers=true`（默认）将 public/protected/package/private 成员统一纳入改名；按继承与接口家族协调方法名，联动普通调用、方法句柄、lambda SAM、显式反射调用和 native/VM 符号。枚举字段改名，保留 values/valueOf 及 name() 的数据语义。外部 override、记录/注解协议、Mixin shadow/accessor 等契约逐项保留，原因写入 `member-keeps.json`；无法解析的外部继承关系会明确记录。可静态确定的 Class.getField/getMethod 字符串同步更新，动态拼接反射仍需 @Keep。

对静态发现的 Gson.fromJson DTO 及 schemaClasses 明确指定的类型，重命名字段使用 SerializedName 保留数据键；OneConfig 配置子类的 JsonName 用于迁移键兼容。普通内部类不再批量写入原字段名注解。动态 JSON 模型须在 schemaClasses 中列出。这些注解中的键仍是明文元数据，不属于字符串隐藏承诺。旧的仅私有成员模式可以通过 renameMembers=false 选择，字段名置换只存在于该兼容模式。

`reassemble=true` 把多个原类的方法体混合进同包最多五个共享分片类；成员访问通过原宿主访问器执行。无注解的私有原方法被移除，所有直接调用/句柄跟随新位置；公开或注解方法保留薄桥。迁移保留类初始化触发和实例空指针语义。构造器、同步方法、NEW、indy/condy 依赖、caller-sensitive lookup 和无法确定的父类访问不迁移，避免破坏 JVM 语义。

`mergeRegions=true`（默认，随 reassemble 启用）先将同一类中调用形状兼容的冷方法合并为共享执行区域；原入口保留参数封送，区域内部包含多个原方法的实际指令，再进入 VM/重组/控制流。同步方法和显式 Native/Virtualize/JavaVirtualize 指令边界不自动合并。

全局控制流将适合的真实指令细分、重排；整数局部变量以随执行变化的表示保存，状态转换使用当前存储值更新表示，并重新编码跨块整数。分派状态与该表示耦合。引用栈仍用原始精确类型保存/恢复。没有把固定入口路由链计入本方案。异常方法保留原异常区域，使用补充边路由。NEW、monitor 和超过方法体积预算的区域仍有边界；跳过原因在 mapping 的 notes 中。此变换仍可能被数据流分析简化，不能从生成块数推出安全倍数。

仅需重算的栈帧会重新计算；其他方法保留并重映射原帧。Fabric entrypoints、languageAdapters、access widener、ServiceLoader、Manifest 类名同步更新。输入签名被移除。嵌套依赖 JAR 不递归混淆；多版本 JAR 与 JPMS module-info 明确拒绝。

## 渲染热路径

可用 `hotPrefixes=['com.example.render']` 指定包/类，`hotMethodPatterns=['render*','draw*','onRender*']` 指定方法名（支持 `*`），也可给类/方法加 `@HotPath`。工具从这些入口静态追踪内部调用、可见的虚方法实现和 lambda 句柄，已识别调用链不自动进入 VM 或方法区域合并；hotControlFlow=true 时对适合的方法重排真实基本块并编码 switch 键；内部普通调用和字段读取使用首次链接的 ConstantCallSite，目标符号存入 native 池。所有数字类型和字符串仍经 native-backed ConstantDynamic 隐藏，成员正常改名。含异常表等不适合布局重排的方法保持原异常区域。

这是一套性能配置规则，不是运行采样得出的热点。反射/事件总线等动态目标可能无法静态识别，可以继续补充入口；明确的 `@Native/@Virtualize` 仍优先，冲突数量写进 `hotNativeOverrides`。`coverage.json` 提供 `hotRoots`、`hotMethods` 与原方法列表供审查。

native 字符串 LDC 现在通过 ConstantDynamic 引导函数解析，JVM 缓存解析结果；首次读取之后不再每次查 ConcurrentHashMap 或进入 JNI。首次解析/类初始化成本仍存在。Southside 对渲染、GUI、颜色和渲染回调启用此规则，并移除两个高频颜色工具方法的 `@Native`。

## Java 虚拟机实现

`javaVirtualize=true` 启用 Java 层解释器，处理非热路径中未交给 Swift 数值 VM、但符合 Java VM 支持范围的方法。`@JavaVirtualize` 可强制选择 Java VM，优先于自动 Swift 选择；要求开关开启，遇到不支持的指令直接报错。每个构建生成与解释器匹配的随机指令编号和记录列布局；不再序列化原 JVM opcode 对照表或原指令顺序。可融合整数局部计算、浮点倍率和对象字段访问等指令序列；融合不会越过跳转入口或异常区域边界。程序与字符串池分离，Swift 按独立加密页提供二进制程序。Java 按每次调用的两个页面缓存执行，长期缓存只保留元数据与句柄，不保存完整解码程序。解释器处理器分组到多个运行库类，适用的处理器也进行控制流变换。

Java VM 支持对象/原始类型参数返回、普通方法调用、成员字段、数组、整数与浮点运算、switch、try/catch/finally 和同步方法边界。NEW/构造调用、显式 monitor、invokedynamic、签名多态调用和已识别的 caller-sensitive API 不转换。解释器调用目标保留入口，避免重组删除目标。运行时使用调用类的 Lookup 解析 MethodHandle，并按程序缓存；目标异常直接传播，按原异常表顺序匹配。

剩余非热路径中的本地普通调用使用首次解析的 invokedynamic，目标符号存入 native 池；用于状态分发的整数通过 ConstantDynamic/native 池首次解析后缓存。热路径不添加 VM/反射调用，但数字常量和基本块布局可变。数字覆盖 int/long/float/double、ConstantValue 与 IINC；浮点常量按原始位模式存储。

## Swift 虚拟机实现

这是真实的共享字节码解释器：Java 原指令转换成 VM 程序，opcode 随 seed 随机化，每个操作有多个随机编码，每条虚拟指令六个字，物理顺序打散、显式记录跳转位置。程序使用每方法独立 ChaCha20 密钥和 nonce，每次仅解码当前 64 字节块。Java 方法只保留参数封送和 native 调用。Swift 的生成函数/数据符号、模块名及 Java 运行库类/静态入口名随机化，JNI 导出同步重写，使用 `-O -whole-module-optimization` 编译。

native 字符串和独立 Java VM 页面使用 ChaCha20，每条/每页数据有独立 nonce；密钥由系统随机源生成，不再只由 seed 推导。因此 native 二进制不再可重现。客户端必须携带解码信息，分片密钥不是安全保密边界；解释器和程序仍可被有执行能力的分析者提取。没有依据承诺“强百倍”或不可反编译。RFC 8439 向量及真实 JNI 行为测试检查编码正确性。

目前 VM 覆盖最多四个 boolean/byte/char/short/int/long 参数和整数/void 返回，支持实例方法、整数类字段 JNI 读写、循环、switch、栈置换、环绕运算、移位、窄化、除零和空 receiver 异常。尚不支持任意对象参数、浮点签名、任意方法调用、数组或异常处理表；不能称为完整 Java VM。其余方法继续参与 Java 控制流和类重组。JVM/Mixin 调用边界仍有必要元数据，不承诺不可逆向。

## Native 字符串

`nativeStrings=true` 将选中类的普通字符串 LDC、String ConstantValue 字段、concat/record 的 bootstrap 字符串及嵌套 ConstantDynamic 字符串迁入 Swift 加密 UTF-16 池。bootstrap 由运行库恢复原参数后调用原引导方法；保留 NUL、代理对和孤立 surrogate 的码元值。

`NativeBridge.text` 按 token 缓存，**不调用 intern**。同一产物中的同值常量共享缓存对象，但不保证与未处理依赖/JVM 字面量的 `==`、IdentityHashMap 或字符串锁身份一致。使用字符串身份作为逻辑的项目需要先调整代码或关闭 `nativeStrings`；`encodeStrings` 同样不承诺身份兼容。

JVM 必需的类/方法/字段元数据、注解值、Mixin 配置、资源以及 native 加载器自身的引导字符串不可能直接换成 native 调用，仍可能明文存在。`coverage.json` 分别列出剩余 LDC、常量字段、bootstrap 字符串和注解字符串；不把“业务字符串池移入 native”说成“JAR 没有任何明文”。

## Mixin

读取 Fabric 声明中的字符串/带 environment 的配置。Mixin 类名、package、列表、refmap 各命名空间、注解目标描述符同步改写。随机布局把所有可迁移 Mixin 放到专用子树，因此原本不同包的兼容配置也能合并。

只合并相邻、加载条件与选项相同、同一个列表分类的配置，保持类顺序。不同优先级/环境、多分类、带 plugin 或冲突 refmap 继续分组。原配置也更新并保留，Fabric 声明指向合并结果。`@Shadow`、`@Overwrite`、隐式 `@Accessor/@Invoker` 名称保留；普通私有方法和适用方法体参与混淆。Mixin 方法不迁移到普通分片，也不转为 native。

## Windows 工具链与验证

Swift 官方支持 Windows；需要 Swift、Windows SDK 和 MSVC 链接工具，不需要 C++ 实现混淆器。便携环境示例：

```groovy
veil {
    swiftCompiler = 'F:/CodexToolchains/swift-6.1.3/toolchain/LocalApp/Programs/Swift/Toolchains/6.1.3+Asserts/usr/bin/swiftc.exe'
    swiftRuntimeDirectory = 'F:/CodexToolchains/swift-6.1.3/toolchain'
    swiftArguments = ['-sdk', 'F:/CodexToolchains/swift-6.1.3/toolchain/LocalApp/Programs/Swift/Platforms/6.1.3/Windows.platform/Developer/SDKs/Windows.sdk']
}
```

构建核对 JDK 25 的 `jni.h`，JNI 表从 reserved0..3 开始计数；详见 `docs/JNI-ABI.md`。Windows 下只打包业务 `veil.dll` 和实际需要的 Swift 运行库；VC++ 运行库使用系统已安装版本，不复制 VCRUNTIME/MSVCP 等 DLL。依赖顺序直接生成进经过改名的 Java 加载代码，不再生成或读取 `libraries.list`。缓存使用进程文件锁：活跃进程保持 DLL 目录，后续运行回收失效会话，不依赖 Windows 对已加载 DLL 无效的 deleteOnExit。

当前 Swift 6.1.3 Windows SDK 使用动态标准库，生成的 Swift 数组、字符串和内存管理依赖 `swiftCore.dll`，所以 Veil native 目录仍是两个 DLL。此 SDK 的 `-static-stdlib` 实测无法加载静态标准库；没有把两个库打包成一个容器后声称完成了单 DLL 静态链接。

执行 `gradlew test validatePlugins`。设置 `VEIL_TEST_SWIFTC`、`VEIL_TEST_SWIFT_RUNTIME`、`VEIL_TEST_SWIFT_SDK` 后测试会真实编译 Swift，并以 `-Xverify:all -Xcheck:jni` 及移除 Swift PATH 的独立 JVM 验证行为。未设置 compiler 时 native 测试明确显示 skipped。

当前实测平台为 Windows x86_64。游戏用 Java 25，并建议加 `--enable-native-access=ALL-UNNAMED`。编译、字节码检查与独立 JVM 差分测试不等同于 Minecraft 启动和 Mixin 应用验证。

## 解混淆验收边界

旧版 artifact-only 解析器能恢复全部 Java VM 程序。新版必须同时接受旧解析器和适配后的原生分页提取测试；旧格式解析失败不能算安全证明。拥有同进程执行/反射能力仍可调用分页和字符串入口，opcode/列布局缺少对照表会增加语义分析步骤，但不是不可恢复的边界。发布报告应分别列出数据提取、规范指令恢复、基本块、公开成员改名和性能测试，不以失败的解析器代替抗逆向结论。
