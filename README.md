# 拾光倒数 · 原生安卓 App 源码（含真实桌面小组件）

这是一个完整的原生 Android（Kotlin + Material 3）项目，内置 **AppWidgetProvider 原生桌面小组件**，支持一键添加到安卓桌面并实时同步显示焦点倒数日。

## 方式一：不装软件，用 GitHub 云端一键打包下载 APK（推荐）
1. 在 GitHub 新建一个仓库，把本项目解压后的所有文件上传进去。
2. 点击仓库顶部的 **Actions** → 选择 **Build Android APK** → 点击 **Run workflow**。
3. 等待约 2～3 分钟编译完成后，在任务详情底部的 **Artifacts** 下载 `ShiGuangCountdown-debug-apk.zip`。
4. 解压得到 `app-debug.apk`，传到安卓手机点击安装即可。

## 方式二：用 Android Studio 本地打包 APK
1. 安装 [Android Studio](https://developer.android.com/studio)。
2. 选择 **Open** 打开解压后的 `ShiGuangCountdown-Android` 文件夹，等待 Gradle 同步完成。
3. 顶部菜单点击 **Build → Build Bundle(s) / APK(s) → Build APK(s)**。
4. 编译完成后在 `app/build/outputs/apk/debug/app-debug.apk` 获取安装包。

## 如何在手机上添加桌面卡片
- 安装并打开 App，点击右上角 **「添加桌面卡片」**（Android 8.0+ 支持系统弹窗一键添加到桌面）。
- 或在手机桌面空白处长按 → 选择 **「小组件 / 微件」** → 找到 **「拾光倒数卡片」** 拖到桌面。
- 在 App 列表中点击任意倒数日，选择 **「设为桌面卡片焦点」**，桌面小组件会立即切换。
