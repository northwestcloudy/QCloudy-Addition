# QCloudy_Addition

QCloudy_Addition 是纯客户端 Fabric 模组，专注于更清晰的 SkyBlock 地图、简洁的目标 HUD、被动视觉辅助、宠物信息、背包质量优化和可选组队/聊天工具。模组以英文为默认界面，并保留 Hypixel 发来的原始名称。**0.3.13 Release** 面向 Minecraft 26.2 和 26.3。

## 相比 0.3.12 的更新

- [Wolf Slayer辅助](docs/FEATURES_zh_CN.md#狼-slayer) 高亮本人可见的 Boss，预判 Sven T5 P1 的目标，并标记 P1、P2 已确认的附身狼。蜘蛛腰带（The Primordial）每次触发结茧后，QCA 都会重新确认 Boss 归属。开关位于**「Slayer → 狼 Slayer → Wolf Slayer辅助」**，新配置默认关闭。若旧 Alpha 中任一高亮已生效，升级后会开启整项辅助，包括附身判断。
- [当前宠物 HUD](docs/FEATURES_zh_CN.md#71-当前宠物-hud) 在地牢转场时保留出战宠物。同一账号重回同一局地牢时，可自动恢复最近 10 分钟内的本地记录，无需打开 Pets 菜单。

**使用隐身 Boss 的位置判断附身有服规风险。** 使用 Gyro 聚怪可能导致预判不准确。上述功能尚未在 Hypixel 正式服验证。

## 快速入口

- [功能总览](docs/FEATURES_zh_CN.md)
- [实现与数据流](docs/IMPLEMENTATION_zh_CN.md)
- [Modrinth 中文简介](docs/MODRINTH_DESCRIPTION_zh_CN.md)
- [Release 0.3.13 及历史版本更新日志](CHANGELOG_zh_CN.md)
- [版本与产物命名规则](docs/VERSIONING_zh_CN.md)
- [验收与验证](docs/VALIDATION_zh_CN.md)
- [合规说明](docs/COMPLIANCE_zh_CN.md)
- [档案与市场隐私说明](docs/PRIVACY_zh_CN.md)

默认语言为英文。按 `O`（可在“控制 → 按键绑定 → QCloudy_Addition”中改键）或输入 `/qca`、`/qc` 可打开客户端设置，并随时切换为简体中文。只有名称未被其他客户端命令占用时才会注册对应别名；这些命令只打开本地界面，不会发送给 Hypixel。

语言选项只翻译 QCA 自己的界面标签。Hypixel 地点、任务、宠物、皮肤、配件、物品以及玩家重命名的 HOTM 配置均保留客户端收到的原始名称；例如 `Terminator` 不会被改写成中文名称。

## 仅追踪 Release 的更新提醒

QCA 的更新提醒永久开启，刻意不放进任何设置卡片。Alpha 构建不会安排或发起更新请求；Beta 与 Release 构建会在第一次进入世界后异步执行检查，每个客户端进程最多向 `https://www.qcloudy.net/assets/data/release-manifest.json` 发送一次 HTTPS `GET`。只有通过完整校验、通道精确为 `Release`、稳定版序号高于本机构建基线，并且存在唯一一项与当前 Minecraft 版本完全匹配的可运行 Release JAR 时，才会判定存在更新。Beta、Alpha、格式错误、Minecraft 版本不匹配、只有 Sources、匹配项重复或链接不可信的结果都会安全忽略，绝不会成为更新目标。

确认存在新 Release 后，QCA 只显示一次原版 Toast 和一条本地可点击聊天消息，分别提供 `https://qcloudy.net/download/` 与 `https://qcloudy.net/changelog/`。它不会下载、替换或启动 JAR。请求不会包含 Minecraft 用户名、UUID、服务器地址、Profile、模组列表、玩法状态、遥测标识或认证 Token；与普通 HTTPS 请求相同，网站服务器仍可看到连接 IP 与 `QCloudy_Addition/<版本>` HTTP User-Agent。

## 统一 SkyBlock 模组控制——概念测试

> **谨慎使用：**“统一设置编辑”和“统一 HUD 编辑”目前都是概念测试，默认关闭且尚不稳定。第三方模组更新后，个别字段可能无法识别。请谨慎开启、提前备份配置，并在对应模组自己的设置/HUD 编辑器中核对每次写入；第三方模组原生编辑器始终具有最终权威。

QCA 可以作为统一的功能与 HUD 编辑入口，直接控制自己的功能，以及已安装的 **SkyHanni**、**Skyblocker**、**Firmament**、**BabyZombieAddons**、**Feesh** 中能够安全识别的内容。“统一设置编辑”和“统一 HUD 编辑”是两个相互独立且默认关闭的总开关。每一次提供方扫描都必须经过第二次确认：首次开启没有有效会话快照的编辑器，以及每一次点击 **Refresh**，都会先显示与设置或 HUD 范围对应的确认窗口。取消首次确认会保持总开关关闭；取消 Refresh 会保留上一份有效快照。重启后即使总开关仍为开启，也不会静默扫描。确认后才会打开可视化进度页面。设置页只报告可管理设置，HUD 页只报告可管理 HUD。普通打开设置菜单不会扫描，未安装的模组不会显示，两个开关都关闭时会取消待处理工作并释放会话快照。适配不使用精确版本白名单，因此提供方更新后，仍兼容的已识别分支可以继续工作，未知或变化分支则逐项跳过。Release 0.3.9 分别发布 Minecraft 26.1.2 与 26.2 构建。

分类首先采用提供方原生路径和已经验证的规则；只有仍未分类的功能才会交给小型、确定性的本地元数据分类器。它使用固定权重和置信度门槛，不下载模型、不联网，也无权判断两个功能是否等价或写入提供方数值。

多个兼容模组存在完全相同的功能时，QCA 只显示一张统一卡片。右键卡片后，第一项用于选择提供方，下面直接显示所选模组中能够安全编辑的原生设置。开启卡片会启用所选实现，并只关闭其他模组中完全等价的实现；用途不同的价格、利润、Tooltip 或追踪功能不会被错误合并。所有数值都写入对应模组的实时配置，并通过该模组自己的保存路径落盘；QCA 不会在模组未加载时直接改写它的配置文件。

原有 **编辑 HUD** 界面也会显示所选兼容提供方中已经启用的 HUD，并标注模组名称。拖动或缩放第三方 HUD 时只更新预览，松开鼠标才写回其原生位置/缩放。当前概念测试仅安全支持已校验的布尔、枚举、有边界数值、位置和缩放；自定义颜色对象、复合快捷键对象等提供方专属复杂编辑器暂时保留在对应模组自己的界面中。

一级分类顺序为：**通用、地图、物品与菜单、战斗、地牢、Slayer、挖矿、种地、砍树、钓鱼、狩猎、Rift、活动**，但没有任何 QCA 或已发现提供方功能的分类会直接隐藏。Safari 是狩猎下级组，Garden 是种地下级组，Crimson Isle/Kuudra 是战斗下级组；钓鱼上钩功能使用“咬钩提示”下级组，不再重复显示“钓鱼 → 钓鱼”。每个功能只有一个归属，只出现一次。

## 功能分类

### 通用

- **第三人称显示自己的名牌**（**0.3.14-alpha3+26.3** 起）默认关闭。在「通用 → HUD」中开启后，两个第三人称视角都会显示自己的名牌，保留服务器提供的前后缀、颜色和下方的血量或分数。
- [**玩家外观**](docs/FEATURES_zh_CN.md#玩家外观)（**0.3.14-alpha4+26.3** 起）位于「通用」，可以分别调整第三人称头身比例和第一人称主副手。**0.3.14-alpha5+26.3** 新增大头和小型预设、分页面重置和快捷键设置，并修正了盔甲缩放、物品握点和下蹲时的名牌高度。
- **中键执行 /ld**（**0.3.14-alpha2+26.3** 起）默认关闭。打开「通用 → 指令」里的开关后，在 Hypixel SkyBlock 中关闭菜单和聊天框，按下鼠标滚轮即可执行一次 `/ld`，取代原版选取方块。
- **手动重连**：在连接失败和断线界面加入一个原版尺寸的“重新连接”按钮。正常连接尝试开始时就记录目标，所以首次加入失败后也能使用。只有玩家点击按钮才会重新连接；没有倒计时、循环、重试计数、命令或自动加入。
- **Dungeon Player Quick View 与入队规则**：当 Dungeon Finder 的精确消息报告新玩家加入 dungeon group 时，只分析这名新成员并输出彩色 Profile 卡。卡片显示 Catacombs 等级、所选 Profile 的 Secrets/一位小数平均 Secrets、五职业等级与 Class Average、当前发布楼层的完成次数/最快时间、四件护甲、Wither Blade/Terminator、Golden Dragon/Ender Dragon 与历史最高 Magical Power。精确左键点击 `Group Builder` 的绿宝石块 `Confirm Group` 时，QCA 捕获同一菜单里的 Catacombs 类型与楼层，最多保留为 15 秒候选；只有收到 Hypixel 精确排队成功消息才生效，并立即在聊天显示识别到的 `F/M/E` 或 `Missing`。之后由取消发布控件证明属于本机的 Party Finder 条目可确认或更新楼层；计分板楼层只作展示回退，不能授权自动操作。创建发布时已在队伍里的玩家与普通/手动加入者不会被检查或踢出，只将职业用于 DUPE；精确 Party Finder 新成员在通过前保持待判定。F1–F7 与 M1–M7 共 14 层分别保存、互不继承，Entrance 没有规则。每层可独立开启最低本层完成次数、禁止重复职业、最快完成时间上限、平均 Secrets 下限、历史最高 Magical Power 下限，以及必须拥有 Wither Blade、Terminator、Golden Dragon、Ender Dragon；数值规则各有开关和值。规则与自动操作总开关均默认关闭，开启总开关必须再次确认。关闭 Dungeon Quick View 会同时停止 Profile 与入队流程；自动操作关闭或本层全部规则关闭时仍照常输出 Profile，Entrance 也始终只显示 Profile。全部通过时只输出 Profile，不显示 PASS；只有 UNKNOWN 而无确认失败时，输出 Profile 与具体原因且不踢人。UNKNOWN 规则本身不能授权失败，但可与其他规则的确认失败并存。确认有失败时先完整列出所有失败项与同时存在的证据错误，然后仅在官方 PartyInfo 新鲜快照仍证明本机是队长、目标 UUID 仍在队内，并且同一自己的发布条目、楼层、规则、会话、世界与单次动作仍有效时，才发送一次 `party kick <已校验玩家>`。多人同时加入时，PartyInfo 回包窗口从各请求实际发送时开始；取消且未发出的请求会移除。总开关旁有“右键打开编辑”提示，Profile 卡保留红色下划线手动踢人操作。

Quick View 只连接固定的 `https://api.qcloudy.net`；模组不包含也不会收到私有 Hypixel API Key，并且不直接访问需要认证的 Hypixel 档案端点。服务端用一次有限响应提供整张卡片。客户端会合并相同的并发请求，并把成功结果用于 Profile 展示、缓存 60 秒；已开启的自动判定会绕过这份完成缓存，另用十秒本地证据窗口。服务端对 player/Profile 来源保鲜 2 分钟，技术故障时最多使用 10 分钟旧缓存，使重复加入能够快速显示，同时不会把缺失数据静默当成零。版本 2 证据只用所选 Profile 的 `dungeons.secrets` 除以同一 Profile 明确的 F1–F7/M1–M7 完成次数，排除 Entrance 与聚合数；确认 Mage 新人会跳过该规则。兼容版本 1 响应时，平均 Secrets 规则强制 UNKNOWN。后端独立部署，不会由 Mod 安装自动更新；2026-10-16 的线上业务查询已确认新鲜版本 2 证据及库存覆盖修复，完整的已登录 Hypixel 游戏内 Party Finder、PartyInfo 与自动指令流程仍需单独验收。MP 规则使用所选 Profile 报告的历史最高 MP，因为当前来源没有可信的实时当前总值。

### 地图

- **Fairy Soul 点位**位于「地图 → 点位」，在 Torrhus Canyon 和 Critter Safari 显示粉色信标。从 **0.3.14-alpha1+26.3** 起，同一开关也覆盖 Hub、Golemforge 和 Deep Caverns。QCA 会按 Profile 记住已确认收集的点位。
- **矮人矿洞地图**：使用本次提供的单层 12 区域总览图和实时红色玩家箭头。整张背景采用同一套连续的大致 X/Z 映射；Y 和计分板子地点名称都被排除，因此位于 The Mist 上方的桥梁不会再让箭头跨区域跳动。地图点位保持英文。
- **冰川隧道分层地图**：低层、中层和高层图片使用完全相同的坐标边界；在 Y=126 与 Y=143 切层，切换后玩家箭头位置保持一致。地图点位固定使用英文原名，并在生成阶段自动检测、避让相邻标签，防止文字重叠。

### 外置资源包

**0.3.14-alpha11+26.3** 新增 `.qca.zip` 支持，继续兼容 **0.3.14-alpha9+26.3** 引入的 `.qca` 格式。将文件原样放入游戏实例的 `resourcepacks` 文件夹，在「选项 → 资源包」中启用。系统隐藏已知扩展名时，`Example.qca.zip` 显示为 `Example.qca`，保留 ZIP 压缩包图标。

资源包单独安装，选中后全局生效。从 **0.3.14-alpha12+26.3** 起，适配包可以按内容识别任意标题的 SkyBlock 箱式菜单，隐藏装饰格和多余空格，保留按钮、输入格和背包。详见[外置资源包](docs/FEATURES_zh_CN.md#外置资源包)。

**0.3.14-alpha10+26.3** 按实际 Minecraft 物品 ID 匹配材质。纸张、箭和钻头保留原外观，Katana 仍支持单独指定材质。

从 **0.3.14-alpha13+26.3** 起，Flowing Fall 的花朵等符文特效保留原模型，镶有符文的装备仍使用所选资源包的材质。

**0.3.14-alpha15+26.3** 保留菜单图标、探险地图和物品粒子的独立模型。短弓冷却、匕首元素和浇水壶空满状态也能正常切换。

### Slayer

[**「Slayer → 狼 Slayer」**](docs/FEATURES_zh_CN.md#狼-slayer) 中的「Wolf Slayer辅助」控制本人 Boss 和附身狼的高亮。从 **0.3.14-alpha8+26.3** 起，可单独开启「隐藏狼 Slayer 多余名牌」。在 SkyBlock 中，它会隐藏自己和其他玩家的召唤狼名牌，以及匹配到狼 Boss 或召唤狼的 `SLAYER BOSS` 归属行。各阶 Boss 的名称和血量都会保留，包括 T5 的 Packmaster Soul。两项默认关闭。

### 挖矿

- **任务与粉尘追踪**：读取客户端已经收到的 `Commissions:` 与 `Powders:` Tab Widget。每个任务显示完整名称和独立进度条，不再使用省略号；进度条会大致与当前最宽的完整任务名右端齐平，不再横跨整个固定面板。普通字体和粗体都用实际渲染样式测宽，并额外保证完整进度数值不会穿出边框。进度默认以一位小数百分比显示，可在功能二级设置中切换为“当前数值/目标数值”。服务器直接提供的数值优先，否则仅根据已记录的任务目标换算；未来未知任务会安全回退为百分比而不会伪造数值。HUD 还会默认显示 `HOTM: <配置名>`，从山心配置/Loadouts 菜单中读取并缓存玩家当前选择的原始名称，也可在二级设置中关闭。适用于矮人矿洞、水晶矿洞、冰川隧道和 Mineshaft，并分别显示秘银、宝石和冰川粉尘。

### Crimson Isle

- **阵营任务追踪**：位于 Crimson Isle 时，只读取客户端已经收到的 `Faction Quests:` Tab Widget，完整显示任务原名、需求数量及服务器给出的 `✖`/`✔` 状态，不省略也不翻译。该功能独立分类、默认开启，并与不会同时出现的挖矿追踪共用 HUD 位置和外观。

### 砍树

- **Torrhus Chapter 与资源**：在同一个会自动换行且绝不省略的 HUD 中显示当前 Helia Chapter、完整任务名、进度、Forest Whispers、Desert Whispers、Forest Essence、Safari Essence、Sweep 与 Forest Fortune。Tab 与计分板按两个独立的有限来源解析，后面的 `SB Level` 分数不会再串成 Chapter 任务；同时支持真实的 `Helia's Chapters` 总览、章节详情物品栏和短时间内分行收到的聊天状态。已确认的绝对数值按 Minecraft 账号和客户端收到的 SkyBlock Profile 分开保存，重连后仍存在；旧配置中误存的非 Chapter 任务会在载入时修复，只有观察到更新数值时才改写。聊天中的明确获取提示才进行有限增量累加。Safari Essence 在 Critter Safari 内不重复显示。已完成数量、Chapter 总进度和下一项解锁默认关闭。
- **Tree Critter 计时**：默认开启且可单独关闭。读取离玩家最近的 Tree Protection Order 可见名称牌 `Critter in: 26m 47s`，把服务器实际倒计时加入综合 Hunting HUD；不自行按物品猜测倒数，因此可准确兼容 Fun-Sized（60m）、Family-Sized（30m）、Jumbo（15m）、Behemoth（立即出现）、Honeycomb Artifact 加速、Honey Serendipity 立即触发及未来服务器修正。
- **Miria Contest**：解析客户端收到的计分板/Tab 档位行（例如 `COMMON with 151` 与 `Uncommon requires +99`），只在综合 Hunting HUD 中显示下一档、准确差值与预计 Safari Ticket；不再向右侧计分板注入内容，也不重复显示计分板已有的竞赛倒计时。
- **Benefactor 与 Tree Gift**：将有限范围的 Tab/计分板、已经打开的 Forest/Desert Temple 菜单和玩家本人收到的准确捐赠消息合并为 Benefactor 状态；支持多日捐赠、剩余时间、寺庙对应效果、到期处理和账号/Profile 持久保存，新捐赠也不会被仍未刷新的旧菜单立刻覆盖。包括 0.27.2 Mango Dye 在内的十一种稀有 Tree Gift 奖励可分别开关：读取玩家本人精确奖励汇总的 hover，也读取同一个经过个人贡献与汇总证明的有限 Gift 区块内精确 BONUS 行；兼容被聊天压缩模组取消显示但客户端已经收到的原始消息。附近玩家单独出现的公开掉落行不会触发。

### 钓鱼

- **钓鱼上钩提示音**：默认关闭，用于提示 Hypixel 水钓与岩浆钓鱼的短暂收杆窗口。功能优先使用直接归属本地玩家的 Fishing Hook；对 owner 关联缺失的 Hypixel 岩浆鱼钩，则只在真实抛竿后的短窗口内进行安全关联，然后要求鱼钩附近出现精确可见的 `!!!` 标记。QCA 会在收到并应用名称元数据时立即检测，同时保留每 tick 扫描作为兜底，避免短暂的最终标记在两次 tick 之间消失。每根鱼钩只播放一次内置 Ciallo OGG；独立音量滑块为 0–100%，默认 64%。不会自动抛竿或收杆。其下级组名称为“咬钩提示”，不再出现重复的“钓鱼 → 钓鱼”。

### 狩猎

- **Beeheemoth 与 Lasso 提示**：只按参考模组使用的 scale-9 Bee 特征识别 Beeheemoth；原版轮廓默认开启，并接入统一 RGB/HSV 颜色选择器。黄色信标标在首次看见的生成位置，在玩家进入 10 格、收到自己捕捉 Beeheemoth 的确认，或实体消失时关闭。与该 scale-9 实体空间关联的 Bee 声音（包括短暂生成/捕捉窗口）拥有独立开关和音量，默认开启、64%；其他位置的普通 Bee 不受影响。独立的 Lasso `REEL` 提示音仅在本地玩家可见状态首次变为精确 `REEL` 时响一次，默认开启、64%。
- **Critter 行为辅助**：针对特殊捕捉机制显示中央提示，并在收到捕捉确认后进行短时间、有界去重。

### Safari

- **Safari Run Dashboard、Eagle 与 Critterdex**：统计本轮 Shards、时间、Ticket Tier，并按官方 37 种 Critter 显示四个 Biome 的进度和当前 Biome 完整的已捕捉/缺失名称。Eagle 的解锁、在场与品质只在 Safari Essence Shop 或限定 Safari Widget 中直接观察到后显示；不会把附近任意 Eagle 归给本地玩家。
- **Cold、Doomspiral、Critter、Snoozle 与 Wumpa 辅助**：默认在 Cold 高于 80/90 时两次预警；超过第一档时立即扫描最近的已加载篝火并显示红色信标，Cold 开始下降时关闭；持有 4 个 Soothing Incense 时提示；按 Shard 品质色高亮真实 Critter 实体。Wumpa 的八项组队前置同时接受本人和队友 Loot Share 捕捉，生成后折叠为 `Wumpa：已生成`，路线改为跟踪真正的 Ravager 身体。独立 Snoozle 功能用默认绿色、可自定义 RGB 的半透明表面覆盖附近 `Cobbled Deepslate + Tuff` 可撞墙。Armor Stand 捕捉道具会被排除，避免再次描边支架身体。Wumpa 路线默认关闭，其余功能默认开启。
- **Sparkling、Floor Drop 与 Quest Item**：只依据收到的聊天、可见名称/实体、已加载的附近 String 方块和本地背包显示中央预警与 HUD；Sparkling 轮廓颜色可自定义。
- **Safari Belt 详情**：把本地观察到的 Cavern/Forest/Haunted/Icy 四项 Milestone 等级与物品实际说明中的属性增益嵌入 Safari Belt 提示；支持标题和 lore 分行的菜单格式，按账号/Profile 保存，只在收到更高的确认等级时更新。

“砍树”和“狩猎”是独立一级设置分类，Safari 只作为“狩猎”内的可折叠下级功能组；Fairy Soul 点位只放在“地图”中。每张功能卡只有唯一归属，不会跨分类重复。相关预警都使用屏幕中央标题；每种预警分别拥有默认开启、64% 音量的独立音效与 0–100% 滑条，“通用”另有总静音。综合 HUD 拥有独立保存的外观、缩放与位置。

### 活动

- **岛屿天气 HUD** —— 结合客户端收到的计分板天气图标与当前岛屿识别天气，支持 11 个天气岛。短暂图标闪烁不会立即隐藏面板；持续 15 秒未收到图标后清除状态，切岛或换世界立即清除。未知图标与 Glacite Mineshaft 不推断天气，单独的图标不产生剩余时间倒计时。

### 战斗

- **0.3.14-alpha12+26.3** 在「战斗 → 战斗可视化」开启「隐藏普通生物名牌」，减少 SkyBlock 中密集的普通怪名称和血量。默认关闭。Boss、小 Boss、特殊生物、已识别的任务目标和无法确认的名牌保留原样。 **0.3.14-alpha15+26.3** 修复了怪名前带生物类型图标时普通名牌仍然显示的问题。

- **末影龙高亮**：当计分板地点为 The End 或 Dragon's Nest 时，将末影龙加入原版轮廓渲染管线；轮廓色可选红、黄、青、绿、紫或白。
- **Power Orb 与 SOS 消失提醒**：四种 Power Orb 使用本人精确消失聊天行；Warning/Alert/SOS Flare 使用精确物品 ID，并由成功放置音效确认后开始本地三分钟生命周期。重新放置 Flare 会重置完整三分钟计时，并使旧到期时间失效。放置失败、实体卸载、距离和增益范围不会触发提醒。Power Orb、Flare、中央大字、音效和音量可分别设置；音效默认 64%。
- **Century Cake 效果过期提醒**：使用一个默认开启的总开关追踪全部 20 种蛋糕效果的真实世界 48 小时倒计时；同批过期会合并提醒，并显示中央大字和带下划线的聊天操作。`/cake` 与 `/centurycakeeffect` 打开本地计时菜单；只有点击聊天操作后才执行 `/visit northwestcloudy`。

### 宠物

- **当前宠物 HUD**：用召唤、收回和 Autopet 提示立即更新，再以客户端收到的 `Pet:` Tab Widget 校正。HUD 只用 QCA 内置且已验证的 Profile 构造普通 player head，不会把完整 Pets-menu ItemStack 交给外部模型替换。Pets 菜单收到的 `petInfo` 提供权威品质与具体 UUID；SPECIAL/VERY_SPECIAL Phoenix 不会借用旧颜色经验曲线，Precursor Drone 的配件状态按实例隔离，UUID 未知时只保留于本次会话。动态皮肤家族的每一帧都会归回正确皮肤，包括 Baby Spinosaurus 已发布的全部变体。头像由 Minecraft 原生物品渲染器按整数 2× 清晰绘制；宠物、皮肤、经验和配件文本完整测量，粗体也不会溢出或省略。“当前等级经验”和“到满级进度”默认开启；满级只隐藏后者，不会隐藏宠物配件。通过 Pets 菜单、Tab 或已收到聊天确认的配件会保存在本地。内置 90 种宠物配件资源，其中包括 Contraband、Grungle 与 Mining Off Camera 三种 Drone Mod；可选“图标＋名称”（默认）、“仅图标”或“仅名称”。

### 物品与菜单

- **Attribute Shard Fusion Guide**：受 JEI 信息结构启发、完全离线的 324 种当前 Bazaar Shard 浏览器，已加入 0.27.2 的 Chocobun、Folf、Flora 与 Packrat。可按原始英文名称、Shard ID、属性/效果、品质、分类、家族、Skill、生物类型或获取文字搜索。**详细信息**显示经审核的效果和自然/Fusion 获取方式；**合成来源**显示能产出目标 Shard 的全部有序输入组合；**可合成内容**显示所选 Shard 能继续合成什么。配方卡保留输入顺序，显示数量、可选输出、普通/特殊产量和 Pure Reptile。324 个专属图标与目录离线打包；Packrat 保留已验证 Bazaar ID，但不会虚构未公开客户端 internal ID。客户端已经收到的原生 `ItemStack` 仍优先用于材质包显示。本地 `/qshard [英文查询]` 只打开本地界面，不发送聊天或服务器命令。QCA 运行时不访问 Wiki/API/图标服务，也不会自动执行 Fusion。
- **Shard Planner**：完整保留原 Guide，新增目标数量、完整多步 Fusion Tree、候选路线、Materials Only 汇总、输入/输出独立筛选、可编辑每小时获取速度、Shard 详情、可拖动 Fusion Lines，以及本地保存的 Hunting Box 仓库。Ironman 只使用狩猎速率；Normal 的“最快”可以比较狩猎与购买时间，“最便宜”读取 QCloudy 自己的有界市场快照。只有打开 Planner 并加载价格时才会进行一次有界异步 HTTPS 读取；获取成本使用 Bazaar 立即买入价，出售/净值使用立即卖出价。服务端大约每分钟更新 Bazaar，技术故障时最多提供十分钟且明确标注的旧快照。不需要安装价格模组；不可用价格保持未知，全部离线与按速率功能仍可使用。

### 聊天

- **聊天偷窥**：按住用户设置的按键或组合键，在不打开聊天界面的情况下临时显示完整高度的聊天历史。偷窥时鼠标滚轮默认翻聊天记录；二级设置可改为继续切换快捷栏。为避免按键冲突，偷窥键默认未绑定。
- **聊天频道切换**：可选在原版聊天输入框上方显示 All、Party、Guild 与 SkyBlock Co-op，Officer 另有高级开关。点击保留完整草稿，并等待 Hypixel 精确回执后才标记当前频道；等待期间阻止再次切换和提交普通聊天，仍允许斜杠命令。超时会把频道标为未知，连接之间不保存旧状态。
- **Fast Party Commands 权限**：`!warp` 与其他 `!` 指令分别选择允许的 Party 成员、好友、公会成员或两者；另有独立本人开关及不区分大小写的成员白名单。只处理 Party Chat；好友/公会权限来自完整的客户端已收列表，不自动发送刷新命令。离散选项使用可展开下拉框。

### HUD 外观

- 左键点击功能卡片即可启用或关闭，左侧蓝条是唯一的启用状态提示；右键仍会进入该功能的完整二级设置页，但卡片不再重复显示右键提示
- 每个 HUD 分别保存背景透明度/颜色、边框开关/宽度/颜色、标题颜色、粗体与文字阴影
- 所有可编辑颜色统一使用带色轮、亮度、R/G/B 滑条和预设色的颜色选择器；每一个背景颜色都额外提供“透明”选项
- 每个 HUD 分别以 50–200% 缩放；在编辑器中拖住边框或四角即可像桌面窗口一样改变大小
- 左下角“编辑 HUD”会打开只包含当前位置/状态下实际已加载 HUD 的编辑器；拖动改位，点右下角小齿轮进入专项设置
- 松开鼠标时立即保存该 HUD 的位置和缩放，重启游戏后继续沿用
- 界面打开动画默认开启，也可关闭
- 安装 Mod Menu 后，可从 Mod Menu 直接进入 QCA 设置

设置页采用受 BLC 信息层级启发、但没有复制其素材或界面代码的紧凑结构：顶部只保留“功能”，左侧只显示当前确实拥有功能的一级分类，并使用默认收起的下级组与可搜索功能卡片。没有 QCA 或已发现提供方功能的“地牢”等分类会完全隐藏，不再打开空页面；钓鱼功能使用“咬钩提示”下级组。HUD 位置继续从左下角“编辑 HUD”进入。功能卡片不重复绘制右上角开关和右下角右键提示，二级设置也不重复一级功能开关。侧栏没有“全部”分类。

物品与菜单工具包括 Attribute Shard Fusion Guide、物品时间戳、光标位置记忆、AOTE/AOTV 声音自定义和聊天偷窥。所有 QCA 热键都直接在原有二级设置行内进入等待输入，不再跳转到独立捕获菜单；支持键盘、鼠标 1–5/侧键以及 Ctrl、Shift、Alt、Cmd/Super 组合，等待输入时按 `Esc` 会像原版一样清空绑定。

**AOTE/AOTV 传送声音**不会默认静音。普通传送与 Etherwarp 分别默认保留原声，也可独立改成紫颂果传送、末影人传送、紫水晶清响、经验球、末地传送门填充或潜影贝传送；自定义音量使用 10–200% 滑条，音调使用 50–200% 滑条。HUD 透明度/缩放和光标记忆时间等跨度大的数值也统一使用 Windows 风格拖动条，松开即保存；少量离散档位仍保留按钮切换。

## 终端中键点击

“地牢 → 终端 → 终端中键点击”是独立、默认关闭的开关，不依赖 Dungeon Quick View。启用后，只在已确认的 Hypixel SkyBlock F7/M7 中，将 Order、Name、Panes、Same Color/Rubix 和 Melody 原版箱子菜单上方有物品格子的普通左键转换为一次中键。Color（选指定颜色）保持原样，右键、Shift 点击、玩家背包和拖拽保持原样。每次物理按下只产生一次标准容器点击；玩家仍自行选择格子和 Melody 点击时机。

该功能会向服务器发送替换后的容器点击，并非纯显示。它不识别答案、不选择时机或自动连点；其他模组的自定义 Terminal GUI 不属于本次原版 ChestMenu 路径，未承诺所有 Mod 兼容，也未完成实服验收。

## 安装

| Minecraft | Fabric Loader 最低版本 | Fabric API 最低版本 | 安装 JAR |
| --- | --- | --- | --- |
| 26.2 | 0.19.3 | 0.154.2+26.2 | `QCloudy_Addition-0.3.13+26.2-Release.jar` |
| 26.3 | 0.20.1 | 0.166.2+26.3 | `QCloudy_Addition-0.3.13+26.3-Release.jar` |

两个版本均需要 Java 25，Mod Menu 可选。用匹配当前 Minecraft 版本的安装 JAR 替换 `mods` 中的旧版 QCA。每个实例只保留一个版本，`-sources.jar` 仅供查看源码，请放在 `mods` 之外。进入游戏后按 `O`，或输入 `/qca`、`/qc` 打开设置。

## 从源码构建

安装 JDK 25 后运行 `bash tools/build_all_versions.sh`。脚本读取 `gradle.properties` 中的通道。默认情况下，Alpha 只测试和构建 Minecraft 26.3，Beta 与 Release 分别测试和构建 26.2、26.3。每个目标都会在 `release/` 生成一份安装 JAR 和一份源码 JAR。单独构建某一版时，运行 `bash tools/build_all_versions.sh 26.3` 或将参数换成 `26.2`。

项目已包含固定为 Gradle 9.6.1 的 Wrapper 与 Fabric Loom 1.17.17；五个功能参考模组仍是可选项，不是构建或运行依赖。QCA 打包 Hypixel 官方 Mod API Fabric 运行库，用 Hello/Location 判断会话/地点，并在需要判断 Dungeon 自动操作时获取新鲜 PartyInfo 成员 UUID 与角色。宠物 Profile 元数据、Shard 配方、Wiki 摘要、图标与速率基线会离线生成并写入 QCA 资源；Dungeon 新成员审核与 Shard Planner 的明确价格加载使用上文披露的有界 `https://api.qcloudy.net` 路径，独立的 Release 更新检查使用固定 QCloudy 官网地址。QCA 不需要 Firmament。

## 安全边界

发布版不包含 `sendChat`、WebSocket、遥测、宏、自动移动或区块请求代码。Hypixel 官方 Mod API 的共享实现用于 Hello/Location 会话权威。已开启的 Dungeon 入队判定会先请求一次新鲜 PartyInfo 成员 UUID/角色；只有确认 FAIL 后才会再请求一次最终快照，因此每名新成员最多两次 PartyInfo 请求。QCA 不使用 Public API、客户端 API Key、自制协议实现或自动 `/locraw`。QCA 自身网页访问只限固定、有界的 HTTPS 路径：Dungeon 新成员审核、Shard Planner 的明确价格读取，以及 Beta/Release 每进程最多一次的 Release manifest 检查。更新检查无权下载或安装文件，Alpha 在安排该检查前直接返回。普通 HUD 只读取客户端已收到的数据；`/qshard`、`/cake` 与 `/centurycakeeffect` 只打开本地界面，不发送任何内容。永久可用的本地 `/th` 与 `/helia` 只会在玩家输入时分别发送准确内容 `warp torrhus` 与 `chapter torrhus`，等同手动输入 `/warp torrhus` 与 `/chapter torrhus`。输入 `/cave` 或 `/warp cave` 时，QCA 会将指令转换为 `/warp restless_cave`。Century Cake 提醒中的带下划线续效果文字只会在玩家实际点击后发送精确 `/visit northwestcloudy`。文档列出的可选组队/聊天工具可在各自门控通过后发送对应服务器指令；Dungeon 自动踢人另有默认关闭且必须确认的总开关，只有确认失败和全部 PartyInfo/自己的发布条目最终保护同时成立才发送 `party kick <已校验新成员>`。这些工具不会移动玩家或自动使用物品；独立的终端中键点击功能只替换玩家当次普通左键产生的标准容器输入，具体发送边界见上文。

Hypixel 明确说明所有模组均由玩家自行承担使用风险，未明确列出的功能也不代表获得许可。使用前请阅读 [docs/COMPLIANCE_zh_CN.md](docs/COMPLIANCE_zh_CN.md) 和最新的 [Hypixel Allowed Modifications 说明](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications)。

完整功能说明：[docs/FEATURES_zh_CN.md](docs/FEATURES_zh_CN.md)

功能实现与数据流：[docs/IMPLEMENTATION_zh_CN.md](docs/IMPLEMENTATION_zh_CN.md)

Modrinth 中文发布描述：[docs/MODRINTH_DESCRIPTION_zh_CN.md](docs/MODRINTH_DESCRIPTION_zh_CN.md)

[Release 0.3.13 更新内容](CHANGELOG_zh_CN.md)

[历史发布检查清单（Release 0.3.9）](docs/PUBLISHING_CHECKLIST_zh_CN.md)

更新日志：[CHANGELOG_zh_CN.md](CHANGELOG_zh_CN.md)

发布验收报告：[docs/VALIDATION_zh_CN.md](docs/VALIDATION_zh_CN.md)

2026-08-04 崩溃分析：[docs/CRASH_ANALYSIS_2026-08-04_zh_CN.md](docs/CRASH_ANALYSIS_2026-08-04_zh_CN.md)
