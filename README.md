# 珊珊日记 Android

一款离线优先的孕期记录应用，使用 Kotlin、Jetpack Compose 与 Room 开发。

## 已实现功能

- 孕期资料设置与动态孕周、预产期计算
- 首页按孕 1～40 周自动切换胎宝宝插画，并提供逐周发育、妈妈变化和温馨提示
- 首页、日历、记录、宝宝四个主模块
- 日记、饮食、体重、心情、症状、产检及其他事件记录
- 饮食记录支持餐次、文字、相册选图和直接拍照
- 日记正文、标签以及最多 9 张本地照片
- 补剂支持每日多次服用、间隔显示、每次独立完成状态与系统通知
- 日历仅从补剂创建日期开始显示计划，并正确处理工作日/周末周期
- 全量 ZIP 导出，以及导入预览、合并、覆盖恢复
- 所有数据库和照片均保存在应用私有目录，不使用云端

## 构建

使用 Android Studio JBR / JDK 17：

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

APK 输出位置：

```text
app\build\outputs\apk\debug\app-debug.apk
```

## 在新电脑接手开发

1. 安装 Git、Android Studio 和 JDK 17（也可直接使用 Android Studio 自带的 JBR）。
2. 克隆仓库，并在 Android Studio 中打开仓库根目录。
3. 首次打开时等待 Gradle 同步；如提示缺少 SDK，请安装 Android SDK 36。
4. 在项目终端运行完整验证命令：

```powershell
git clone <仓库地址>
cd baby
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

安装 Codex 后，直接打开克隆下来的仓库即可继续开发。仓库根目录的 `AGENTS.md` 记录了架构、验证命令和必须保持的数据兼容规则。

Git 仓库只保存源码和应用资源，不包含手机中的日记、照片或数据库。若需要把现有数据交给另一台手机，请先在应用内导出 ZIP，再在目标手机中导入；不要把包含隐私的 ZIP 提交到仓库。

## 备份说明

在“宝宝 → 数据管理”中导出 ZIP。备份包含 `data.json` 和 `photos/`，导入时可选择：

- 合并：保留现有内容并追加备份数据
- 覆盖全部：清空当前应用数据后恢复备份

建议在卸载应用或更换手机前先手动导出备份。

## 孕周内容参考

逐周内容依据 ACOG《How Your Fetus Grows During Pregnancy》、Mayo Clinic《Fetal development》及 NHS
《Week-by-week guide to pregnancy》整理，仅用于健康记录和一般科普，不能替代医生诊断。
