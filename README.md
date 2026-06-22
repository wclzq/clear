# 剪贴板查看器（ClipboardViewer）

一个极简的 Android 应用，只做两件事：**查看当前剪贴板内容** 和 **清空剪贴板**。

## 功能

- 打开 App 自动显示系统剪贴板的当前文本内容
- 显示字符数与行数统计
- 一键清空剪贴板（Android 9+ 使用官方 `clearPrimaryClip`，低版本用空内容覆盖）
- 一键复制当前内容回剪贴板
- 手动刷新
- 回到前台自动刷新（在其他 App 复制新内容后回来即可看到）

## 技术栈

- Kotlin
- Material 3 主题
- ViewBinding
- minSdk 26（Android 8.0），targetSdk 34
- 单 Activity，无任何网络/存储权限

## 如何构建 APK

### 方式一：GitHub Actions 自动构建（推荐！本机零安装）

把项目推到 GitHub 仓库，云端会自动编译出 APK 供你下载。**本机什么都不用装**。

**一次性准备：**

1. 注册/登录 [GitHub](https://github.com)。
2. 新建一个仓库（New repository），比如叫 `clipboard-viewer`，选 **Public**（Private 也行，但 Public 下载 artifact 更方便）。
3. 把本项目 `clipboard-viewer` 文件夹下的**所有内容**（包括隐藏的 `.github` 文件夹！）上传到这个仓库的根目录。
   - 最简单：用 GitHub 网页的 `Add file` → `Upload files` 拖进去。
   - 或用 Git 命令行：
     ```bash
     cd clipboard-viewer
     git init
     git add .
     git commit -m "init clipboard viewer"
     git branch -M main
     git remote add origin https://github.com/你的用户名/clipboard-viewer.git
     git push -u origin main
     ```
   - ⚠️ **务必确认 `.github/workflows/build.yml` 已经上传**，这是自动构建的配置。

**每次推代码都会自动触发构建：**

4. 推送完成后，进入仓库页面 → 点顶部 **`Actions`** 标签页。
5. 会看到一个名叫 `Build APK` 的 workflow 正在运行（黄圈=进行中，绿勾=成功，红叉=失败）。
6. 点进最新的那次运行 → 拉到页面最下方 **`Artifacts`** 区域 → 点击 `clipboard-viewer-apk` 下载。
7. 下载到的是一个 `.zip`，解压后里面就是 `app-debug.apk`，传到手机直接安装即可。

**手动触发（不想改代码也想重新构建）：**

进入 `Actions` → 左侧选 `Build APK` → 右上角 `Run workflow` 按钮 → 选 `main` 分支 → 点绿色按钮。

### 方式二：Android Studio（本机安装 IDE）

1. 安装 [Android Studio](https://developer.android.com/studio)（自带 Android SDK 与 Gradle）。
2. 启动 Android Studio → `File` → `Open` → 选择本项目的 `clipboard-viewer` 根目录。
3. 首次打开会自动下载 Gradle 发行版并生成 `gradle-wrapper.jar`，等待同步完成。
4. 点击顶部菜单 `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`。
5. 构建完成后点击通知栏 `locate` 即可找到 APK，默认路径：
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

### 方式三：命令行（需自行配置 Android SDK）

前置条件：已安装 JDK 17、Android SDK（设置环境变量 `ANDROID_HOME` 指向 SDK 根目录）。

```bash
# 1. 生成 Gradle Wrapper（首次需要系统已装 gradle，或用 Android Studio 生成一次）
gradle wrapper --gradle-version 8.5

# 2. 在项目根目录创建 local.properties，指明 SDK 路径
#    Windows 示例：
#    sdk.dir=C\:\\Users\\你的用户名\\AppData\\Local\\Android\\Sdk

# 3. 构建 Debug APK
./gradlew assembleDebug      # Windows 用 gradlew.bat
```

APK 输出：`app/build/outputs/apk/debug/app-debug.apk`

## 安装到手机

- 开启手机「USB 调试」后用 `adb install -r app/build/outputs/apk/debug/app-debug.apk`
- 或将 APK 传到手机点击安装（需允许「未知来源」）

## 项目结构

```
clipboard-viewer/
├── .github/workflows/build.yml   # GitHub Actions 自动构建配置（云端编译 APK）
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/clipboardviewer/MainActivity.kt
        └── res/
            ├── layout/activity_main.xml
            ├── drawable/                  # 内容背景 + 图标矢量
            ├── mipmap-anydpi-v26/         # 自适应图标
            └── values/                    # strings / colors / themes
```

## 说明

- 读取/清空剪贴板**不需要**任何运行时权限，Android 系统剪贴板 API 可直接调用。
- Android 10+ 对非系统应用后台读取剪贴板有限制，但本应用仅在前台（onResume）读取，符合规范。
- 本项目未开启代码混淆（release 也可直接安装）；如需上架可开启 `isMinifyEnabled` 并补充 keep 规则。
