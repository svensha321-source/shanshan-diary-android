# 珊珊日记开发说明

## 项目定位

这是一个离线优先的 Android 孕期日记应用。界面和用户文案以简体中文为主，整体视觉应保持温暖、柔和、浅粉色的现有风格。

## 技术栈

- Kotlin
- Jetpack Compose + Material 3
- Room
- Gradle Wrapper
- JDK 17
- minSdk 26 / targetSdk 35 / compileSdk 36

## 开发与验证

Windows 下在仓库根目录运行：

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

调试 APK 位于：

```text
app\build\outputs\apk\debug\app-debug.apk
```

提交功能变更前，至少运行与改动相关的单元测试；涉及数据库、备份、日期或提醒逻辑时，运行完整命令。

## 重要约束

- 用户文字、照片和数据库只保存在手机本地，不新增云端依赖。
- 不把真实用户数据、导出 ZIP、APK、模拟器截图或 `local.properties` 提交到 Git。
- 修改 Room 实体时必须同步数据库版本、迁移方案、备份导入导出模型和测试。
- 保持已有备份格式向后兼容；不得无提示丢弃旧版本字段。
- 补剂在创建日期之前不应出现在日历中。
- 同一补剂支持一天多次提醒，每次服用状态独立。
- 孕周首页图按 1～40 周自动变化；40 张最终 WebP 资源已随源码提交。
- 健康内容只能作为记录与一般科普，不能写成诊断或治疗建议。
- 删除、覆盖导入和其他不可逆操作必须有清晰确认。

## 代码导航

- `app/src/main/java/com/shanshan/diary/data/`：Room 实体、DAO、数据库与仓库
- `app/src/main/java/com/shanshan/diary/storage/`：照片和 ZIP 备份
- `app/src/main/java/com/shanshan/diary/reminder/`：补剂通知调度
- `app/src/main/java/com/shanshan/diary/ui/`：Compose 页面和状态管理
- `app/src/main/java/com/shanshan/diary/util/`：日期及孕周内容
- `app/src/test/`：单元测试
