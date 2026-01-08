# PDF报告中文支持说明

## 一、为什么需要添加中文字体？

Apache PDFBox的**标准14字体**（Helvetica、Times-Roman等）**不支持中文字符**。如果直接使用标准字体输出中文，会出现以下问题：
- 中文显示为空白或方框
- 字符编码错误
- PDF文件损坏

**解决方案：** 使用`PDType0Font`加载TTF（TrueType Font）字体文件，TTF字体支持Unicode字符集，可以正确显示中文。

---

## 二、如何添加中文字体？

### 2.1 获取中文字体文件

**方式一：使用Windows系统字体（推荐）**

Windows系统自带中文字体，可以直接使用：

1. **SimSun（宋体）** - 路径：`C:\Windows\Fonts\simsun.ttc`
2. **SimHei（黑体）** - 路径：`C:\Windows\Fonts\simhei.ttf`
3. **Microsoft YaHei（微软雅黑）** - 路径：`C:\Windows\Fonts\msyh.ttc`
4. **KaiTi（楷体）** - 路径：`C:\Windows\Fonts\simkai.ttf`

**方式二：下载开源中文字体**

1. **思源黑体（Source Han Sans）** - Google和Adobe联合开发
   - 下载地址：https://github.com/adobe-fonts/source-han-sans
   - 支持简体中文、繁体中文、日文、韩文

2. **思源宋体（Source Han Serif）**
   - 下载地址：https://github.com/adobe-fonts/source-han-serif

3. **文泉驿字体**
   - 下载地址：http://wenq.org/wqy2/

**方式三：使用商业字体（需授权）**

- 方正字体
- 华文字体
- 汉仪字体

---

### 2.2 将字体文件添加到项目

**步骤1：创建fonts目录**

在`backend/compliance-service/src/main/resources/`目录下创建`fonts`文件夹：

```
backend/compliance-service/src/main/resources/
├── application.yml
└── fonts/
    ├── simsun.ttc          # 宋体（从Windows复制）
    ├── simhei.ttf          # 黑体（从Windows复制）
    └── msyh.ttc            # 微软雅黑（从Windows复制）
```

**步骤2：复制字体文件**

**Windows系统：**
```bash
# 复制宋体
copy C:\Windows\Fonts\simsun.ttc backend\compliance-service\src\main\resources\fonts\

# 复制黑体
copy C:\Windows\Fonts\simhei.ttf backend\compliance-service\src\main\resources\fonts\

# 复制微软雅黑
copy C:\Windows\Fonts\msyh.ttc backend\compliance-service\src\main\resources\fonts\
```

**Linux系统：**
```bash
# 通常字体在 /usr/share/fonts/ 目录下
# 或者从Windows系统复制字体文件
```

**步骤3：验证字体文件**

确保字体文件已正确添加到项目中：
- 文件大小应该>1MB（中文字体通常较大）
- 文件扩展名为`.ttf`或`.ttc`

---

## 三、修改代码以支持中文

### 3.1 修改ReportService.java

需要做以下修改：

1. **导入PDType0Font类**
2. **添加字体加载方法**
3. **替换标准字体为中文TTF字体**

**关键代码修改：**

```java
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.springframework.core.io.ClassPathResource;
import java.io.InputStream;

// 在类中添加字体加载方法
private PDType0Font loadChineseFont(PDDocument document, String fontPath) throws IOException {
    ClassPathResource resource = new ClassPathResource(fontPath);
    try (InputStream fontStream = resource.getInputStream()) {
        return PDType0Font.load(document, fontStream);
    }
}

// 在generatePdfReport方法中使用
PDType0Font titleFont = loadChineseFont(document, "fonts/simhei.ttf");  // 黑体-标题
PDType0Font bodyFont = loadChineseFont(document, "fonts/simsun.ttc");  // 宋体-正文
```

---

## 四、字体选择建议

### 4.1 不同场景的字体选择

| 场景 | 推荐字体 | 特点 |
|------|---------|------|
| **标题/强调** | SimHei（黑体） | 粗体、醒目、适合标题 |
| **正文内容** | SimSun（宋体） | 清晰易读、传统正式 |
| **现代风格** | Microsoft YaHei（微软雅黑） | 现代、优雅、适合屏幕显示 |
| **手写风格** | KaiTi（楷体） | 传统、优雅、适合特殊场合 |

### 4.2 字体文件大小对比

| 字体 | 文件大小 | 字符集支持 |
|------|---------|-----------|
| SimSun.ttc | ~10MB | 简体中文、繁体中文 |
| SimHei.ttf | ~9MB | 简体中文、繁体中文 |
| msyh.ttc | ~15MB | 简体中文、繁体中文、英文 |
| Source Han Sans | ~20MB+ | 中日韩统一字符集 |

**建议：** 如果对文件大小敏感，优先使用SimSun或SimHei。

---

## 五、完整实现示例

