# Southside ZKM release build

先用 Gradle 生成当前源码的 remapJar，再在项目根目录执行：

~~~powershell
.\gradlew.bat remapJar
python tool/obfuscate-southside.py
~~~

默认使用 Java 25、build/libs/southside-3.0.0.jar 和 max 档。工作文件放到 build/obfuscation 的独立批次目录，最终成品是 build/libs/southside-3.0.0-obfuscated-max.jar。每次运行都会生成不同的重命名表；原始 JAR 不会被覆盖。

## 强度

| 选项 | stable | strong | max（默认） |
| --- | --- | --- | --- |
| 控制流 | aggressive | aggressive | aggressive |
| 字符串 | enhanced | enhanced | enhanced |
| 整数 / long | aggressive / normal | aggressive / normal | aggressive / normal |
| 异常混淆 | none | heavy | heavy |
| 引用混淆 | 内部静态方法 | 内部方法和非 final 字段 | 内部方法和非 final 字段 |
| 内部多态方法族重命名 | 关闭 | 开启 | 开启 |
| 方法参数变化 | none | none | flowObfuscate |
| 参数列表隐藏 | none | none | normal |

max 在原 strong 的基础上，将解密参数沿调用链传递，随机化新增参数的位置和类型，并启用相应的控制流混淆；符合条件的方法还可把参数合并为 Object[]。这是实际字节码转换，命名字典也会根据输入类和成员数量生成。

Mixin 直接调用的内部方法也保留参数签名，避免 ZKM 在 Mixin 内生成密钥字段或静态初始化器；这些目标仍允许方法体混淆与兼容的重命名。脚本从字节码方法引用和继承关系推导保护范围，并继续严格检查每个 Mixin 的成员名称、签名、访问标志及数量。

Fabric 入口、Mixin 成员、JNI 原生方法和回调、事件监听器、Windows 输入接口、Java 序列化钩子、Record、外部覆盖方法及多态方法族保留所需签名。Record 字段和访问器保留与元数据一致的名称。泛型信息保留，以支持 Gson 等运行时反射。嵌套依赖 JAR 保留原样。

## 登录后云端加载档（cloud）

`python tool/obfuscate-southside.py --profile cloud --work-dir F:\SouthsideCloudBuild` 在 max 变换基础上生成两个产物：本地 `southside-3.0.0-obfuscated-cloud.jar` 和仅放服务端的 `cloud-runtime/<SHA-256>.bin`、同名 `.key`。两者必须来自同一批次，不能分别重新混淆；不要把云端实现包也放进客户端 mods。

登录在 Fabric preLaunch 阶段执行，下载完成后才开始加载 Minecraft。cloud档会把项目class存为ZIP目录条目，并用AES-256-GCM加密云端实现包；随机构建密钥通过登录后的签名清单获取。客户端通过现有原生登录会话请求签名清单和分块文件，校验新鲜随机数、签名、构建标识、大小及整个文件 SHA-256 后，交给 Fabric 的同一个游戏类加载器。实现包每次登录后下载到临时目录，正常 JVM 退出时删除。普通完整 JAR 没有云端描述文件，保留原有登录时机。

构建按登录依赖闭包、Mixin 类型声明和混淆后的实际依赖拆分。9 个登录前类仍重命名，原生鉴权保留；其方法体排除会注入远端类型的控制流、常量加密辅助、引用和参数形状变换。其余实现继续使用 max 的引用混淆和参数变换。报告分别统计所有项目类、Southside 自身类中含实际反射解析调用的比例，以及实际移入云端的比例；两种统计口径都必须至少 50%，否则停止发布。统计不包含未混淆的嵌套第三方依赖。

服务端新增 `SOUTHSIDE_CLOUD_DIRECTORY` 指向实现包目录。启动时核对文件名、SHA-256以及 `.bin/.key` 的GCM配对，旧 `.jar` 构建继续兼容，只给已完成新版签名登录的会话下发，保留多个构建供已发布版本使用。旧版登录及旧域名继续保留。生产配置和验证范围见 `docs/cloud-runtime.md`。

新格式构建需要Python `cryptography` 包；Java端无需新依赖。class目录条目依赖Java25/Fabric实际读取行为，请直接分发构建产物，不要先解压再压缩；普通解压器可能丢弃目录条目里的class内容。密钥文件仅放服务端，不能放进客户端或公共静态目录。

云端下发使未登录的本地包缺少实现，但代码进入用户控制的 JVM 后仍可能被提取；反射和云端加载不等于无法逆向。

## 参数

~~~powershell
python tool/obfuscate-southside.py --profile max
python tool/obfuscate-southside.py --profile strong
python tool/obfuscate-southside.py --input 'C:\path\client.jar' --project 'C:\Users\winme\Desktop\git\Southside-Reborn'
python tool/obfuscate-southside.py --zkm 'C:\path\ZKM.jar' --java-home 'C:\Program Files\Zulu\zulu-25'
python tool/obfuscate-southside.py --candidate-only
~~~

--output-dir 指定输出目录；--work-dir 指定批次目录的上级。--candidate-only 完成同样的变换与静态检查，但只保留批次候选，不替换发布产物。

检查包含 JAR 完整性、资源和嵌套依赖一致性、Fabric/Mixin 入口、多态方法及 Record 签名、JNI 导出重绑定，以及输入 JAR 的 SHA-256 未改变。报告还统计实际改变参数和隐藏为 Object[] 的方法数量，并逐一核对输出方法的参数签名。只有检查完成才原子替换输出 JAR。

配置、映射与报告以 southside-zkm-max 为前缀保存在输出目录，并复制到批次的 metadata。映射用于崩溃定位，不应随客户端分发。静态检查不能代替实际游戏启动、登录和进服验证；报告单独记录其验证范围。max 会增加调用、分配和控制流开销，具体帧率影响需要游戏内测量。

引用解析器的类加载修正以 ZKM 映射中的 Manufactured 标记为准，兼容最大档新增的密钥参数，使用调用方的类加载器并禁止解析时初始化目标类；不会按签名猜测并改写业务代码中的 Class.forName。

本脚本处理输入 JAR 中已有的 native DLL，并同步重绑 DLL 中的全部 JNI 导出（包含皮肤与授权续期接口）；不会自动调用 VMProtect，也不会自动把 tool/southside_auth.vmp.dll 替换进 JAR。

## ZKM 选项依据

- https://www.zelix.com/klassmaster/docs/obfuscateStatement.html
- https://www.zelix.com/klassmaster/docs/tutorials/methodParameterChangesTutorial.html
- https://www.zelix.com/klassmaster/docs/methodParameterChangesExcludeStatement.html
- https://www.zelix.com/klassmaster/docs/methodParameterObfuscationExcludeStatement.html


## Codexus source modules

Codexus now lives in `codexus/` as eight editable Gradle modules. The seven client modules are flattened into the release JAR before ZKM, so their classes participate in every existing obfuscation profile instead of being preserved as nested dependencies. The standalone Gateway is imported but excluded from the client.

The build generates a complete Codexus discovery index. Obfuscation rewrites this index and ServiceLoader descriptors, retains JSON/protocol field names and reflective/JNA method boundaries, and verifies public field order used by RPC decoding. Third-party dependency JARs remain unchanged. See `codexus/README.md` for module responsibilities and build commands.
