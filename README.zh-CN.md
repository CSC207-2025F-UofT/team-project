# Lo-Fi Companion

[English（含完整用例规格）](README.md) | [中文](README.zh-CN.md)

CSC207 小组：Baoer Yuan、Yizhen He、Junwei Xu、Zhe Qian。Lo-Fi Companion 是单用户 Java Swing 学习房间：共享窗口已有专注计时、专注历史、Luna、本地 WAV 音乐和天气场景。待办已接入主窗口的 Tasks 按钮，可本地保存和跨重启恢复。

## 用户故事与分工

| 领域 / 负责人 | 用户故事 | 当前状态 |
| --- | --- | --- |
| 任务管理 / Baoer Yuan | 作为一名学生，我希望管理待办列表，以便规划工作并看到完成情况。 | 可新增、修改、删除、标记/取消完成；可在共享窗口使用；独立入口 `app.TaskDemo` 使用另一个存档。 |
| 专注计时 / Baoer Yuan | 作为一名学生，我希望计时并查看完成的专注记录，以便追踪学习时间。 | 可设时长、开始、暂停、继续、重置；按实际经过的时间计时；完成记录会保存及恢复，保存失败可重试，计时与任务不绑定。 |
| 静态陪伴 / Yizhen He | 作为一名学生，我希望与 Luna 互动并看到专注带来的陪伴进度，以便在学习中获得鼓励。 | 可保存本地显示名、互动、解锁台词；成功保存的专注会通知 Luna；未发放的有效奖励支持重试与重启恢复，旧记录不会补发，已处理 ID 不重复加分。 |
| 个性化学习房间（S） / Yizhen He（与团队共同集成） | 作为一名学生，我希望在统一且个性化的学习房间中使用所有学习功能，以便不必在独立界面之间切换，更专注于学习。 | 首次设置本地显示名及城市（也可稍后设置），通过 Settings 修改；共享场景整合已有学习功能。用例：S1、S2。 |
| 本地 WAV / Junwei Xu | 作为一名学生，我希望在一个歌单里选内置或本地曲目，以便学习时播放音乐。 | 可选曲、导入、播放、暂停、继续、切歌、调音量；原子保存导入路径和选中曲目。保存警告与播放状态分别显示；没有音频设备时其它功能仍能打开。 |
| 天气场景 / Zhe Qian | 作为一名学生，我希望查看所选城市的当前天气并看到对应房间背景，以便让学习场景和当地天气呼应。 | 可搜索并确认城市，显示天气和温度，切换背景；重开会重新查询已保存的城市。 |

