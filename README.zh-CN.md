# Lo-Fi Companion

[English（含完整用例规格）](README.md) | [中文](README.zh-CN.md)

CSC207 小组：Baoer Yuan、Yizhen He、Junwei Xu、Zhe Qian。Lo-Fi Companion 是单用户 Java Swing 学习房间：共享窗口已有专注计时、专注历史、Luna、本地 WAV 音乐和天气场景。待办列表目前是独立演示，没有跨重启保存或接入共享窗口。

## 用户故事与分工

| 领域 / 负责人 | 用户故事 | 当前状态 |
| --- | --- | --- |
| 任务管理 / Baoer Yuan | 作为一名学生，我希望管理待办列表，以便规划工作并看到完成情况。 | 可新增、修改、删除、标记/取消完成；独立入口为 `app.TaskDemo`。 |
| 专注计时 / Baoer Yuan | 作为一名学生，我希望计时并查看完成的专注记录，以便追踪学习时间。 | 可设时长、开始、暂停、继续、重置；完成记录会保存及恢复，计时与任务不绑定。 |
| 静态陪伴 / Yizhen He | 作为一名学生，我希望与 Luna 互动并看到专注带来的陪伴进度，以便在学习中获得鼓励。 | 可保存本地显示名、互动、解锁台词；成功保存的专注会通知 Luna，同一 ID 不重复奖励。两份存档不是同一事务。 |
| 本地 WAV / Junwei Xu | 作为一名学生，我希望在一个歌单里选内置或本地曲目，以便学习时播放音乐。 | 可选曲、导入、播放、暂停、继续、切歌、调音量；保存导入路径和选中曲目。 |
| 天气场景 / Zhe Qian | 作为一名学生，我希望查看所选城市的当前天气并看到对应房间背景，以便让学习场景和当地天气呼应。 | 可搜索并确认城市，显示天气和温度，切换背景；重开会重新查询已保存的城市。 |

[MVP 用例：T1、F1–F2、L1–L3、M1–M2、W1–W2](README.md#mvp-use-cases)按课堂模板列出角色、前置条件、触发、正常流程、扩展路径、结果和负责人。[逐用例 CA 映射与项目审查](docs/csc207-review.md)。

## 天气怎么用

1. 在共享窗口输入城市名，按 Enter 或 **Find City**。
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
| 专注历史 | `~/.lofi-companion/focus_sessions.txt` |
| Luna 显示名、进度、已奖励 ID | `~/.lofi-companion/companion.properties` |
| WAV 导入路径和当前选择 | `~/.lofi-playlist.txt` |
| 已选城市及坐标（不缓存天气） | `~/.lofi-companion/weather-city.properties` |

## 运行与范围

- Java 11 + Maven。在 IntelliJ 导入 `pom.xml` 后运行 `app.LoFiCompanionApp`；单独打开待办用 `app.TaskDemo`。运行 `mvn test` 和 `mvn verify checkstyle:check`；联网和桌面测试单独运行，命令见[工程审查](docs/csc207-review.md#d-verification)。
- 待办持久化和共享入口尚未完成；课件或旧方案中提到的 Spotify、共用 JSON 不是当前实现。首版不含流媒体、未结束计时恢复、动态背景、天气预报、账号、云同步或多用户。