### 5.1 修改后的ReportService.java关键部分

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    // 字体路径常量
    private static final String FONT_SIMSUN = "fonts/simsun.ttc";      // 宋体
    private static final String FONT_SIMHEI = "fonts/simhei.ttf";      // 黑体
    private static final String FONT_YAHEI = "fonts/msyh.ttc";         // 微软雅黑

    /**
     * 加载中文字体
     */
    private PDType0Font loadChineseFont(PDDocument document, String fontPath) throws IOException {
        try {
            ClassPathResource resource = new ClassPathResource(fontPath);
            try (InputStream fontStream = resource.getInputStream()) {
                return PDType0Font.load(document, fontStream);
            }
        } catch (Exception e) {
            log.warn("加载中文字体失败: {}, 使用默认字体", fontPath, e);
            // 降级到标准字体
            return null;
        }
    }

    /**
     * 获取字体（支持中文）
     */
    private PDType0Font getTitleFont(PDDocument document) throws IOException {
        PDType0Font font = loadChineseFont(document, FONT_SIMHEI);
        return font != null ? font : 
            PDType0Font.load(document, new ClassPathResource("fonts/simhei.ttf").getInputStream());
    }

    private PDType0Font getBodyFont(PDDocument document) throws IOException {
        PDType0Font font = loadChineseFont(document, FONT_SIMSUN);
        return font != null ? font : 
            PDType0Font.load(document, new ClassPathResource("fonts/simsun.ttc").getInputStream());
    }

    public byte[] generatePdfReport(ComplianceCheckResult result, ReportOptions options) throws IOException {
        try (PDDocument document = new PDDocument()) {
            // 加载中文字体
            PDType0Font titleFont = getTitleFont(document);   // 黑体-标题
            PDType0Font bodyFont = getBodyFont(document);     // 宋体-正文
            
            // ... 其余代码保持不变，但使用PDType0Font替代PDType1Font
        }
    }
}
```

### 5.2 修改文本输出方法

使用`PDType0Font`时，文本输出方法保持不变：

```java
contentStream.beginText();
contentStream.setFont(titleFont, TITLE_FONT_SIZE);
contentStream.newLineAtOffset(MARGIN, yPosition);
contentStream.showText("合规检查报告");  // 现在可以正确显示中文
contentStream.endText();
```

---

## 六、注意事项

### 6.1 字体文件大小

- **问题：** 中文字体文件通常较大（5-20MB），会增加JAR包大小
- **解决：** 
  - 只包含必要的字体文件
  - 考虑使用外部字体文件（通过配置文件指定路径）
  - 使用字体子集（仅包含常用字符）

### 6.2 字体授权

- **Windows系统字体：** 通常只能在Windows系统上使用，不能随意分发
- **开源字体：** 思源字体、文泉驿字体可以自由使用和分发
- **商业字体：** 需要购买授权才能使用

**建议：** 生产环境使用开源字体（如思源黑体），避免授权问题。

### 6.3 字体加载性能

- **首次加载：** 字体文件较大，首次加载可能较慢（<1秒）
- **缓存优化：** 可以考虑缓存字体对象，避免重复加载

### 6.4 字体文件格式

- **TTF（.ttf）：** TrueType Font，单文件
- **TTC（.ttc）：** TrueType Collection，包含多个字体的集合文件
- **PDFBox支持：** 两种格式都支持，但TTC需要指定字体索引

**TTC文件加载示例：**
```java
// TTC文件包含多个字体，需要指定索引（通常0是常规字体，1是粗体）
PDType0Font font = PDType0Font.load(document, fontStream, 0);
```

---

## 七、测试验证

### 7.1 测试步骤

1. **添加字体文件到项目**
2. **修改代码加载字体**
3. **生成包含中文的PDF报告**
4. **验证中文显示是否正确**

### 7.2 测试用例

```java
// 测试中文显示
contentStream.showText("合规检查报告");
contentStream.showText("检查结果：高风险");
contentStream.showText("问题描述：未按照规定使用经批准或者备案的保险条款费率");
```

### 7.3 常见问题排查

**问题1：中文显示为空白**
- 检查字体文件路径是否正确
- 确认字体文件已添加到resources/fonts目录
- 检查字体文件是否损坏

**问题2：编译后找不到字体文件**
- 确保字体文件在`src/main/resources/fonts/`目录
- 检查Maven/Gradle是否正确打包资源文件
- 验证JAR包中是否包含字体文件

**问题3：字体加载异常**
- 检查字体文件格式（必须是TTF或TTC）
- 确认文件权限（可读）
- 查看日志中的具体错误信息

---

## 八、最佳实践

### 8.1 字体管理

1. **统一字体配置：** 在配置文件中定义字体路径
2. **字体缓存：** 避免重复加载字体文件
3. **降级策略：** 字体加载失败时使用备用字体

### 8.2 性能优化

1. **字体预加载：** 应用启动时预加载常用字体
2. **字体子集：** 仅包含需要的字符，减小文件大小
3. **异步加载：** 大字体文件异步加载

### 8.3 代码示例：字体管理器

```java
@Component
@Slf4j
public class FontManager {
    
    private final Map<String, byte[]> fontCache = new ConcurrentHashMap<>();
    
    public PDType0Font loadFont(PDDocument document, String fontName) throws IOException {
        String fontPath = "fonts/" + fontName;
        
        // 从缓存加载
        byte[] fontData = fontCache.get(fontName);
        if (fontData == null) {
            ClassPathResource resource = new ClassPathResource(fontPath);
            fontData = resource.getInputStream().readAllBytes();
            fontCache.put(fontName, fontData);
        }
        
        return PDType0Font.load(document, new ByteArrayInputStream(fontData));
    }
}
```

---

## 九、总结

1. **必须使用TTF/TTC字体文件**才能支持中文
2. **字体文件放在`resources/fonts/`目录**
3. **使用`PDType0Font.load()`加载字体**
4. **注意字体授权和文件大小**
5. **建议使用开源字体**（如思源黑体）避免授权问题

按照以上步骤，即可实现PDF报告的中文支持。