[MVP 用例：T1、F1–F2、L1–L3、S1–S2、M1–M2、W1–W2](README.md#mvp-use-cases)按课堂模板列出角色、前置条件、触发、正常流程、扩展路径、结果和负责人。[逐用例 CA 映射与项目审查](docs/csc207-review.md)。

Yizhen He 的贡献包括 Luna 陪伴模块、共享学习房间 GUI 设计与实现、首次设置和个性化界面、已有模块的应用层集成、专注计时与 Luna 奖励接线，以及房间美术和天气场景 UI 集成。任务管理、专注计时核心逻辑、音乐播放和天气 API 仍由各自原负责人负责；后续集成和改进由团队共同完成。

## 个性化学习房间 MVP 用例

### S1 — 个性化学习房间（Yizhen He）

- **主要参与者：** 学生。
- **前置条件：** 共享应用正在启动，或学习房间已经打开。
- **触发：** 缺少偏好设置时出现欢迎设置页，或学生打开 Settings。
- **主要成功流程：**
  1. 在欢迎设置页输入本地显示名。
  2. 搜索城市，并根据城市、地区和国家选择结果。
  3. 名字和所选城市保存成功后进入学习房间。
  4. 之后启动时恢复已保存的偏好；需要更改时使用 Settings。
- **扩展：** 1a. 空白名字会被拒绝并显示提示。2a. 选择稍后设置城市会保存名字并继续，不清空已有城市。2b. 搜索或天气查询失败时显示提示，可重试或稍后设置城市，并使用默认房间。3a. 保存失败时显示错误并保留设置页；名字与城市分别保存，因此名字可能已保存成功。
- **成功结果：** 房间使用已保存的显示名，以及已选城市（如有）；重新打开后仍可恢复偏好。

### S2 — 使用整合的学习空间（Yizhen He，与团队共同集成）

- **主要参与者：** 学生。
- **前置条件：** 共享学习房间已打开。
- **触发：** 学生使用学习房间中的控件。
- **主要成功流程：**
  1. 打开 Tasks，或使用圆形专注计时器及其历史记录。
  2. 学习时与 Luna 互动，并使用紧凑音乐条。
  3. 天气可用时，查看反映所选城市天气的房间场景。
  4. 完成专注后，成功保存的有效场次会让 Luna 显示进度和鼓励。
- **扩展：** 3a. 未设置城市、天气未知或查询失败时显示状态和默认场景。4a. 专注记录或奖励保存失败时显示提示，可重试；重复场次 ID 不会再次加分。各功能细节见 T1、F1–F2、L1–L3、M1–M2 和 W1–W2。
- **成功结果：** 学生可在同一学习房间中使用可用功能，并从 Luna 看到符合条件的专注进度。

## 天气怎么用

1. 打开 **Settings**，输入城市名，按 Enter 或 **Find City**。
2. 按城市、地区和国家选中结果，点击 **Use City**。当前天气查询和城市保存都成功后，才显示新天气、背景并记住城市。
3. 下次打开会读取已保存的城市和坐标并重新查询，不展示上次缓存的天气。无保存值、找不到城市、服务失败或保存失败时使用默认房间；已有保存值不会因为失败而被覆盖。候选尚未确认时，房间和保存值不变。
4. 晴、多云（含雾）、雨（含雷暴）、雪有静态背景；未知天气代码显示文字并用默认房间。天气文字不依赖用户辨认颜色。

API：真实调用 [Open-Meteo 城市搜索](https://open-meteo.com/en/docs/geocoding-api) 和 [当前天气](https://open-meteo.com/en/docs)，非商用免费接口不需要 Key。两项实际调用和重启验证见[运行证据](docs/csc207-review.md#d-verification)。本程序将天气代码分组并将温度四舍五入显示；使用 [Open-Meteo 天气数据](https://open-meteo.com/)（[许可证](https://open-meteo.com/en/licence)）和 [GeoNames 地名数据](https://www.geonames.org/)。

## 领域实体与本地文件

- `Task`：`id`、`title`、`completed`；`setTitle(String)` 拒绝空标题，`setCompleted(boolean)` 更新完成状态。
- `FocusSession`：`id`、`durationSeconds`、`completedAt`；`getId()`、`getDurationSeconds()`、`getCompletedAt()` 用于保存和显示已完成场次。
- `Companion`：`userName`、`progress` 和 `processedIds`；`withUserName(String)` 和 `completed(String)` 产生新快照，对重复 ID 不加分。
- `WeatherCity` 保存名字、地区、国家、经纬度并验证其范围；`WeatherReading` 保存独立于服务商代码的天气类别和有限的摄氏度数值。[完整实体表](README.md#domain-entities)。

| 内容 | 共享窗口默认保存位置 |
| --- | --- |
| 待办（标题、ID、完成状态） | `~/.lofi-companion/tasks.json` |
| 专注历史 | `~/.lofi-companion/focus_sessions.txt` |
| Luna 显示名、进度、已奖励 ID | `~/.lofi-companion/companion.properties` |
| WAV 导入路径和当前选择 | `~/.lofi-playlist.txt` |
| 已选城市及坐标（不缓存天气） | `~/.lofi-companion/weather-city.properties` |

## 运行与范围

首次使用时，输入自己的显示名称，搜索并选中城市后点击 **Enter study room** 保存；网络不可用时可点击 **Set city later** 保存名字并进入，已有城市不会被清空。之后可在 Settings 修改名字和城市。重开时恢复已保存的信息并异步获取当前天气，查询失败时显示提示并使用多云背景。点击 Luna 或用键盘聚焦后按空格可互动。

房间背景和 Luna 图片由团队提供并使用 AI 辅助生成，窗外城市图案仅作装饰，不代表所选城市的真实地标。[素材说明](docs/art-assets.md)。

macOS/Linux 使用 Java 11 启动共享窗口：

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 11)
sh ./mvnw -B -ntp package -DskipTests dependency:build-classpath -DincludeScope=runtime -Dmdep.outputFile=target/runtime-classpath.txt
"$JAVA_HOME/bin/java" -cp "target/classes:$(cat target/runtime-classpath.txt)" app.LoFiCompanionApp
```


- 工程代码和测试使用 Java 11。Windows 运行 `.\mvnw.cmd -B -ntp -Djava.awt.headless=true verify checkstyle:check`，macOS/Linux 运行 `sh ./mvnw -B -ntp -Djava.awt.headless=true verify checkstyle:check`。IntelliJ 导入 `pom.xml`，运行 `app.LoFiCompanionApp`。桌面与联网测试另行运行，见[英文运行说明](README.md#build-and-run)。
- 读不到待办、专注历史或 Luna 的存档时，会提示并保留原文件；天气和其他可用功能不受影响。课件或旧方案中提到的 Spotify、共用 JSON 不是当前实现。首版不含流媒体、未结束计时恢复、动态背景、天气预报、账号、云同步或多用户。
