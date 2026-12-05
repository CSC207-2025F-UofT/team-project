# Undo/Redo 整合版使用说明

## 此版本是什么

此分支在隔离副本中整合了 PR #24（应用入口）、#25（搜索/导入）、#26（保存）、#27（形状/移动），再接入 Undo/Redo。没有修改或推送远程仓库，也没有更改你电脑中的旧项目。

这是一条供审查的整合分支，不应当把整个版本盲目覆盖回团队 main。它包含上述尚未合并 PR 的代码；请先在单独文件夹打开验证。

## Windows：保留提交历史，打开完整版本（推荐）

1. 将下载的 ZIP 解压到一个新文件夹。
2. 在该文件夹打开 PowerShell，执行：

```powershell
git clone -b fix/undo-redo-integration .\undo-redo-integration.bundle .\team-project-undo-redo
cd .\team-project-undo-redo
git remote set-url origin https://github.com/rowanparkinson/team-project.git
```

3. IntelliJ → File → Open → 选择新建的 team-project-undo-redo 文件夹内的 pom.xml，作为项目打开。配置 JDK 11 或更新版本。
4. 等 Maven 下载依赖后，先运行 src/test/java/use_case/undo_redo/UndoRedoIntegrationTest.java 的 main。
5. 应输出 PASS: 132 integration checks。
6. 再运行 src/main/java/interface_adapter/CanvasViewPreview.java 的 main，人工检查按钮和画布。
7. 正式入口是 src/main/java/app/Main.java，使用与预览相同的编辑器初始化工厂。

若不用 Git，ZIP 中 source 文件夹也包含完整源码，可直接用 IntelliJ 打开其 pom.xml，但不包含提交历史。

不要在旧项目执行 reset --hard，也不要复制文件覆盖本地尚未提交的内容。

## 已完成的 Undo/Redo 行为

- 图片导入沿用 Rowan 的 CreateLayerCommand，两种导入共用历史。
- 首次自由绘画：新增图层及第一笔作为一个操作撤销；后续每一笔独立撤销。
- 形状创建复用 CreateLayerCommand。
- 形状移动复用 MoveLayerCommand。
- 笔画移动新增 MoveStrokeCommand，保存精确坐标快照，防止反复撤销/恢复出现浮点漂移。
- 图层删除、排序沿用现有 command；图层显隐新增 command。
- 每次历史改变后重建图片、笔画、形状及图层列表的显示状态，通知 ViewModel；保留 Niki 的 strokeId。
- Presenter 按 ID 更新，避免同步显示后重复添加同一笔画/形状。
- 撤销移除活动图层时清理失效的活动图层 ID。
- Undo/Redo 后标记项目需要保存，按钮根据可用历史启用或禁用。
- AppBuilder 和 CanvasViewPreview 通过 CanvasEditorFactory 共享初始化方式；每个编辑器/项目创建自己的历史。
- 恢复被 PR #24 删除、但 Niki 接口仍使用的 FreeDrawDataAccessInterface；SavedProjectsDataAccess 实现各编辑接口。
- 按 Alex 的命名保留 FreeDrawingPanel，并同步调色板的类型引用。

## 如何看只有 Undo/Redo 的修改

Git 历史中前面的提交是整合现有 PR；最后一个功能提交才是 Undo/Redo 接入。另附 undo-redo-only.patch，仅用于已经按同一方式整合上述 PR 的版本。旧 main 不具备相同基线，不能直接套用。

## 验证结果

- 全部生产源码使用 javac --release 11 编译通过。
- 全部现有测试源码编译通过。
- UndoRedoIntegrationTest：132 项检查通过。
- UndoRedoTest、ManageLayersInteractorTest、LoginLogoutManualTest：原有独立 main 检查均通过。
- 该仓库现有测试主要是独立 main，并非 JUnit。只看到 mvn test 成功不能替代运行这些 main。
- 当前执行环境的 Maven 无法连接依赖仓库，因此本次通过直接下载 pom.xml 中依赖并用 javac 完成编译及上述测试；没有声称 Maven test 已通过。

## 需要在你电脑完成的人工验收

- 画两笔 → Undo → Redo，检查画面和图层列表。
- 创建/移动形状 → Undo → Redo。
- 移动笔画 → Undo → Redo。
- 导入本地图片 → Undo → Redo。
- 删除、隐藏、排序图层 → Undo → Redo。
- Undo 后画新的一笔，Redo 应不可用。
- Save 后 Undo，下一次 Save 应不被当作无修改跳过。

这里未运行有显示器的 Swing 窗口，也未调用真实 Unsplash/颜色 API；搜索仍需要你原有的 access_key 环境变量。没有把密钥放进包内。

## 保留的队友功能边界

本次未纳入无关的 Export PR #28，也没有重写导出功能。
Save PR 当前的 ProjectFileWriter 不支持 Shape 图层，包含形状的项目保存/重新加载仍需 Save 与 Shape 负责人对接；本次完成的是 Undo/Redo 后的 dirty 标记，不是全面实现形状持久化。
画布原有的“图片先画，笔画和形状后画”机制依然保留，跨类型图层排序的视觉一致性仍是原有渲染问题。
颜色选择/保存调色板不作为可撤销画布编辑；它们原有功能保留。

## PR 基线

- origin/main: 53e050deeb47d2e395de3000ded3120f121c9add
- pr24: 41bad570a5225358d7955712077bd64a6786fa5b
- pr25: 285f70c58f9049b8c33a69e1aee49d74c052744a
- pr26: 7a0b8055a9a82feb8d20e1fed856dd2b46e3f78c
- pr27: 3da3151ac63b91fbb0adaa05134cd31dcdc1ea34
