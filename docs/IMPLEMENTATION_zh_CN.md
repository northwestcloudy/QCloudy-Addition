# QCloudy_Addition 功能实现与数据流细致说明

Release `0.3.13` 面向 Minecraft 26.2 和 26.3。两个版本的依赖要求见[安装说明](../README_zh_CN.md#安装)。

## 外置资源包

**0.3.14-alpha16+26.3** 支持直接放在本地 `resourcepacks` 文件夹中的两种 ZIP 布局。两种格式都在根目录放置 `pack.mcmeta`，可选图标为根目录的 `pack.png`。原版负责校验元数据、选择、排序和重载。QCA 直接读取压缩包内的资源，不落盘解压，也不执行包内代码。

- 原有 `.qca` 包继续在根目录放置 `assets/`。QCA 扩展原版的资源包后缀检查以识别该格式。
- 新的 `.qca.zip` 包将资源放在 `qca/assets/`，保留 `assets/` 下的相对路径。原版通过根目录的元数据列出压缩包。选中后由 QCA 读取 `qca/` 覆盖层。未安装 QCA 时，这一层的资源不生效。

以下路径均相对于资源根目录。新格式的资源根目录为 `qca/`。

- 可选的 `assets/qcloudy_addition/menus/skyblock.json` 指定背景采样列，以及是否隐藏装饰玻璃板和纯菜单中的闲置空位。在 `.qca.zip` 中，完整路径为 `qca/assets/qcloudy_addition/menus/skyblock.json`。这些规则只影响 SkyBlock 按钮菜单的上半部分，保留按钮图标、实际输入格、玩家背包、原有点击逻辑和地牢终端。
  - 同一个资源包还需提供 `minecraft:textures/gui/container/generic_54.png`。将 `backgroundColumn` 设为左边距中没有图案的一列，取值为 1 到 6。
  - 可从[通用菜单规则](examples/skyblock.json)开始适配。最简的 `<自选名称>.qca.zip` 只需根目录的兼容版 `pack.mcmeta`、上述规则文件和自己的 `qca/assets/minecraft/textures/gui/container/generic_54.png`。QCA 从同一个已启用的包读取规则和底图，不限定包名。若其他包覆盖了底图，隐藏空格的效果会停用。底图左侧没有干净边距时可省略规则。普通 ZIP 只改后缀无法完成转换。
  - 旧包继续使用 `navigation` 和 `displayOnly`。从 Alpha 12 起，包可用 `automatic` 按内容识别 1 至 6 行菜单。可通过导航按钮、`buttonHints` 操作提示或命名按钮与占位板组合识别。命中 `keepGrid` 的标题保留完整布局。命中 `keepEmpty` 或 `inputHints` 的输入界面仅隐藏装饰板。标题规则只识别首尾的 `*` 通配符。
  - `fillerPanes` 指定空名装饰板。`automatic.hiddenPanes` 按标题匹配隐藏整个提示框的装饰板，通用规则用 `*`。即使没有菜单按钮也可单独处理这些格子。保留命名按钮、有效说明、多件物品、附魔光效及真实 SkyBlock 物品。每个界面缓存上栏内容，容器内容、标题或包规则发生变化时重新识别。

- 在 `assets/qcloudy_addition/items/overrides/minecraft/<物品名>.json` 中定义基础模型，在 `assets/qcloudy_addition/items/overrides/skyblock/<小写物品ID>.json` 中定义专用模型。贴图和模型使用独立命名空间。
- 渲染时仅更换本地模型键。纸张、三种原版箭、SkyBlock 箭矢与钻头保留传入模型。钻头按工具 ID 识别，缺少 ID 时检查物品说明中的钻头类型行。其余物品先查 SkyBlock 精确映射（如 Katana），再按注册表中的 Minecraft ID 查基础模型。没有匹配规则或原本就没有模型时，保留传入值。优先级更高的普通资源包仍然生效。仅含专用规则的包不会改变普通物品。
- 在匹配专用和基础模型前，QCA 保留 `hypixel_skyblock:item/cosmetic/` 下的传入模型及 `RUNE`、`UNIQUE_RUNE` 两种独立符文物品的图标。用于特效的染色物品可以没有 SkyBlock ID。装备上存在 `runes` 属性不影响正常匹配。

- 若传入模型不同于基础物品，通用映射会跳过缺少 SkyBlock ID 的图标、地图和头颅等载体、其他模组的模型以及展示实体、盔甲架、投射物和物品粒子的特效。落地物品仍可按装备规则匹配。
- 资源重载时读取模型定义并缓存状态条件。若通用模型缺少原模型的条件，保留服务器模型。单纯的手持与界面差异不触发保护。检查覆盖属性与相关参数，不逐一比较动画帧或数值阈值。
- 26.3 的 `assets/qcloudy_addition/sky/overworld.json` 支持最多八层天空。每层读取同一包内的 `assets/qcloudy_addition/textures/sky/<file>.png`，布局为三列两行。`start`、`full`、`fade`、`end` 分别表示开始淡入、完全显示、开始淡出和结束的时刻，以午夜起算的分钟数表示。`rotation` 为每日旋转圈数，`additive` 控制叠加混合。客户端先画天空再画日月，停用后释放网格，重载后重新读取天空和物品规则。

## 隐藏普通生物名牌

独立开关 `combat.hideOrdinaryMobTags` 只在 SkyBlock 生效。普通生物、盔甲架和文字展示实体使用同一套单行名称和血量匹配规则。名称无需预先收录。等级、普通生物类型图标和血量缩写可以组合出现。保留未知符号、星标、骷髅、任务序号、多行文字和不完整的提示。

`ProtectedMobNames` 处理没有特殊装饰的 Boss、小 Boss、特殊事件、召唤物和区域例外。通过 `BossHealthOverlayAccessor` 只读获取当前 Boss 血条标题，去除等级和血量后按完整名称匹配。另检查计分板和 Tab 的任务行，排除已完成目标和地名。只有同一名牌列的独立任务或精英标记才提供额外保护。邻近怪物的完整血量行不充当标记。

仅修改当帧渲染状态。保留原始名字和实体、碰撞、高亮和 Slayer 追踪。

## 狼 Slayer

**「Slayer → 狼 Slayer」** 下有两个独立开关。「Wolf Slayer辅助」使用 `wolfSlayer.enabled`。旧配置中的 `bossHighlight` 或 `svenP2Solver` 任一启用就会开启全部辅助，旧总开关已关闭时除外。原先只开 Boss 高亮也会启用附身判断。新配置和原先只开 HUD 的配置默认关闭。

**「隐藏狼 Slayer 多余名牌」** 从 `0.3.14-alpha8+26.3` 起使用 `wolfSlayer.hideExtraTags`。旧配置缺少此字段时默认关闭，即使原有高亮已开启也不会自动隐藏。仅在 SkyBlock 渲染时跳过已识别的召唤狼名牌，适用于本人和其他玩家。只有与狼 Boss 或召唤狼名牌同组叠放的 `SLAYER BOSS` 归属行才会隐藏。各阶本体名称和血量（包括 T5 的 Packmaster Soul）、未能配对的归属行、其他 Slayer 和玩家名牌都保留。两个开关同时开启时，归属和附身判断仍能读取原始名牌。

狼 Slayer 每 5 tick 读取任务并匹配本人标签和 Boss 名牌。每 tick 单独检查已绑定的可见目标。已确认的 P2 遇到名牌暂时消失时保留本场实体及最近公开血量。无名牌判断只接受曾经由本人署名确认的狼。结束、丢失任务、归属冲突、关闭或切换世界时清理。见[离线验证记录](WOLF_SLAYER_OVERHAUL_zh_CN.md)。

常规扫描之间也会响应本人署名和 Boss 名牌更新。可见标签分别在当前显示位置与插值终点检查配对，任一位置出现归属冲突时放弃。仅当计分板明确为 T5、阶段文字未知且可验证本人 Boss 时，才忽略 Tab 残留的刷怪进度。

**连续结茧** 仅在最近 15 秒内确认过本人狼 Boss 时，系统消息 `YOU COCOONED YOUR SLAYER BOSS`（可带末尾 `!`）才会触发 `COCOON_WAIT`。清除上一场的本体与附身标记后，允许计分板短暂空白或仍显示 `Boss slain!`。每次结茧最多等待 15 秒。同阶狼 Boss 的名牌与本人标签唯一配对，且确认新的可见本体后，恢复追踪。若名牌被复用，还要确认上一只本体已从客户端世界移除。普通结算仍阻止重新绑定已结束的战斗。

**P1（40M < HP ≤ 60M）** 由 `SvenP1Solver` 记录本人已绑定的 Packmaster Soul 在可见、无重力状态下最近最多 6 个位置。水平位移至少 0.3 格，且只有一只本人已确认、可见且活跃的 Alpha Chief 与滑行方向的夹角余弦达到 0.9 时，预判仅显示原版轮廓。悬停或群狼隐身换位时不开始预判。本体隐身后，优先选中三维距离 1 格内的唯一落点。可见双 SOUL 事件只能辅助判断，滑行方向和最后可见接触都必须指向同一只狼。

**P2（20M < HP ≤ 40M）** 由 `SvenP2Solver` 独立比较客户端收到的三维移动终点，不继承 P1 预判。若本体在隐身前 1–2 tick 刚进入某一只狼的 1 格范围，首次隐身时仍唯一匹配同一只狼，即可选中。每次显形重新记录起点。等待血量的上限为 5 tick，期间要求落点持续且唯一。已选目标因遮挡或标签短暂缺失而中断，最多保留 3 tick 的身份，恢复可见且仍在 2 格内才可恢复高亮。遮挡期间不显示目标。读到 20M 或以下时只保留可见本体高亮。

位移前仍可使用公开线索。双 SOUL 事件要求实际生成可见粒子，且事件中心也通过视线检查。排除共享落点，不跨实体拼接证据。愤怒粒子不能单独选狼。确认落点后可立即修正临时选择。

两个阶段的阈值均为经验值，尚未在 Hypixel 正式服验证消息时序。使用隐身 Boss 的位置有服规风险。坐标不显示，也不写入日志。使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。

可见 Boss 的模型乘以青色，两个阶段确认的附身狼都使用全亮青色着色，并将已知的深色原版毛皮映射到浅色变体。只有 P2 附身狼计入 P2 渲染报告。只改渲染状态。原版轮廓使用 `outlineColor`，眼睛或边角的视线采样遇到遮挡时暂停整圈轮廓。着色模型保留地形深度测试。轮廓的视线采样只能近似判断遮挡，无法保证逐像素裁剪。

`MinecraftClientCompat.clientDestination` 为名牌匹配和附身判断提供实体的移动终点。Minecraft 26.2 优先读取插值终点，缺失时使用实体当前位置。Minecraft 26.3 使用 `Entity.getClientPosition()`。

Minecraft 26.3 的 SDL3 输入与旧版 GLFW 通过各目标的 `MinecraftInputCompat` 适配。配置仍使用相同的修饰键位标记；终端 Mixin 跟随各自的原版鼠标事件路径，保留一次输入与 Group Builder 观察。

## 1. 总体架构

QCA 是 Fabric 纯客户端入口。`QCloudyAdditionClient` 启动时完成以下工作：

1. 加载并修复本地 JSON 配置及按账号/Profile保存的物品栏数据。
2. 每秒读取一次原版 Tab 与计分板已经收到的文字。
3. 通过 Fabric 消息事件接收正常显示和被聊天压缩模组取消显示的游戏聊天。
4. 注册 HUD 与世界渲染回调。
5. 使用目标明确的 Mixin 处理容器输入/渲染、Chat Peek、实体轮廓、声音替换、快捷键、光标记忆和连接界面。
6. 初始化仅追踪 Release 的提醒门控；Alpha 在本地门控处结束，Beta/Release 才可能在第一次进入世界后安排一次有限 manifest 请求。

总体数据流：

```text
Tab / 计分板 / 聊天 / 已打开菜单 / 标题 / 已加载实体 / 本地物品栏 / 已加载方块
                                  ↓
                         有限解析器或本地过滤器
                                  ↓
                    本轮状态或账号+SkyBlock Profile缓存
                                  ↓
              HUD / Tooltip / 高亮 / 光柱 / 覆盖 / 路线 / 本地声音
```

### 1.1 可选统一提供方适配器

> **实验性概念测试：**“统一设置编辑”和“统一 HUD 编辑”均默认关闭，目前尚不稳定。第三方模组更新可能让已识别结构失效。请先备份配置，并在对应模组原生编辑器中核对重要改动，谨慎使用。

`UnifiedModIntegration` 识别 SkyHanni、Skyblocker、Firmament 与 BabyZombieAddons 的提供方 ID，但不会因为安装版本更高或版本号不在白名单中就拒绝整个模组。QCA 不对它们产生编译依赖。`ModConfig.Integrations` 中有两个相互独立且默认值为 false 的门控。未启用“统一设置编辑”时，普通设置目录只从 QCA 自身功能构建，不探测第三方配置；未启用“统一 HUD 编辑”时，`externalHuds()` 在探测提供方前直接返回空列表。只启用 HUD 总开关同样有效，此时仅进行识别第三方 HUD 所需的探测，不开放第三方设置卡片。QCA 自身设置与 HUD 不经过这两个门控。

没有有效会话快照时，普通卡片路径不会立刻切换关闭的集成总开关，而是先打开 `IntegrationScanConfirmScreen`，显示设置或 HUD 对应的扫描说明。确认后才会切换这一个总开关、创建 `ScanJob` 并打开进度页；取消会回到目录，总开关保持关闭且不会创建任务。两个总开关的页面都提供 Refresh；扫描运行时 Refresh 不可点击，空闲时点击会再次显示第二次确认，取消后继续使用上一份不可变 `ScanSnapshot`。重启后恢复为开启的总开关不会在首个 tick 自动创建任务；`IntegrationScanService.tick()` 只会在多个客户端 tick 中推进已经确认启动的检测、提供方读取、分类与校验。两个门控都关闭时会取消待处理工作并释放会话快照；普通打开设置界面不会触发扫描。

设置与 HUD 共用一份底层能力快照，但 `scanStatus(SETTINGS)` 与 `scanStatus(HUD)` 会分别计算和显示各自数量。完成列表只显示已经安装且实际产出可读设置或 HUD 能力的提供方，不提示未安装模组。单个适配器失败只会让本次扫描成为部分完成，不会丢弃其他提供方的有效结果。

分类过程完全确定且只在本地运行。先使用提供方原生路径和已验证规则表，只有仍没有分类的功能才进入 `LocalFeatureClassifier`。这是一个针对路径、标题和说明的固定权重小型文字分类器；最低得分和领先差值门槛会拒绝不确定结果。分类器只能分配分类，无权判断跨模组功能等价、选择或关闭提供方、修改设置、移动 HUD，也不会在运行时训练。

注册表以防御方式遍历实时配置，只开放可读写的布尔/枚举开关、带注解或其他明确范围的数值，以及已识别 HUD 位置结构。拥有标准 `enabled` 的对象可显示已验证的同级设置；未来版本中类似 `enabledCommissions` 的布局，只会关联同属 `commissions` 词干的 `commissionsX`、`commissionsY`、`commissionsScale`。单个字段无法访问或结构未知时，只省略该字段，不丢弃其他已识别分支。写入后调用对应模组自己的更新、保存或 dirty 机制，不直接修改其他模组的 JSON。只有明确的跨模组等价别名会合并为一个逻辑功能；开启所选提供方时，只关闭挂在同一别名下的其他实现。提供方选择保存在 QCA 配置中，各模组自身设置仍由各自保存。

Feesh 使用 Kotlin 委托设置，而不是可直接修改的公开字段。适配器只配对公开 getter/setter，只把能确定归属的设置挂到布尔功能根下，调用实时 setter 后再执行 Feesh 自己的 `Settings.save()`。无法安全归属的孤立枚举、数值或复合对象会进入兼容性缺失报告，不会被猜成一张功能卡。Feesh HUD 从实时 `FeeshGui` 注册表读取；QCA 在“编辑 HUD”的左上角坐标和 Feesh 的 LEFT/CENTER/RIGHT 锚点之间正确换算，松开鼠标后通过 Feesh 的 `PersistentDataManager` 保存。未启用、条件不成立或没有任何显示行的 Overlay 不会暴露为可移动面板。

`HudLayoutScreen` 把 QCA 当前实际加载的面板与所选外部提供方中已经启用的 HUD 合并显示。拖动/缩放过程只保留临时预览，松开鼠标才写入原生坐标或缩放。能力探测会刻意排除 QCA 无法确认 setter、范围或校验契约的复杂颜色、快捷键、自定义编辑器对象和新结构；这些选项仍留在原模组中，不进行猜测写入。

`IntegrationCompatibilityScreen` 与 `Feature`、`UnifiedFeature` 的功能开关完全分离。它读取最近一次完成的扫描快照；某个已命名功能的主控制、二级设置、分类或已识别 HUD 坐标契约不可用时，会分别标记“设置”或“HUD 编辑”，可完整管理的功能会被过滤。配置根为空或无法读取时显示提供方级缺失，不会错误显示“全部支持”。报告不会调用 setter 或保存路径。提供方分组在每次打开报告时只计算一次，已经换行的行布局会缓存到内容宽度改变，不会每个渲染帧重复生成。

`HypixelSessionTracker` 是唯一环境权威：Hypixel 官方 Mod API 的 `ClientboundHelloPacket` 脱离服务器列表地址确认网络身份，`ClientboundLocationPacket` 权威区分 SkyBlock 与其他游戏，并提供 server、mode、map 和 lobby。世界变化立即清空实例字段直到下一次 Location 事件，断线则清空完整会话；地址文字不再作为启用门控。Location 尚未到达时，只有精确 Hypixel 代理 Brand 加严格 `SKYBLOCK` 计分板标题及 Profile/Purse/地点/Dungeon/Rift 结构行，才能临时允许被动显示，绝不能授权发送命令。之后计分板与 Tab 只补充 Profile、子区域、Dungeon、Rift、任务、粉尘和宠物状态，宽松文字子串不能再证明服务器身份。另有 `DungeonPartyAuthorityTracker` 只在活动中的入队判定需要动作时，通过同一官方实现发送 `ServerboundPartyInfoPacket` 并接收 `ClientboundPartyInfoPacket`；它的新鲜 UUID→`PartyRole` 成员表只作为最终操作权威，不能取代 Location 或自己的发布条目归属证明。

### 1.2 永久开启的 Release 更新提醒

这是客户端生命周期基础设施，不是可配置玩法功能，因此没有 `ModConfig` 数值，也不显示功能卡片。`ReleaseBuildInfo` 会读取构建资源中内嵌的 QCA 通道、版本、Minecraft 目标与大于零的 Release 基线序号；Release 0.3.13 的两个构建均内嵌稳定更新基线 `3`。客户端入口会为所有通道注册进入世界监听器，但 Alpha 会在本地门控处直接返回，不会安排任务或构造 HTTP 请求。对 Beta 与 Release，`ReleaseUpdateChecker` 的原子进程门控保证整个客户端进程最多安排一次检查。第一次进入世界后延迟五秒执行，网络工作不占用渲染/客户端线程。

`ReleaseUpdateChecker` 最多尝试向 `https://www.qcloudy.net/assets/data/release-manifest.json` 发送一次 HTTPS `GET`：连接超时五秒、请求超时十秒、重定向策略为 `NEVER`、只接受 HTTP 200、User-Agent 为 `QCloudy_Addition/<版本>`，响应上限为 128 KiB。`ReleaseManifest` 解析 schema 版本 1，并要求 `channel` 精确为 `Release`、`releaseSequence` 为大于零且高于内嵌基线的整数、版本为三段纯数字且 Tag 精确为 `v<版本>`，同时资产列表中必须只有一项与当前 Minecraft 完全匹配的可运行文件 `QCloudy_Addition-<版本>+<minecraft>-Release.jar`。该资产还必须包含小写 `sha256:<64 位十六进制>`，而且 HTTPS URL 的主机、仓库、精确 `v<版本>` Release Tag 与文件名都必须符合官方 `northwestcloudy/QCloudy-Addition` GitHub 资产路径；重复匹配直接判为无效。它不会选择第一个模糊匹配的 Release，也不会把 Alpha/Beta 后缀当成稳定版本比较。

网络失败、超时、格式错误、schema 不支持、通道为 Beta/Alpha、缺少或重复匹配资产、序号未增加、只有 Sources、重定向或链接不可信时，检查器只记日志并停止，不向玩家报错，本次进程内也不重试；下一次启动仍可重新检查。成功后会把不可变结果交回 Minecraft 客户端线程；若此时不存在玩家，则结果只保存在内存，等下次进入世界展示。整个进程最多通过各版本 `MinecraftClientCompat.toastManager` 展示一次原版 `SystemToast`，并发送一条本地可点击聊天消息；两个操作分别打开 `https://qcloudy.net/download/` 与 `https://qcloudy.net/changelog/`，都不是 JAR 直链。QCA 不会下载、安装、替换、启动任何文件，也不会重启游戏。

请求不会添加用户名、UUID、服务器地址、SkyBlock Profile、模组列表、玩法数值、遥测标识、Cookie、Token 或认证头。普通 HTTPS 传输仍会让目标服务器看到连接 IP 和 `QCloudy_Addition/<版本>` User-Agent。manifest 结果不会写入账号/Profile持久化文件。`ReleaseBuildInfoTest`、`ReleaseManifestTest`、`ReleaseUpdateCheckerTest` 与 `ReleaseUpdateStateTest` 覆盖构建门控、内嵌元数据、直连端点与传输边界、严格稳定通道/序号校验、精确资产选择、不可信 URL、畸形输入、重复匹配、进程级请求门控、等待结果保留与提醒只消费一次。

### 1.3 SkyBlock 0.27.2 证据生命周期

`SidebarScoreboardReader` 按原版可见计分板顺序读取完整显示名称（包括 team prefix/owner/suffix 或现代 displayName），保留 Unicode 天气图标。`IslandWeatherScoreboardParser` 仅在 SCOREBOARD 来源识别独立天气图标或时钟行中的已列出图标，并用当前 `IslandArea` 选择具体天气；跨岛或冲突图标拒绝。已收到的计分板天气证据最多保留 15 秒以跨过闪烁，真实图标刷新续期；时间行、未知图标与无关消息不能续期。换岛、换世界或明确结束立即清除，图标不产生倒计时；既有明确文字路径保留。来源、18 个字体码点及名称兼容关联见 [WEATHER_SCOREBOARD.md](WEATHER_SCOREBOARD.md)。

`SafariEagleTracker` 只保存本次会话证据，当前只接入单个 Safari Essence Shop 物品或本机 Safari Widget。纯实体辅助函数在调用方没有独立证明本机归属时会拒绝，因此 QCA 不扫描任意附近 Eagle。没有可接受证据时，解锁、在场与品质保持未知；离开 Safari 或换世界即重置。`PetSkinTracker` 另行读取 Pets 菜单收到的 `petInfo`：只有受支持 tier 才参与经验曲线，UUID 用于精确实例存储，未知 UUID 的 Precursor Drone 不会读取或写入类型级配件状态。三种 Drone Mod 离线打包。换世界时清理 Tab、Hunting、天气、钓鱼、Deployable、Dungeon 发布、PartyInfo 与队伍成员的追踪状态。[当前宠物 HUD](#10-pet-hud) 在同一档案内转场时可保留已确认的出战宠物。

## 2. 设置、语言与 HUD

### 用途

让每项功能只有一个明确分类，并让玩家不编辑文件也能完整调整界面。

### 调用与数据

- Minecraft 本地键盘/鼠标输入事件与有限输入 Mixin。
- `HudElementRegistry` 提交屏幕 HUD。
- Minecraft 26.2 与 26.3 的 `GuiGraphicsExtractor` 绘制文字、物品、面板和贴图；版本差异隔离在 `MinecraftClientCompat` 中。
- 本地 `qcloudy_addition.json` 保存配置。
- 内置 `en_us.json`、`zh_cn.json` 翻译 QCA 自有文字。

界面层让输入框、按钮、列表、详情视口与点击范围共同引用布局记录。Shard 结果和详情分别保存滚动状态，获取速度控件固定在详情栏底部；窄 Planner/Settings 会在碰撞前重排；Fusion Lines 在需要时使用高于视口的画布。设置行只有与可见裁剪区域相交时才会注册点击范围。主功能目录、功能设置页、兼容性报告与组队白名单共用浏览器式纵向滚动条：抓住滑块时不会跳位，鼠标拖出轨道后仍保持捕获，点击轨道按一页移动，拖动滑块期间滚轮不会改变位置。

### 实现

- `ConfigScreen` 提供一个可搜索的“功能”页并保留要求的分类顺序，但侧栏会从当前可用的 QCA 与提供方功能动态生成；像“地牢”这样没有任何可见功能的分类不会出现。钓鱼的本地提示归入“咬钩提示”下级组。
- 左键卡片切换功能；右键只打开本功能真正拥有的二级设置。
- 二级设置页的所有布尔值统一绘制为 QCA 青色开关，不再显示“开启/关闭”文字；左键切换。父项关闭时，子开关变暗但保留真实位置。只有确实拥有下级编辑器的开关响应右键，并在开关旁显示本地化“右键打开编辑”提示；Party Finder 入队要求由本页唯一持有总开关，右键可在关闭状态下预配置各楼层规则。
- `HudLayoutScreen` 列出当前地点/状态实际加载的 QCA HUD，以及所选兼容提供方中已启用的 HUD。拖动改变位置；存在原生缩放项时，拖动边框或角落会修改该 HUD 的原生缩放。
- `PanelStyle` 为 Map、Mining、Hunting、Pet 分别保存背景颜色/透明度、边框宽度/颜色、标题色、粗体、阴影与缩放。
- `ColorPickerScreen` 提供 RGB/HSV、亮度、常用预设和透明背景。
- 热键保存键盘键或鼠标键加 Ctrl/Shift/Alt/Super；监听时按 `Esc` 清空绑定。

### 应呈现效果

紧凑、深色、借鉴BLC信息层级但未复制资源或代码的设置界面；启用项左侧显示蓝条；支持搜索、可关闭的打开动画和独立HUD编辑界面。重启后位置和缩放不变。

### 默认与对外行为

默认英文、动画开启、Minecraft点阵字体、文字阴影开启、一像素青色边框和半透明深色背景。QCA语言切换不会翻译Hypixel返回的物品、任务、地点、宠物或HOTM预设名。无服务器操作。

### 第三人称显示自己的名牌

`hudStyle.showOwnNameTag` 默认为关闭。`LivingEntityRendererMixin` 仅在渲染对象与镜头跟随的实体都是本地玩家时，放宽 `shouldShowName` 中的相机实体比较。第一人称、容器预览、隐身、旁观以及队伍对本人隐藏名牌时保留原判定。原版继续处理 F1、距离、名牌初始位置、`getDisplayName()` 和 `BELOW_NAME` 计分项。无需额外绘制 HUD，也不会用本地生命值填充缺失的计分项。

### 玩家外观

在 **0.3.14-alpha5+26.3** 中，`PlayerVisualSettings` 分别保存第三人称模型和第一人称手持视角的开关。大头预设（头部 100%、身体 35%）和小型预设（两者均为 65%）只改这两项比例。每页只重置本页的二级设置，保留两个总开关与快捷键。

- `PlayerVisuals.scalesPlayer` 先检查实体类型，再按实体 ID 区分自己和其他玩家，排除共用玩家模型的人偶。
- 在 **0.3.14-alpha7+26.3** 之前，关闭盔甲缩放会让盔甲骨架停留在原版高度，导致头盔悬空、其他盔甲错位。现在 `PlayerArmorVisualsMixin` 会为 `getArmorModel` 返回的模型记录装备槽。`PlayerVisuals.applyModel` 在 `setupAnim` 中以脚底为基准调整皮肤和盔甲。两种模式下，盔甲的旋转中心和纵向比例都与对应的头部、躯干和四肢一致。佩戴的 `PLAYER_HEAD` 通过原版头饰层跟随头部缩放一次。
- 「缩放盔甲厚度」保留 `scaleArmor` 配置键和旧值。开启时，盔甲随对应部位等比缩放。关闭时，`retainArmorThickness` 只调整 X、Z 轴。设部位比例为 `s`，原版单侧厚度为 `p`，调整后的单侧厚度为 `p × min(1, 2s)`。这样可在比例低于 50% 时限制额外宽度，同时保留高度和旋转中心。
- `PlayerHeldItemMixin` 保留手臂缩放，让原版先确定握点。关闭物品缩放时，直到调用 `ItemStackRenderState.submit` 前才抵消身体缩放，因此左右手的握点都保持不变。
- `LivingEntityRendererMixin` 只调整站立或下蹲玩家已有的名牌位置，跳过倒立、旋转攻击和死亡动画。此时玩家渲染状态尚未填完，因此直接读取实体是否下蹲。下蹲时从头部旋转中心的高度中扣除原版下移的 4.2 个模型像素。
- `FirstPersonViewMixin` 分别处理主副手的变换。使用望远镜或任一只手持地图时，跳过自定义变换。只有原版允许双手持地图时，地图选项才能将其改为单手。
- 两个外观快捷键都要求游戏窗口处于活动状态、鼠标控制视角，且没有打开菜单、覆盖层或容器。打开外观页不受两个总开关限制。切换空手显示需要 QCA 的手持视角已生效，结果会保存到本地。鼠标快捷键生效时优先于 `/ld`。

#### 同一实例的设置迁移

`PlayerVisualMigration` 读取当前实例的 `config/dynamic_player_model.json`。若 Dynamic Player Model 正在运行，QCA 会在其注册快捷键前检查已有文件并读取运行时设置。QCA 将 26 项设置规范化，并将这些值及其 SHA-256 摘要保存到 `config/qcloudy_addition.json`。摘要相同时保留用户后来在 QCA 中的修改，来源设置变化后可再次导入。原文件保持不变。

迁移成功后，QCA 接管渲染和按键，并将对应的 Mod Menu 入口指向玩家外观页。若迁移失败，原有渲染继续生效。`scaleme` 和 `viewmodel` 也各自优先控制对应的渲染。加载 `options.txt` 时，`Options.load` 会检查两项旧快捷键，只导入有效且未占用的按键，且只导入一次，已有 QCA 绑定优先。若接管时没有原外观页按键记录，沿用默认的 F8。手动解绑的按键保持未绑定。旧条目仍保存在文件中，不会重复注册。

## 3. 手动重新连接

- **用途：**连接失败或断线后直接重试。
- **读取内容：**原版 `ConnectScreen.startConnecting` 已有的服务器名称、地址、类型和材质包偏好。
- **实现：**`ConnectScreenMixin` 只在本次客户端进程内记住最后一次明确连接目标；`DisconnectedScreenMixin` 在原版 `LinearLayout` 排版前追加一个原版宽度按钮。点击时新建 `ServerData`，调用一次正常连接界面。
- **效果：**连接失败/断开界面出现对齐的“重新连接”按钮。
- **默认与对外行为：**默认开启；一次实际点击产生一次普通服务器连接。不会保存地址、倒计时、循环、后台重试、发送命令/聊天或绕过认证。

### 3.1 钓鱼上钩提示音

- **用途：**用短促本地声音补充容易错过的上钩画面，但不自动操作钓鱼。
- **读取内容：**优先使用直接归属于本地玩家的 `Player.fishing` 鱼钩；同时观察玩家真实使用钓竿的动作、有限关联范围内已经加载的 Fishing Hook、选中鱼钩碰撞箱向外四格内已经加载的实体、原版应用完成后的已收 ArmorStand 元数据，以及准确的名称与可见状态。
- **实现：**直接归属本地玩家的水钓或岩浆鱼钩始终优先。`FishingHookResolver` 在本地玩家真实使用钓竿时记录已经存在的鱼钩 ID；随后的 40 tick 内，只接受新加载、归属本地玩家或 owner 为空的候选，明确属于其他玩家的鱼钩会被拒绝。数据包事件可以立即关联该候选，但候选不存在时不会消耗按 tick 计算的关联窗口。如果玩家在直接鱼钩或已关联回退鱼钩仍存在时再次使用钓竿，解析器会把它判定为收杆，而不是新抛竿。`ClientPacketListenerMixin` 在原版接收实体数据的方法末尾、完整元数据已经应用后调用 `FishingBiteAlert`；原有 tick 扫描继续作为兜底。两条路径都只接受选中鱼钩四格内“不可见实体、名称可见、名称精确等于 `!!!`”的 ArmorStand，并共用按鱼钩实体 ID 去重的 `FishingBiteSession`。提供的 MP3 在打包前转换为 `assets/qcloudy_addition/sounds/fishing/ciallo.ogg`，再通过 `sounds.json` 注册。
- **效果：**本地鱼钩可收杆时播放一次 Ciallo；持续存在的标记不会每 tick 重播。
- **默认/对外：**功能默认关闭；独立音量为 0–100%，默认 64%；只播放本地声音。钓竿使用回调始终放行，不抛竿、收杆、点击、转向、移动、发包、聊天或命令；空闲时不会运行较大范围鱼钩查找。

## 4. 地图

### 4.1 Dwarven Mines

- **用途：**用清晰区域图替代复杂路线网。
- **读取内容：**本地玩家 X/Z、朝向和计分板地点；该地图不读取 Y。
- **实现：**`DwarvenMapProjection` 只提供 `project(x, z)`，用一套连续且有边界的大致变换映射整张单层图。它没有 Y 或地点名称参数，因此垂直重叠的桥梁和洞穴无法选择不同图块。结果强调稳定的区域可视化，不是精确洞穴测绘。
- **效果：**显示提供的英文区域地图，实时红色玩家箭头与地点和局部 X/Z 位置同步。
- **默认/对外：**开启；纯渲染。

### 4.2 Glacite Tunnels

- **用途：**正确表达不同高度的隧道结构。
- **读取内容：**本地 X/Y/Z 和朝向。
- **实现：**`HudRenderer` 在 Y=126、143 切换低/中/高三张图；三张图共用相同 X/Z 投影；生成时对英文地点卡做碰撞避让。
- **效果：**升降高度时地图层变化，红色箭头水平位置连续，地点文字不重叠。
- **默认/对外：**开启；纯渲染。

## 5. 挖矿与 Crimson Isle

### 5.1 Commission、三种 Powder 与 HOTM

- **用途：**无需持续按Tab也能看到目标。
- **读取内容：**收到的 `Commissions:`、`Powders:` Tab小组件，以及玩家已经打开的HOTM槽位/Loadout菜单。
- **实现：**`TabListTracker` 只取标题后的有限行；服务器给出的 `current/target` 优先。只收到百分比时，已知任务可用文档目标换算，未知任务仍显示百分比，不猜目标。`HotmSlotTracker` 只接受菜单中明确 `SELECTED` 或 lore中 `Current:` 的原始名称。
- **效果：**完整任务名、每项独立进度条、默认一位小数百分比或可选具体数值、Mithril/Gemstone/Glacite Powder，以及可选 `HOTM: <原名>`。
- **默认/对外：**追踪与HOTM行开启、百分比模式；不发命令、不点击菜单。

### 5.2 Crimson Isle Faction Quest

- **用途：**在Crimson Isle持续显示阵营任务。
- **读取内容：**收到的有限 `Faction Quests:` Tab块。
- **实现：**`TabListTracker` 解析 `✖`/`✔`、完整名称和数量；只在Crimson Isle使用Mining HUD位置。
- **效果：**原始英文完整任务名、数量和领取状态，无省略号。
- **默认/对外：**开启；纯显示。

## 6. Torrhus与砍树

### 6.1 Helia Chapter与资源

- **用途：**把长期进度集中到一个HUD。
- **读取内容：**分别限制范围的Tab/计分板、四秒且最多12行的Chapter聊天块、玩家已打开的Helia Chapter菜单。
- **实现：**`HuntingTextParser` 生成局部快照；`HuntingTracker` 只合并非空字段，明确观察到新Chapter时清理旧任务。Forest/Desert Whispers、Forest/Safari Essence、Sweep、Forest Fortune把Tab/计分板/菜单当绝对值；只有精确获取聊天做加法。数据按Minecraft账号与收到的SkyBlock Profile保存。
- **效果：**Chapter、完整当前任务、任务进度及六类资源。完成任务数、Chapter总进度、下一解锁默认关闭。Safari Essence只在Torrhus区显示。
- **默认/对外：**基础行和资源开启；不发命令、不点菜单。

### 6.2 Tree Critter计时

- **用途：**显示服务器真实Honeycomb吸引时间，避免本地倒计时漂移。
- **读取内容：**最近已加载、名称精确匹配 `Critter in: <时间>` 的实体/名称牌。
- **实现：**每10个客户端tick选择最近的有效可见标签；不猜使用的Pot，也不自行启动倒数。
- **效果：**综合HUD显示服务器实际时间，自动兼容Pot大小、加速和立即吸引。
- **默认/对外：**开启；只读。

### 6.3 Miria Contest

- **用途：**只补充计分板没有直接给出的下一目标。
- **读取内容：**Tab/计分板中的当前档、分数和下一档需求。
- **实现：**`ContestSnapshot` 在信息足够时计算下一档、还差分数和预计Ticket；不向右侧计分板注入内容。
- **效果：**综合HUD显示下一档、差值和预计Safari Ticket；不重复竞赛计时。
- **默认/对外：**开启；纯显示。

### 6.4 Benefactor

- **用途：**显示Temple增益状态与到期时间。
- **读取内容：**有限Tab/计分板、玩家已打开的Forest/Desert Temple菜单和精确捐赠聊天。
- **实现：**新捐赠在短时间内具有更高可信度，避免未刷新的旧菜单覆盖；收到的持续时长转换为本地到期时间，按账号/Profile保存并本地过期。
- **效果：**状态、剩余时间、Temple/效果和捐赠信息。
- **默认/对外：**所有行和独立64%提示音开启；不会捐赠、点菜单或发命令。

### 6.5 稀有Tree Gift

- **用途：**只提醒属于本人且在自定义列表中的稀有奖励。
- **读取内容：**客户端收到的原始游戏聊天 `Component` 与其 `SHOW_TEXT`，包括被兼容聊天压缩模组取消显示的消息。
- **实现：**`TreeGiftAlertSession` 接受普通或多行聊天 Component，打开的区块 15 秒后失效。只发给玩家本人的 `+N rewards gained!` 汇总是归属凭证，并可读取其 `SHOW_TEXT` hover；精确 Bonus/生物行会先缓冲，汇总无论先到还是后到都能完成确认。已经证明为本人的礼物在结束边框后保留 5 秒，且只接受精确 `-A wild <生物> appeared!`；没有本人汇总的公共生物行仍然无效。每项稀有物每个礼物只提示一次。
- **效果：**屏幕中央 `RARE TREE GIFT`、物品副标题和该功能自己的提示音。
- **默认/对外：**功能、包含 Mango Dye 的 11 种稀有物品和音效全开，音量 64%；不发聊天或命令。

## 7. 狩猎

### 7.1 Beeheemoth

- **用途：**更容易发现生成地点和听清生成/捕捉声音，但不自动交互。
- **读取内容：**已加载Bee、实体Scale/位置、本人精确捕捉确认和空间Bee声音实例。
- **实现：**只接受Scale约9.0的Bee；`EntityRendererMixin`使用原版轮廓；首次位置建立黄色光柱，进入10格、收到本人捕捉确认或实体消失即关闭。`BeeheemothSoundCustomizer`只改变实体或三秒最近位置12格内的非相对Bee事件/解析声音。
- **效果：**可调颜色轮廓、临时黄色光柱、按选择音量播放的原生Bee声音。
- **默认/对外：**辅助、轮廓、光柱、声音开启，声音64%；不自动捕捉。

### 7.2 Lasso REEL提示

- **用途：**提示玩家现在可以收Lasso。
- **读取内容：**本地玩家拴绳关系和附近精确 `REEL` Armor Stand标签。
- **实现：**每次有效检测只遍历一遍已加载实体；只有找到本人拴住的实体后，才检查附近的精确标签，并且只在 false→true 状态变化时播放一次。
- **效果：**进入REEL时响一次，不会每tick重复。
- **默认/对外：**开启，64%；不模拟输入、不收Lasso。

### 7.3 Critter Behavior Assistant

- **用途：**提示Blue Jay、Goldolot、Dustybit、Hideonsun特殊机制。
- **读取内容：**已加载实体名、本地移动、手持捕捉工具名、进度标签和精确捕捉确认。
- **实现：**有限最近实体选择与行为状态计算站立/机制完成；收到捕捉确认后只对刚捕捉的同名Critter抑制三秒，防止旧实体重播。
- **效果：**中央显示站立、跟随跳跃、反弹投射物或就绪提示。
- **默认/对外：**全部行为和独立音效开启，64%；只建议，不操作。

### 7.4 Fairy Soul

从 0.3.14-alpha1 开始，渲染和收集确认共用 `FairySoulWaypoint` 中的各岛坐标表。Mod API 的 `hub`、`mining_1`、`mining_2` 分别对应 Hub、Golemforge、Deep Caverns。等待岛屿信息期间，仅用带地点标记的明确区域名识别这三个岛。Rock Petting Zoo 等跨岛重名区域不能独立判岛。

地图中的单一开关控制粉色信标显示，视野外的光柱跳过渲染。收到找到或已找到的确认后，只匹配十格以内的点位。优先使用同岛、同 Profile 最近 40 tick 内点击的点位。没有点击记录时匹配最近点，若六格内同时存在多个候选则保留光柱。沿用原 Profile 和岛屿坐标键，每个 Profile 可保存 512 条记录。

## 8. Critter Safari

### 8.1 Dashboard与Critterdex

- **用途：**总结本轮Safari和当前Biome收集。
- **读取内容：**捕捉/聊天、Tab/计分板Ticket与Biome、本地本轮时长。
- **实现：**本轮累加器只统计成功解析的本人捕捉和Shard；官方37种Critter表提供Biome与Shard品质。Loot Share可以更新Wumpa组队条件，但不会污染本人Critterdex。
- **效果：**时间、Shard、Ticket Tier、Biome进度、完整已捕捉/未捕捉名称。Safari Essence不在此重复。
- **默认/对外：**所有行开启；只读。

### 8.2 Cold与篝火

- **用途：**危险Cold前预警并指示附近恢复点。
- **读取内容：**收到的Cold数值和已加载篝火Block Entity。
- **实现：**默认严格高于80、90各提示一次；第一次跨线立即在有限范围已加载区块选择最近篝火。Cold保持高且未下降时显示，收到更低值确认下降即关闭。
- **效果：**两档中央预警与最近篝火红色光柱。
- **默认/对外：**开启，阈值可调，独立声音64%；不移动或交互方块。

### 8.3 Doomspiral与Warden

- **用途：**提示已有至少4个Soothing Incense，并判断可见Warden捕捉冷却结束。
- **读取内容：**本地物品栏精确物品数量、有限场地内Warden年龄/姿态与本人延迟。
- **实现：**Incense达到4个只提示一次；`WardenCooldownSupport`使用140客户端tick规则并补偿延迟，排除emerging/digging姿态。
- **效果：**中央就绪文字与各自提示音；每个Warden每次就绪只提示一次。
- **默认/对外：**两者开启，64%；不使用物品、不捕捉。

### 8.4 Critter与Sparkling高亮

- **用途：**区分可抓捕实体和Sparkling事件。
- **读取内容：**已加载真实实体、可见名称、收到的Sparkling聊天与Shard品质表。
- **实现：**`EntityRendererMixin`只把真实非Armor Stand Critter加入原版outline；捕捉道具和支撑Armor Stand明确排除。Sparkling使用独立颜色与中央提示。
- **效果：**真实Critter按品质色描边，不出现整个人形支架；Sparkling颜色可调。
- **默认/对外：**开启，Sparkling音量64%；纯渲染。

### 8.5 Floor Drop与Quest Item

- **用途：**追踪已经可见的附近掉落与本地任务物品。
- **读取内容：**附近已加载String方块、实体/名称和本地物品栏。
- **实现：**有限周期扫描更新最近距离和精确数量；持续对象去重后再提醒。
- **效果：**中央提示及/或综合HUD距离、数量行。
- **默认/对外：**开启，64%；不拾取、不寻路、不交互。

### 8.6 Wumpa

- **用途：**追踪组队前置并可选预测可见冲撞路线。
- **读取内容：**本人捕捉、队友 `LOOT SHARE ... catching a <Critter>`、Wumpa生成/阶段文字、名称载体、真实Ravager身体、移动和本地碰撞。
- **实现：**八种Icy前置与本人Critterdex分开；8/8或精确生成信号后列表替换为 `Wumpa: Spawned`。可选路线寻找附近真实Ravager，经过短时移动/静止确认，并用本地碰撞裁剪红色前向线。
- **效果：**生成前显示勾/叉清单，生成后只显示生成与阶段；可选红色路线。
- **默认/对外：**HUD/提醒开启，路线关闭，声音64%；不移动、不捕捉。

### 8.7 Snoozle可撞墙

- **用途：**只标记可能可撞的墙面，而不是整片洞穴。
- **读取内容：**附近已经加载的方块状态。
- **实现：**每秒有限Flood Fill，只接受同时含Cobbled Deepslate和Tuff的小型连通块；拒绝单一材质和过大地形；只提交邻接空气的表面半透明四边形。`ClientLevel.hasChunk(chunkX, chunkZ)`保证不请求新区块。
- **效果：**墙体外露面出现薄半透明颜色，默认绿色，可RGB修改。
- **默认/对外：**开启；纯本地渲染。

### 8.8 Safari Belt

- **用途：**在Belt Tooltip中集中显示四个Milestone及实际收到的属性。
- **读取内容：**玩家当前打开的Safari Milestone菜单与Belt Tooltip/lore。
- **实现：**`SafariMilestoneParser`支持合并行与标题/lore分行，拒绝Locked和捕捉进度假等级；Cavern/Forest/Haunted/Icy独立更新，只有更高确认值才按账号/Profile保存。`SafariBeltTooltip`走正常Tooltip管线并读取收到的Bonus文字，不硬编码总值。
- **效果：**原版物品说明中嵌入四个等级和属性增益。
- **默认/对外：**开启；不会打开或点击菜单。

## 9. Combat

### Ender Dragon高亮

- **用途：**在The End更容易看到龙。
- **读取内容：**已加载Ender Dragon和计分板识别出的The End/Dragon's Nest。
- **实现：**`EntityRendererMixin`使用原版发光轮廓通道并返回玩家选择的RGB颜色。
- **效果：**干净可调色描边，不改变模型或Hitbox。
- **默认/对外：**开启；纯渲染。

### Power Orb 与 SOS 消失提醒

- **用途：**本人临时 Power Orb 或 Flare 到期时立即提醒。
- **读取内容：**客户端收到的精确 Power Orb 消失聊天行；本地玩家通过空气使用或对方块使用的精确 `WARNING_FLARE`、`ALERT_FLARE` 或 `SOS_FLARE` 物品 ID；两只手当前持有的精确 Flare；收到的成功 Flare 放置音效（`entity.firework_rocket.launch`、音调 1、音量 3）。
- **实现：**Power Orb 去除格式代码后按四个名称整行完全匹配。使用 Flare 只建立两秒候选；只有匹配成功放置音效才确认并启动三分钟单调计时。每次确认的新放置都会原子覆盖当前 Flare 和到期时间，因此旧到期点不能触发；如果使用回调漏失，只有本地玩家当前仍手持已知 Flare 时，放置音效才可恢复确认。换世界、换服务器和断线静默清理。实体卸载、距离和增益范围不参与判断；展示层另有防重复。
- **效果：**收到 Power Orb 消失消息，或已确认 Flare 生命周期到达终点时，只显示一次英文大字 `<Deployable Name> Despawned!!!`。
- **默认/对外：**功能、Power Orb、Flare、中央大字和音效均开启，音量 64%；不发送聊天、命令、数据包、交互或网络请求。

### Century Cake 效果过期提醒

- **用途：**跨重连和离线时间保留全部 Century Cake 加成的真实到期点，并在需要续效果时给出唯一、明确的提醒。
- **读取内容：**精确收到的首次生效 `Yum! You gain <加成> for 48 hours!` 或刷新 `Big Yum! You refresh <加成> for 48 hours!` 聊天行与本地系统时间。匹配目录前会清理格式代码与私用区属性图标。离线目录严格包含 20 组已验证蛋糕/效果及其物品头 Profile。
- **实现：**规范化后的加成对应唯一目录项，并在当前账号/Profile 下保存绝对 `当前时间 + 48 小时`。每秒检查器先标记本次新过期项，再决定是否展示，将同一次检查发现的过期合并；配置中不存在分效果开关。
- **效果：**一个默认开启的总提醒开关、中央大字、共享默认 64% 的独立本地音效，以及本地聊天 Component。`/cake` 与 `/centurycakeeffect` 打开只读效果菜单，显示蛋糕图标、加成、品质和剩余时间。
- **默认/对外：**开启；不会自动执行任何操作。带下划线的 `Click Here For Cake Eating` 只绑定精确 `/visit northwestcloudy`，只有玩家点击后才由 Minecraft 执行。

## 10. Pet HUD

### 用途

无需打开Pets菜单即可显示佩戴宠物与关键进度。

### 读取内容

- 收到的召唤、收起与Autopet聊天。
- 收到的 `Pet:` Tab小组件作为周期真值。
- 已打开Pets菜单与确实匹配的附近宠物Profile。
- 从已检查NEU仓库离线生成并打包的Profile/皮肤/配件索引。

### 实现

`PetTracker` 维护身份、等级、经验、权威品质与可选实例 UUID；`PetSkinTracker` 只从收到的 Pets 菜单 `petInfo` 解析 tier/UUID，并确认匹配的 Profile/皮肤/配件，不复用完整无关 ItemStack。`PetHeadResources` 构造普通 player head 且不添加合成 `petInfo`；精确和最长皮肤家族前缀匹配动态帧。`PetLeveling` 只对受支持 tier 使用经验曲线，SPECIAL/VERY_SPECIAL Phoenix 保持未知而不会把共同的红色误当 Common；Golden/Jade/Rose Dragon 继续使用 200 级曲线。存在 UUID 时按具体实例保存，未知 UUID 的 Precursor Drone 只保留本次会话。离线配件表共 90 项，包括 Contraband、Grungle、Mining Off Camera。

### 地牢转场与重连

`PetTracker` 在同一档案内进入地牢时保留出战宠物。在等待 SkyBlock 确认的过程中，最近一条符合条件的宠物变更消息最多保留 15 秒。实时 Tab、服务器提示或已打开的 Pets 菜单中明确的出战记录优先于恢复的缓存。

`PetDungeonRejoinCache` 只保留一条本地记录。恢复时须已确认 SkyBlock 模式为 `dungeon`，账号 UUID、实例 ID 和服务器环境一致，且记录未满 10 分钟。已知档案不一致或位于 Dungeon Hub 时不会恢复。只有实时状态能刷新记录，断线时会在重置前保存当前实时状态。HUD 将恢复的记录标为**「宠物（重连缓存）」**。明确收回宠物后清除出战记录。

### 效果

清晰3D头颅、品质色 `[Lvl N] Pet Name`、当前等级经验/百分比、可选至满级经验、皮肤名、溢出等级，以及“图标+名字/仅图标/仅名字”的宠物用品。大数保留一位并用 `k/m/b/t`；没有省略号。满级只隐藏多余至满级行，不隐藏配件。

### 默认/对外

HUD 和信息行默认开启，配件默认显示图标和名称。恢复只使用本地数据，不会打开 Pets 菜单、切换宠物或下载贴图。Firmament 为可选项。

## 11. Chat Peek

- **用途：**不打开聊天输入框也能临时查看历史。
- **读取内容：**自定义按住热键/鼠标组合和滚轮。
- **实现：**`ChatComponentMixin`在 `ChatPeekManager.active()` 时使用聚焦高度渲染；`MouseHandlerMixin`按设置把滚轮给聊天或保留给快捷栏。
- **效果：**只在按住时扩展聊天；默认滚轮翻聊天。
- **默认/对外：**功能开启但按键未绑定；不发送消息。

### 11.1 聊天与组队指令工具

- **输入与有限解析：**`PartyText` 会先移除 Minecraft 格式代码。`PartyChatLine` 只接受收到的英文 Party Chat 行，提取发送者后只接受已识别的、经空白规范化的 `!` 别名。`PrivatePartyRequestCommands` 只接受精确收到的英文私信内容 `!p`、`!party`、`!invite`。公屏、公会聊天、未识别 Party Chat 文字及其他私信都不会选中动作。
- **成员名单与补全：**`PartyRosterTracker` 观察客户端可见的队伍成员名单，先按不区分大小写的精确名称解析玩家参数，再按唯一的不区分大小写前缀解析。前缀有歧义时不发送指令；未出现在已观察名单中的合法完整玩家名仍可使用。`!pt`/`!ptme` 把队长交给 Party Chat 发送者；`//pt`/`//ptme` 把队长交给本机玩家。同一解析器也给别名和玩家参数提供指令补全。
- **快速组队指令：**父开关默认关闭，传送、All Invite、变更队长、踢出、坐标、晋升、Stream、地牢与 Kuudra 九个子开关默认开启。本机自己的 `!` 消息由一个独立开关控制；非本机 `!warp` 单独设置权限，其他全部 `!` 指令共用另一个权限：无、仅队员、仅好友、仅工会成员、工会成员和好友。解析只接受 Party Chat，因此好友/工会权限只会缩小已经确认的队员范围；大小写不敏感的独立白名单是唯一显式放行。好友依据完整分页 `/fl`，工会只有在 `/g members` 同时出现 Online 与 Offline 标题、分区/总人数一致并正常结束后才保存；不完整或仅在线名单保持未知，QCA 不自动请求名单，也不会执行会切换服务器状态的 `/g onlinemode`。原有五秒/两秒冷却保持不变。
- **组队指令：**独立的本机 `//` 父开关和全部九个独立子开关默认开启。它复用相同解析器和指令映射，但由于来自本机输入，不使用触发人范围。已识别但格式错误的 `//` 指令会被消费并给出本地反馈；未知 `//` 不拦截，仍可交给其他客户端/服务器指令处理器。
- **私信工具：**自动接受组队仍是独立的本地好友/白名单判定。按账号保存的好友缓存只接受结构化 `/friend list` 行，并要求可见玩家名、`/viewprofile` UUID 点击动作与资料悬浮名称互相一致。当前页中每一条已验证好友会立即可用；只有按顺序完整读取 `1..N` 页后，才会替换权威快照并清理已经不在好友表中的旧玩家。逐行消息还必须精确符合 `<名字> is currently offline` 或 `<名字> is in <地点>`，因此夹入的公屏、公会或组队聊天不会污染好友表。普通好友与粗体特殊好友继续分开记录，schema 3 之前的缓存会失效并要求重新结构化验证。私信组队申请默认关闭，只有收到精确允许关键词时发送 `party invite <发送者>`。快速私信 `!p` 默认关闭；本机 `//invited <玩家>`、`//invited by <玩家>`、`//i <玩家>` 发送 `msg <玩家> !p`。
- **精确映射：**Warp → `party warp`；All Invite → `party settings allinvite`；变更队长 → `party transfer <玩家>`；踢出 → `party kick <玩家>`；坐标 → 使用本机方块坐标的 `pc x: <x>, y: <y>, z: <z>`；晋升 → `party promote <玩家>`；无参数 Stream → `stream`；Stream 后接任意纯十进制 `<n>` → `stream open <n>`；Stream 后接 `c`、`close` 或 `off` → `stream close`。`fe`/`f0` → `joininstance CATACOMBS_ENTRANCE`；`me`/`m0` → `joininstance MASTER_CATACOMBS_ENTRANCE`；`f1`–`f7` → `joininstance CATACOMBS_FLOOR_ONE` 至 `CATACOMBS_FLOOR_SEVEN`；`m1`–`m7` → `joininstance MASTER_CATACOMBS_FLOOR_ONE` 至 `MASTER_CATACOMBS_FLOOR_SEVEN`；`t1`–`t5` 依次 → `joininstance KUUDRA_NORMAL`、`KUUDRA_HOT`、`KUUDRA_BURNING`、`KUUDRA_FIERY`、`KUUDRA_INFERNAL`。
- **会话边界：**消息指令去重和私信请求去重均为短暂的本地保护。客户端断线时成员名单、去重和冷却状态都会重置；不保存聊天历史。

## 12. 物品栏与菜单

### 12.1 物品时间戳

- **用途：**显示创建时间和支持的完成倒计时。
- **读取内容：**本地ItemStack已经拥有的组件/lore。
- **实现：**`ItemTimestampTooltip`把收到的时间格式化为24小时、12小时、ISO或RFC并追加Tooltip。
- **效果：**正常物品说明下增加时间/倒数行。
- **默认/对外：**开启；纯Tooltip。

### 12.2 光标记忆

- **用途：**短时间重开兼容界面时回到上次位置。
- **读取内容：**本地Screen身份、鼠标坐标和时间。
- **实现：**`CursorPositionSaver`在容差内记录/恢复，不生成点击。
- **效果：**重开匹配界面时光标回到保存点。
- **默认/对外：**开启，500ms；只移动本地指针。

### 12.3 AOTE/AOTV声音

- **用途：**自定义而非默认静音Instant Transmission和Etherwarp。
- **读取内容：**手持SkyBlock物品ID、本地声音事件/解析路径、声源坐标和设置。
- **实现：**`SoundEngineMixin`只在手持AOTE/AOTV时把附近匹配声音交给 `TeleportSoundCustomizer`；可保持原版或播放一次选择的原版声音，并用线程标记避免递归。
- **效果：**默认原声；可选Chorus、Enderman、Amethyst、XP Orb、End Portal Fill或Shulker，并调音量/音调。
- **默认/对外：**两类保持VANILLA；纯本地声音。

### 12.4 Attribute Shard Fusion Guide

- **用途：**完整提供反向配方查询与正向用途查询，避免玩家猜测存在输入顺序区别的 Attribute Fusion 组合。
- **打包数据来源：**`assets/qcloudy_addition/data/shard_fusions.json` 是随模组提交的离线快照，交叉核对 [Attributes](https://hypixelskyblock.minecraft.wiki/w/Attributes)、[Attribute Fusion](https://hypixelskyblock.minecraft.wiki/w/Attribute_Fusion)、[SkyShards](https://github.com/Campionnn/SkyShards) commit `7adf1a88b90b9ad1aeb45fa49087cdfc6694cb9f`、[NEU 仓库](https://github.com/NotEnoughUpdates/NotEnoughUpdates-REPO)、0.27.2 公告与 [官方 Bazaar](https://api.hypixel.net/v2/skyblock/bazaar)。324 套 item/model/PNG 资源全部打包。旧批量生成器在上游补齐全部 0.27.2 字段前仍是 320 项流程，不是本快照的权威来源。
- **数据校准：**运行时目录严格包含 324 个官方 Bazaar Shard，新增 C48 Chocobun、R28 Folf、L52 Flora 与 U73 Packrat，并修正 Quartzfang、King Minos 的 0.27.2 效果。Packrat 的 Bazaar 产品确认为 `SHARD_PACKRAT_SKULL`，尚未公开的客户端 internal ID 留空而不是猜测；Rainbug 继续排除。
- **实现：**`ShardFusionCatalog` 一次载入并校验随模组提交的 JSON，包括规范化富文本效果片段、获取方式、生物类型和语义颜色；搜索覆盖名称/ID/属性/效果/品质/分类/家族/Skill/生物类型/获取文字。有序输入索引同时服务 Recipes 与 Uses，因此拥有自然来源的 Shard（例如 Queen Bee）仍会显示全部 Fusion 配方。特殊规则对两种输入顺序对称检查；其余 ID 输出保留第一/第二输入顺序。Chameleon 按数字 ID 递增并在需要时滚入下一品质。`ShardItemResolver` 使用整次会话共享的原生 ItemStack 缓存：已经在打开菜单/物品栏收到的匹配物品会覆盖内置模型；未观察到的每个目录条目都解析到自身离线 Shard 纹理，不再回退成紫水晶。QCA 不发起 HTTP 或纹理请求；已经收到的玩家头继续交由 Minecraft 正常物品渲染管线处理。
- **数量逻辑：**Chameleon 消耗 `1`；Reptile、Amphibian、Elemental 消耗 `2`；其他 Shard 消耗 `5`。ID/Chameleon 结果产出 `1`，特殊规则结果产出 `2`；Pure Reptile 显示按收到等级计算的 2–20% 双倍产出概率。最多三个可选输出按真实顺序显示，且不会等于任一输入。
- **界面：**`ShardFusionScreen` 提供详细信息/合成来源/可合成内容标签、搜索结果、前进/后退历史、分页、物品图标、输入数量、候选输出、产量及明确顺序提示。详情显示完整效果与获取行，单独标注 Fusion-only，并在存在配方时显示已验证 Fusion 配方数量。Epic 使用 Minecraft `§5`；其他品质/属性/分类/生物类型/获取文字使用已审核语义颜色。鼠标悬停可点击 Shard 文字时只让可见文字变深并添加下划线。点击搜索框外、按 `Esc` 或 `Tab` 释放文字焦点，点击搜索框重新获得焦点。输入组合与候选输出按实际内容宽度紧凑居中，点击区域由相同可见边界生成。文字换行或缩放，不使用省略号。
- **入口/默认/对外：**功能默认开启。二级设置只包含“打开指南”和默认未绑定的键盘/鼠标组合键。本地 `/qshard [英文查询]` 打开同一界面并预填搜索。它不会发送服务器命令、聊天、数据包、菜单输入，也不会请求 Wiki、Bazaar 或任何网络资源。

### 12.5 Shard Planner、价格桥接与 Hunting Box 仓库

- **用途：**在保留原 Guide 作为精确直接配方参考的前提下，为目标 Shard/数量生成有深度限制、能阻止循环的多步路线。
- **路线引擎：**`ShardFusionPlanner` 对目录全部 Shard 与有序产物配方进行有限深度动态松弛。路线可以终止于直接狩猎速率、可选 Bazaar 购买、已观察仓库数量，或继续 Fusion。选中路线会展开为不可变 Tree，并提供候选方案、Fusion 次数、预计成本/时间及狩猎/购买/仓库材料表。展开过程有循环、深度、算术和节点数保护。Materials Only 只改变显示，不改变计算。
- **速率与 Kraken：**`shard_rates.json` 是从已审核 SkyShards 数据转换的版本化离线基线，并被强制要求与 324 个目录 ID 一一对应。Rabbit Mafioso/Cat/Neighbor/Godmother 按 24/18/12/6 年度库存除以 124 小时，Packrat 为 64/124；只能 Fusion 的 Chocobun/Folf 与只有每 Copper 概率但没有可信小时吞吐量的 Flora 保持 `0`。玩家保存的单 Shard 速率优先覆盖。Hunter Fortune 只缩放正狩猎速率；Kraken 与 Pure Reptile 逻辑保持不变。
- **价格：**`ShardPriceService` 异步委托给 `ShardBazaarService`，后者只接受固定 `QcaApiClient` 来源的 schema-v1 Shard 响应。`instant_buy` 对应 Hypixel Bazaar `quick_status.buyPrice`，`instant_sell` 对应 `quick_status.sellPrice`。价格必须为有限正数，产品 ID 必须是长度受限的 `SHARD_*`；本地结果最多缓存十分钟且不能越过服务端元数据。此路径不再反射 SkyHanni/Skyblocker/Firmament，也没有硬依赖。缺失、过期、畸形或不可用价格会安全关闭；Ironman 和只按速率的规划保持独立。
- **仓库：**`ShardWarehouseManager` 每秒最多检查一次当前显示、客户端已经收到的容器。标题必须精确为 `Hunting Box` 或 `(当前页/总页数) Hunting Box`；每个 Shard 必须能解析到目录 ID/名称与精确 `Owned: N Shards` lore。只更新当前可见页面；零个识别条目的过渡帧会被忽略。页面按当前本地 Profile 与 Shard ID 合并，并通过临时文件替换保存到 `config/qcloudy_addition_shard_warehouse.json`。QCA 不发送 `/hb`、不请求另一页、不点击槽位、不读取隐藏背包。
- **界面与保存：**`ShardPlanningScreen` 提供 Plan、Recipes、Shards、Fusion Lines、Warehouse 与 Settings。直接配方可分别输入输入/输出筛选；Fusion 图节点位置可本地拖动；模式、目标、数量、自定义速率、图节点、价格侧选择、Kuudra 参数与 Materials Only 通过 QCA 配置持久化。Planner 只能显示资料，无法执行任何路线步骤。

## 13. 本地保存内容

- `config/qcloudy_addition.json`：语言、功能开关、默认关闭的 Dungeon 入队总开关与 14 份 F1–F7/M1–M7 独立规则、HUD外观/位置/缩放、宠物确认信息、Hunting资源/Chapter/Benefactor/Safari Belt状态、已确认Fairy Soul，以及 Shard Planner 设置/速率/图节点。旧 `autumecloudyaddition.json` 只用于迁移。Schema 30 会建立规则格式 1，全部规则均关闭且没有 Entrance 条目。
- `config/qcloudy_addition_shard_warehouse.json`：玩家实际打开的 Hunting Box 页面中观察到的按本地 Profile Shard 数量与最后观察时间；不包含隐藏背包或服务器拉取数据。
- `config/qcloudy-pet-rejoin.json` 在本地记录账号 UUID、地牢实例、是否为 Alpha 服务器、已知档案、宠物快照与观察时间。过期记录不用于恢复。
- 配置先写临时文件，再尽可能原子替换。

QCA不会在磁盘保存密码、Token、Hypixel API Key、聊天历史、远程账号数据或重连地址。

## Dungeon 玩家快速查看与 QCloudy 服务

QCA 通用玩家档案浏览已完整删除：不再有 `ProfileCommands`、`/qpv`、`//pv` 处理器、档案界面/模型/缓存、物品价格悬停客户端、`/v1/pv/*` 路由或 `/v1/market/tooltip-prices` 路由。Shard Bazaar 传输类型已迁移到 `market.shard`，因此现有 Shard Planner 不依赖被删除的包。

`DungeonJoinParser` 只把 Dungeon Finder 的精确新成员消息作为入队判定目标，并返回玩家/职业/等级事件；另外单独识别精确排队确认行和普通 Party 加入行，用于维护生命周期。只有 Mod API 的权威 Location 已确认 SkyBlock，且独立、默认开启的 Dungeon Quick View 开关已开启时，才会进入 `DungeonQuickViewManager`；它对两秒内重复入队行去重，在会话变化时取消请求，并且只分析本次捕获的新成员。`AbstractContainerScreen` 点击边界 Mixin 只观察左键 `PICKUP` 输入。点击时，`DungeonPartyFinderFloorTracker` 要求标题精确为 `Group Builder`，被点物品为带 `Click to confirm!` lore 的绿宝石块 `Confirm Group`，并要求具名 `Select Dungeon Type`/`Select Floor` 条目都带 `Currently Selected:` lore。Catacombs、Master Mode、Entrance 与 I–VII 会规范化为 `F…`、`M…` 或 `E`；Search Settings、异常证据与无关点击全部安全拒绝。解析结果只作为最多 15 秒的惰性候选，精确排队成功行到达后才生效、开始新的发布 generation，并输出本地化的已识别楼层或 `Missing` 聊天状态。跟踪器另外接受玩家已打开、底部取消发布控件能证明属于本机的 Party Finder 容器，用于确认/替换缓存楼层并提供名单权威。排队确认仍会清空名单和 DUPE 权威；首次完整的自己的发布名单会冻结已经在队伍里的可信成员，之后普通/手动加入的成员也视为可信。本功能不会检查、拒绝、踢出或输出这些玩家，只把他们的职业用于 DUPE。精确 Party Finder 新人保持待判定，直到自己的判定通过。精确离队/移除/离线/解散、本机被踢或加入其他队、取消发布、判定失败、发布/楼层变化、换世界/服务器或断线都会清理对应状态和 Group Builder 候选。即使新人早于第一次 GUI 名单出现，其待判定标记也会保留，不会被误并入可信初始名单。排队计分板只保留为请求/展示回退，不能作为自动操作权威。

`DungeonQuickViewService` 在客户端校验玩家名和楼层，合并相同进行中请求，并将成功结果仅用于 Profile 展示、在进程内缓存 60 秒。存在已启用规则的自动入队判定会绕过这份已完成缓存，改用新读取或同一份正在进行的网络读取；响应只有十秒本地单调时钟判定窗口，并按后端最长新鲜来源契约检查来源 epoch。`QcaApiClient` 对 `/v1/dungeons/quick-view/{target}` 发出一个固定路由请求，可附带 floor 参数；与独立 Shard 请求共用固定 HTTPS 来源、禁止跳转、五秒连接超时、覆盖响应头和完整正文的十五秒截止时间，以及非阻塞、限制 4 MiB 的正文订阅器。永不结束的正文会被取消并以超时完成。`DungeonQuickViewSnapshot` 只接受有界 quick-view schema 1。可选规则证据版本 1 和 2 都绑定查询名称、解析 UUID、所选 Profile ID/确定性、请求/返回的 F1–F7/M1–M7 楼层、新鲜度和来源覆盖。版本 1 仅供部署过渡兼容，其平均 Secrets 会被强制改为 UNKNOWN；版本 2 才证明分子/分母同属 selected Profile。证据缺失、畸形、版本不支持、过旧、身份/楼层不符或 Profile 不确定时，结果只能是 UNKNOWN，绝不会被转成失败的 0；装备与宠物也保留“存在/确认不存在/未知”三态。

`ModConfig.PartyFinderAutoKick` 与 Profile 展示分离，默认关闭；开启时先进入 `DungeonAutoKickConfirmScreen`。规则格式版本 1 的 Map 只包含 F1–F7 与 M1–M7，且每层使用单独分配的 `DungeonFloorRequirements`。Normalize 会删除未知/Entrance 条目，补齐缺失规则，深复制错误共享的对象，限制非法数值，同时保留已关闭规则的已填值。四项数值开关+值分别是最低本层完成次数、最快时间上限、平均 Secrets 下限和历史最高 Magical Power 下限；五项布尔开关分别是禁止重复职业及必须拥有 Wither Blade、Terminator、Golden Dragon、Ender Dragon。全部规则默认关闭。设置页一次只编辑一层，因此修改 F7 不会影响 M7 或其他层；Entrance 没有规则对象，也不会回退到其他层。修改总开关、任一规则开关/阈值或父级 Quick View 时，都会增加内存中的 policy revision 并取消当前判定；后来把值恢复原样也不能让旧 revision 创建的异步判定复活。

`DungeonRequirementEvaluator` 是无副作用判定器，按固定九项顺序处理已开启规则。最低值使用 `>=`，最快时间上限使用 `<=`；装备/宠物只有“确认不存在”才 FAIL；重复职业只有完整对齐名单、身份和职业后找到具名冲突玩家才 FAIL。精确确认新人为 Mage 时完全不生成平均 Secrets finding；新人职业未知时，该已开启规则为 UNKNOWN。没有规则时沿用普通 Profile 路径。至少一项已确认失败时总结果为 FAIL；否则至少一项证据不权威时为 UNKNOWN；否则为 PASS。因此确认失败可以与另一项 UNKNOWN 同时存在，但 UNKNOWN 本身绝不会变成失败。

`DungeonQuickViewMessage` 构造彩色多行 Profile Component。Catacombs 通过 `SHOW_TEXT` 悬停显示精确 XP；职业行按类似 Odin 的顺序显示五个带颜色的一位小数等级，并加入 Class Average。护甲、武器和宠物使用 Minecraft 原生物品 Tooltip。PASS 只输出 Profile，不添加 PASS 或“未发送踢人指令”。UNKNOWN 输出同一张 Profile，并在后面完整列出本地化未知原因，绝不发送指令；网络/传输失败导致没有快照时只显示有界的无法取得提示，不能进入判定。Profile 卡仍保留红色、粗体、下划线的手动 `/party kick <已校验玩家>` 点击操作。

当自己的发布条目对应某份已启用规则时，Manager 会冻结加入事件、排队/发布 generation、精确楼层规则与 policy revision、刚在加入前从自己的发布 GUI 看见的成员名字、membership 身份和权威会话，然后请求第一次新鲜 PartyInfo。QCA 会串行处理自己的重叠判定，并给每次刷新分配唯一且单调递增的票据。PartyInfo 本身没有请求 ID，`HypixelModAPI` 又会被其他 Mod 共用，因此必需 Mixin 会包住整个共享 `sendPacket` 调用：每次成功 PartyInfo 发送都会按当前物理连接进入 FIFO，并标记为精确的 QCA `(权威会话, 票据)` 或外部 Mod 请求。PartyInfo 包或错误会在共享 API handler 入口、任何第三方 callback 可能抛错或返回之前，精确消费最早的一个位置；只有当前完全匹配的 QCA 位置才能生成快照。包构造阶段记录网络解码 `nanoTime` 并带入稍后的客户端线程处理，精确快照数量有界，缺失、无法匹配、错误、外部、旧世界或已淘汰回包都不能被一份“最新快照”替代。每张票据另行记录真正发出时的 `nanoTime`，三秒回包截止时间从实际发送后开始，而尚未发送的排队等待仍单独限制为十秒。完成、替换或取消判定时只删除尚未发送的票据；活动中的标记必须保留到精确回包消费其 FIFO 位置。归属一旦不明确，自动权威会持续安全封锁到物理连接变化，普通换世界不会解除。

计分板入队状态还会单独区分已确认 Hub/排队，与空白/残缺、已离开和正在地牢内；强地牢内证据优先于残留排队行。QCA 会在最终 PartyInfo 请求前及最终保护内部再次读取 Vanilla 实时计分板，不能只靠周期缓存授权操作。聊天缓存的职业绝不能授权 DUPE。DUPE 从冻结的 QCA 有效职业名单与新鲜 PartyInfo 中同时排除当前新人，再通过实时 Tab UUID 映射每一个冻结名字。人数不一致、身份集合不一致、名字无法映射、职业缺失/格式异常/冲突/过期，或新人职业未知时，会返回具体 DUPE UNKNOWN；只终止 DUPE，其他规则继续。若任何规则确认失败，Manager 会请求第二次最终 PartyInfo，先输出全部仍确认失败项与具体错误，紧邻下一步、在同一个客户端判定回合内最多执行一次 `sendCommand("party kick <已校验新成员>")`。最终保护会再次检查：权威 SkyBlock、同一会话/世界、排队与缓存中自己的发布 generation/楼层、policy revision 与数值均未改变、精确第二张 PartyInfo 票据、本机角色为 `LEADER`、目标 UUID/Tab 成员身份，以及动作键唯一。发布条目被清除/替换、Entrance 或仅计分板楼层、残缺/已离开/地牢内状态、PartyInfo 超时或过旧、不在队伍、失去队长、目标离队、配置改变、会话/世界改变、重复交付或连接缺失，都会阻止自动指令。客户端不会显示 PASS、“未发送踢人指令”或“已发送踢人指令”，不会倒计时或先发 Party Chat，也不会声称服务器真的移除了玩家。

源码中的 FastAPI 服务只提供一个有界 Dungeon 响应：解析名称，并发读取 player 与 SkyBlock Profiles；只有恰好一个 Profile 被标记为 selected 时才把选择视为确定。零个 selected 时显示最近保存的可见 Profile，多个 selected 时只在这些 selected 中显示最近保存的一份，但两种情况的全部入队证据都保持 UNKNOWN。随后只投影 Catacombs/职业 XP、指定层完成次数/最快时间、该 selected Profile 的 Dungeon Secrets 与明确 F1–F7/M1–M7 完成次数之和、历史最高 Magical Power、四个护甲槽、指定武器和两个龙宠。Entrance `0`、聚合 `total`、账号 Achievement 与 blood-mob 补偿不参与平均值。有限 NBT 解码保留格式化名称与最多 80 行 lore，供客户端构造原生悬停。player/Profile 新鲜期两分钟，旧值上限十分钟且只在技术故障时使用；私密、缺失、异常数据与 0 次完成保持不可用。版本 2 规则证据返回分子、分母、`SELECTED_PROFILE_SECRETS_F1_F7_M1_M7_RUNS` 范围和完整性。服务器 Key 只存在环境中，接口不是通用代理。后端独立部署并重启，安装 Mod JAR 不会更新服务。2026-10-16 的生产 HTTP 业务查询已确认新鲜版本 2 证据与库存覆盖修复；完整的已登录 Hypixel 游戏内 Party Finder、PartyInfo 与自动指令流程仍需实服验收。版本 1 线上响应会让平均 Secrets 保持 UNKNOWN；没有受支持证据时只能展示/UNKNOWN。

`MarketManager` 继续供 Shard Planner 与固定市场 API 使用。Bazaar 每 60 秒、active AH 每 120 秒、ended auctions 每 30 秒、静态资源每六小时刷新；Dungeon 查询不会启动或加速采集器。
Release 检查状态和已经确认的远端结果只保存在本次进程内；不会持久化更新响应、提醒历史、用户名、UUID 或服务器地址。

## Terminal 中键点击

`dungeons.terminalMiddleClick` 是“地牢 → 终端”下独立、默认关闭的开关，不依赖 Quick View。每次真实普通左键点击时重新验证官方 Mod API 的 SkyBlock 会话、实时 F7/M7 计分板、当前屏幕与玩家真实 ChestMenu、完整标题和容器格数、上方有物品格子，以及空光标。Order、Name、Panes、Same Color/Rubix 与 Melody 可以转换；Color 标题明确排除。证据不足时保留原始输入。右键、Shift、背包和拖拽输入不转换，玩家自行决定位置及 Melody 时机。

Mixin 在 `mouseClicked` 调用 `slotClicked` 的边界以 `ModifyArgs` 将 `(button=0, ContainerInput.PICKUP)` 替换为 `(button=2, ContainerInput.CLONE)`，并清除该次 `doubleclick` 标记；原版 `skipNextRelease` 阻止释放时再发 `PICKUP_ALL`。它替换同一次玩家点击，不额外发送一次输入，也不加入解谜、延时排队或连点。现有 `slotClicked` 的 Group Builder 观察 hook 保持独立；终端精确识别不会匹配 Group Builder。

替换后的标准容器输入会发送到服务器，不能描述为完全被动或完全无包。其他模组自定义 Terminal GUI 不属于本次原版 ChestMenu 路径；尚未进行已登录实服验收，也不承诺每种 Mod 组合兼容。

## 14. 完整对外操作清单

| 玩家触发 | 精确行为 | 是否自动 |
|---|---|---|
| 玩家在启用终端中键点击后，普通左键点击符合条件的 F7/M7 Terminal 上方有物品格子 | 同一次原版容器输入改为按钮 2 + `ContainerInput.CLONE`；Color、右键、Shift、背包和拖拽保持原样 | 否；必须有该次真实物理按下，不排队、不选答案或时机、不连点 |
| `/qca`、`/qc` | 打开本地QCA设置 | 无服务器载荷 |
| `/qshard [英文查询]` | 打开本地离线 Shard Fusion Guide 并预填搜索 | 无服务器载荷 |
| `/cake`、`/centurycakeeffect` | 打开本地 Century Cake 效果/计时界面 | 无服务器载荷 |
| 开启 Dungeon Quick View 时收到 Dungeon Finder 精确新成员行 | 为该新成员发出一次有界、可合并的 HTTPS 快速查看请求，并输出/判定本地结果 | 自动 QCloudy HTTPS 读取；通常无 Minecraft 指令 |
| 自己的 F1–F7/M1–M7 发布条目存在已开启的入队规则 | 先发送一个官方 `ServerboundPartyInfoPacket`；确认 FAIL 后再发送一次最终包，因此每名新成员最多取得两份新鲜 PartyInfo UUID/角色快照 | 自动刷新权威；不是聊天或玩法指令 |
| 至少一条规则确认 FAIL 且全部最终保护仍通过 | 先输出全部确认失败原因，再在同一客户端判定回合调用 `sendCommand("party kick <已校验新成员>")` | 是；仅在默认关闭、再次确认的总开关、精确本层规则、新鲜本机队长/目标成员与不变的自己的发布条目/会话/规则门控之后 |
| 玩家悬停 Dungeon 快速查看中的数值或物品 | 显示已加载的本地 XP 文字或原生 ItemStack Tooltip | 无网络或服务器载荷 |
| 玩家点击 Dungeon 快速查看中带下划线的踢人操作 | 通过 Minecraft 聊天 `RUN_COMMAND` 发送 `party kick <已校验新成员>` | 否；必须真实点击 |
| 玩家打开 Shard Planner 并加载价格快照 | 从固定 `api.qcloudy.net` 发出一次有界异步 Shard 价格 HTTPS 读取；不会启动市场采集器 | 无 Minecraft 服务器载荷；玩家明确触发 |
| 玩家输入 `/th` | `sendCommand("warp torrhus")` | 否 |
| 玩家输入 `/helia` | `sendCommand("chapter torrhus")` | 否 |
| 输入 `/cave` 或 `/warp cave` | `MODIFY_COMMAND` 在发送前将完整指令替换为 `warp restless_cave`，不区分大小写，不注册 `/warp` 根命令 | 否 |
| 已开启中键执行 /ld，玩家在已确认的 SkyBlock 游戏画面按下中键，未打开菜单且未匹配其他 QCA 快捷键 | 调用一次 `sendCommand("ld")` 并拦截本次按下事件 | 否 |
| 玩家点击带下划线的 Century Cake 续效果文字 | 通过 Minecraft 聊天 `RUN_COMMAND` 点击事件执行 `sendCommand("visit northwestcloudy")` | 否 |
| 玩家点击“重新连接” | 对本次内存中记录的目标发起一次普通Minecraft连接 | 否 |
| Beta/Release 构建第一次进入世界 | 五秒后，每个客户端进程最多向固定稳定版 manifest 发送一次 HTTPS `GET`；Alpha 完全不发送 | 是；仅检查元数据，不下载或安装 |
| 已开启的自动接受组队收到符合条件的邀请 | `sendCommand("party accept <发送者>")` | 是，但仅在本地发送者判定通过后 |
| 已开启的私信组队申请收到精确 `!p`、`!party` 或 `!invite` | `sendCommand("party invite <发送者>")` | 是，但仅在精确消息匹配后 |
| 已开启的快速组队指令收到允许的已识别 Party Chat 别名 | 用已记录的 Party/Stream/`joininstance` 载荷调用 `sendCommand` | 是，但仅在父开关、子开关、自己/权限/白名单鉴权、解析、补全与冷却均通过后 |
| 已开启的快速私信 `!p` 收到本机 `//invited …` 或 `//i …` 输入 | `sendCommand("msg <玩家> !p")` | 否；来自本机输入 |
| 已开启的组队指令收到本机已识别 `//` 别名 | 用已记录的 Party/Stream/`joininstance` 载荷调用 `sendCommand` | 否；来自本机输入 |

`sendChat`：无。自动生成的 `sendCommand` 载荷包括独立开启的快速私信 `!p` 消息，以及只在上方入队条件全部满足时发送的 `party kick <已校验新成员>`。自动移动、战斗、捕捉、物品使用、方块交互或重连：无。

## 15. 应如何验收

自动测试覆盖解析器、默认值、设置路由、持久化修复、边界计算和归档结构；本地启动覆盖 Fabric 独立运行与已审核参考模组组合。但它们不能证明未来所有 Hypixel 文字、实服实体排列、玩家材质包、GUI Scale、延迟环境、提供方更新或规则解释。2026-10-16 的生产 HTTP 业务查询已确认新鲜版本 2 后端证据与库存覆盖修复；完整的已登录 Hypixel 游戏内 Party Finder、PartyInfo 与自动指令流程仍是尚未完成的独立验证边界。因此 Release `0.3.9` 仍明确把统一设置和统一 HUD 编辑器标为实验性；登录 Hypixel 与真实整合包回归仍是独立的验证边界。
