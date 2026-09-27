# TXT 电子书阅读器 (Android MVP)

一款轻量、专注纯文本阅读的原生安卓电子书阅读器。

## ✨ 核心特性（MVP 极简版）

1. **专注 TXT 文件阅读**：
   - 自动检测文件编码（严格支持 UTF-8、带 BOM UTF-8、UTF-16LE/BE，以及国内常见的 GBK/GB2312/GB18030），彻底告别乱码。
   - 段落智能解析与中文字符段首缩进排版。
2. **纯粹上下滑动阅读**：
   - 基于 Jetpack Compose `LazyColumn`，丝滑流畅的垂直连续滚动体验。
   - 自动记录阅读位置（段落索引与滚动偏移量），支持精准的断点续读。
3. **舒适明亮主题**：
   - 纸质护眼色板（米黄羊皮纸底色 `#FAF7EE`，深炭黑文本 `#2C2C2C`）。
   - 字号动态调节（A- / A+，13sp ~ 32sp 自由缩放）。
   - 底部滑块实时进度拖动跳转（0% ~ 100%）。
   - 轻触屏幕中央沉浸式呼出/隐藏顶部与底部控制栏。
4. **简洁书架管理**：
   - 基于系统 Storage Access Framework（SAF）安全导入本地 TXT 文件。
   - 实时展示书名、文件大小、阅读进度条和百分比。
   - 支持从书架中移除图书。

---

## 🛠 技术架构

- **语言**：Kotlin + Java
- **UI 框架**：Jetpack Compose (Material 3)
- **架构模式**：MVVM (ViewModel + StateFlow + Repository)
- **阅读核心**：
  - `CharsetDetector`：编码嗅探引擎
  - `TxtReaderEngine`：文本分段与排版引擎
  - `BookRepository`：线程安全的图书数据仓储

---

## 🧪 自动化测试

运行内置单元测试套件：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run_tests.ps1
```

测试覆盖：
- 编码自动探测（UTF-8, GBK, UTF-16LE/BE, BOM 剔除）
- 段落解析、空行处理与缩进规范
- 进度百分比与定位双向换算
- 书架增删改查与进度更新持久化
