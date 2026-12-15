# QCloudy_Addition

**面向 Fabric 的中英双语、纯客户端 Hypixel SkyBlock 辅助模组。**

QCloudy_Addition 将地图、按内容显示的 HUD、钓鱼与狩猎提示、宠物信息、Century Cake 计时、Deployable 消失提醒，以及完整离线 Attribute Shard 指南与规划器整合进一个按功能分类的界面。

> **0.3.13 Release** 面向 Minecraft 26.2 和 26.3。请按当前 Minecraft 版本选择安装包，并核对[依赖要求](#安装)。

## 实验性统一编辑器

> **注意：“统一设置编辑”和“统一 HUD 编辑”目前只是概念测试，默认关闭，尚不稳定。** 第三方模组更新可能随时改变其内部配置或 HUD 结构。请谨慎开启、提前备份配置，并在对应模组自己的设置/HUD 编辑器中核对每一项更改；提供方原生编辑器始终具有最终权威。

玩家明确开启并二次确认后，QCA 可以探测已安装 SkyHanni、Skyblocker、Firmament、BabyZombieAddons 与 Feesh 中能够安全识别的能力。设置扫描与 HUD 扫描相互独立；每次扫描或 Refresh 都要再次确认；未知分支会安全跳过；空分类自动隐藏；“兼容性缺失”只读页面只列出已经识别但无法安全管理的功能。这些模组全部为可选项，QCA 启动不依赖它们。

## 主要功能

### 相比 0.3.12 的更新

- **「Slayer → 狼 Slayer → Wolf Slayer辅助」** 会给本人可见的 Boss 加上青色高亮。Sven T5 P1 预判目标时只加轮廓，在 P1、P2 确认附身后才给目标着色。蜘蛛腰带（The Primordial）每次触发结茧后都会重新核验 Boss 归属。可用 `/qcawolf status` 查看本地诊断。
- 新配置默认关闭狼 Slayer 辅助。若旧 Alpha 中任一高亮已生效，升级后会开启整项辅助，包括附身判断。旧总开关已关闭或只开过 HUD 的配置保持关闭。
- **「物品与菜单 → 宠物 → 当前宠物 HUD」** 在地牢转场时保留出战宠物。同一账号重回同一局地牢时，可自动恢复最近 10 分钟内的本地记录，无需打开 Pets 菜单。HUD 显示**「宠物（重连缓存）」**，直到收到实时更新或记录过期。

> **使用隐身 Boss 的位置判断附身有服规风险。** 使用 Gyrokinetic Wand 聚怪可能导致预判不准确。上述变化尚未在 Hypixel 正式服验证。

### Attribute Shard Lab

- 离线收录 324 个 Bazaar Shard，包含 Chocobun、Folf、Flora 与 Packrat，并提供逐 ID 图标、品质色与语义游戏颜色。
- 详情包括效果、家族、Skill、生物种类、自然获取方法、捕捉/击杀要求、已审核的掉率信息，以及是否只能通过 Fusion 获得。
- 有序 Recipes 与 Uses、反向关系、可点击跳转、Special Fusion 数量、Chameleon 机制与候选路线。
- 多步 Fusion Tree、Materials Only 汇总、可编辑每小时获取速度、Ironman 规划、可拖动 Fusion Lines，以及按 Profile 保存的 Hunting Box 仓库。
- 价格路线读取 QCloudy 有界市场快照；打开 Planner 并加载价格时会进行一次有界异步 HTTPS 读取。获取成本使用立即买入，清算价值使用立即卖出；缺失价格保持未知。Ironman 与离线规划不依赖该服务。

### Dungeon 玩家快速查看

> **验证边界：**后端独立部署，不会随 Mod 安装自动更新。2026-10-16 的线上业务查询已确认新鲜版本 2 证据与库存覆盖修复；完整的已登录 Hypixel 游戏内 Party Finder、PartyInfo 和自动指令流程仍需单独验收。自动操作与全部规则默认关闭。

- Dungeon Finder 有新玩家加入时，QCA 只分析刚加入者并输出彩色 Profile 卡，不扫描其他队伍，也不查询已有队员档案。玩家精确点击 `Group Builder` 的确认项时，它把所选 Catacombs 类型/楼层保存为 15 秒候选，只在 Hypixel 精确排队成功行到达后提交，并立即输出识别到的 `F/M/E` 或 `Missing`，因此新人加入前就能诊断捕获结果。卡片显示 Catacombs、selected Profile 的 Secrets/平均值、五职业等级与 Class Average、当前发布楼层完成次数/最快时间、护甲、指定武器/宠物与历史最高 Magical Power；XP 与原生物品详情放在悬停中，缺失值明确标注。
- F1–F7 与 M1–M7 共 14 层规则完全独立，Entrance 无规则。每层可分别开启最低完成次数、禁止重复职业、最快时间上限、平均 Secrets 下限、历史最高 Magical Power 下限，以及必须拥有 Wither Blade、Terminator、Golden Dragon 或 Ender Dragon；数值规则各自保留开关和值。全部规则与自动操作总开关默认关闭，开启总开关必须确认。
- 创建发布时已在队伍里的玩家与普通/手动加入者均可信，绝不检查或踢出；其职业只供 DUPE 使用。人数、身份或职业不确定时只停止 DUPE 并显示具体错误，其他规则继续。离队或判定失败的玩家会从跟踪名单移除。
- PASS 只输出 Profile；只有 UNKNOWN 而无确认失败时，输出 Profile 与原因且不踢人。资料不可用的规则本身不能授权失败，但可以与其他规则的确认 FAIL 并存。FAIL 先完整列出全部确认失败与同时存在的具体错误，再仅在新鲜官方 PartyInfo 证明本机仍是队长、目标 UUID 仍在队内，并且自己的发布条目、楼层、规则、会话与单次动作均未变化时，才发送一次 `party kick <已校验玩家>`。多个入队判定重叠时，回包窗口从请求实际发送后开始，取消且未发送的请求会移除。只靠计分板识别楼层、Entrance、PartyInfo 不确定或网络失败均不能授权踢人。Profile 卡仍保留红色下划线手动操作。
- 证据版本 2 只用 selected Profile 的 Dungeon Secrets 与明确 F1–F7/M1–M7 完成次数计算平均值；Entrance、聚合数、账号 Achievement 与 blood-mob 补偿都排除，确认 Mage 新人会跳过此规则。兼容旧版本 1 响应时，平均 Secrets 规则保持 UNKNOWN。后端库存覆盖修复会忽略普通库存元数据，避免误报武器扫描不完整；真正容器缺失或损坏时，仍不能确认武器不存在。
- 模组不提供通用 `//pv`、`/qpv` 玩家档案浏览器。

- F7/M7 的可选终端中键点击默认关闭。Order、Name、Panes、Same Color 和 Melody 中，一次普通左键替换为一次中键；Color 保持原样。玩家仍自行选择槽位与时机。

### 聊天与组队控制

- 可选 All/Party/Guild/Co-op 频道按钮保留完整草稿，等待 Hypixel 确认后才标记当前频道；Officer 有独立高级开关，超时则频道保持未知。
- Fast Party Commands 为 `!warp` 与其他指令分别提供受众、独立本人开关和不区分大小写的成员白名单。好友/公会权限需要完整的客户端已收列表，QCA 不会自动刷新这些列表。
- 多值设置使用可展开下拉框，替代反复点击轮换。

### HUD、宠物与计时

- 装备宠物 HUD 使用收到的权威 `petInfo` tier/UUID，安全显示 SPECIAL/VERY_SPECIAL Phoenix，按实例隔离 Precursor Drone，并显示已验证宠物/皮肤头像、经验进度、皮肤与 Pet Item。
- 岛屿天气 HUD 根据计分板天气图标及当前岛屿识别 11 个岛屿的天气；图标本身不提供倒计时。 Safari Eagle 观察与 Mango Dye Tree Gift 提示也可用。
- 挖矿任务与粉末、Torrhus/Galatea 资源、Safari 进度、Crimson Isle 阵营任务等 HUD 只有在存在有效内容时才显示。
- `/cake` 或 `/centurycakeeffect` 打开 Century Cake 菜单；使用现实时间 48 小时计时，合并同时过期提醒，并提供必须由玩家点击的续效果操作。
- Power Orb 与 Flare 消失提醒；重新放置 Flare 会完整重置生命周期，距离、实体卸载和使用失败不会被当作消失。
- 本地玩家水钓或岩浆钓鱼确认上钩时播放一次可选 Ciallo 提示；默认关闭，每根鱼钩去重。

### 地图与视觉辅助

- Dwarven Mines 地图使用连续的大致 X/Z 投影，刻意忽略 Y 与计分板子区域；The Mist 上方桥梁不会再切层或让指针消失。
- 三层 Glacite 地图按高度选择。
- 可选 Fairy Soul 路标、Ender Dragon 轮廓、Beeheemoth 辅助、Lasso REEL、Warden 就绪、Tree Gift 等纯客户端提示。


## 安装

| Minecraft | Fabric Loader 最低版本 | Fabric API 最低版本 | 安装 JAR |
| --- | --- | --- | --- |
| 26.2 | 0.19.3 | 0.154.2+26.2 | `QCloudy_Addition-0.3.13+26.2-Release.jar` |
| 26.3 | 0.20.1 | 0.166.2+26.3 | `QCloudy_Addition-0.3.13+26.3-Release.jar` |

两个版本均需要 Java 25，Mod Menu 可选。用匹配当前 Minecraft 版本的安装 JAR 替换 `mods` 中的旧版 QCA。每个实例只保留一个版本，`-sources.jar` 仅供查看源码，请放在 `mods` 之外。

使用 `O`、Mod Menu、`/qca` 或 `/qc` 打开 QCA。`/qca`、`/qc`、`/qshard`、`/cake` 与 `/centurycakeeffect` 都是本地客户端命令。

## Release 更新提醒

Beta 0.3.10 是首个公开包含此检查器的版本。Release 更新提醒永久开启，不属于任何设置卡片。Alpha 构建绝不会访问更新地址；Beta 与 Release 构建会在第一次进入世界后异步检查，每个客户端进程最多向 QCloudy 稳定版 Release manifest 发送一次 HTTPS 请求。只有比本地基线更新、且包含当前 Minecraft 版本精确 JAR 的稳定 Release，才能触发一次 Toast 和一条本地聊天消息；Alpha 与 Beta 绝不会作为更新目标。消息只链接到 QCloudy 下载页与更新日志页。QCA 不会下载、安装、替换或启动模组文件。

请求不发送 Minecraft 用户名、UUID、服务器地址、Profile、模组列表、玩法数据、遥测标识、Token 或 Cookie。普通 HTTPS 仍会让网站服务器看到连接 IP 与 `QCloudy_Addition/<版本>` HTTP User-Agent。网络或校验失败会静默停止，本次客户端进程内不会重试。

## 纯客户端边界

QCA 读取客户端已经收到的 Tab/计分板/聊天/标题文字、已打开菜单、本地背包、已加载实体/方块，以及发送到固定转换数据源的有界 Dungeon 新成员与 Shard 价格请求。它不会自动移动、点击、战斗、钓鱼、捕捉、Fusion 或循环重连；也没有遥测、自动下载/安装更新器或隐藏区块请求。模组中没有客户端 Hypixel API Key，也不会直接请求需要认证的 Hypixel Profile 路由；只使用固定 `https://api.qcloudy.net` 路由（禁止跳转、限制响应大小）、官方 Mod API 的 Hello/Location 与仅供入队判定的 PartyInfo，以及上面披露的稳定版 Release manifest。Dungeon 请求会让 QCloudy 服务器看到连接 IP、QCA User-Agent、新成员名称与可选发布/排队楼层，但不会发送 Minecraft 会话凭据、服务器地址、模组列表、聊天、坐标、Cookie、队伍成员表或遥测标识。单独选择开启的入队规则是原本手动移除边界的明确例外：确认 FAIL 且全部最终保护通过后，可以向 Minecraft 服务器发送一次 `party kick <已校验新成员>`。

终端中键开关只替换合格的玩家亲自点击，沿原版容器路径发送一次点击；不选答案、不判断 Melody 时机、不连点。

永久可用的本地 `/th` 与 `/helia` 只会在玩家输入这些快捷命令时发送 `warp torrhus` 与 `chapter torrhus`；Century Cake 续效果操作只会在玩家点击对应聊天操作时发送 `visit northwestcloudy`。另外，玩家单独开启的组队/聊天工具可以在各自总开关、子开关、发送者范围、精确解析、玩家解析与冷却门控全部允许后，发送文档列出的 Party、私信、Stream、坐标、地牢与 Kuudra 指令。这些工具不会模拟点击、移动玩家或使用物品。

## 兼容性与免责声明

QCloudy_Addition 不依赖 SkyHanni、Skyblocker、Firmament、BabyZombieAddons、Feesh、JEI 或 Mod Menu。可选适配器使用能力探测而不是精确版本白名单，但这无法让未公开的第三方内部结构变得稳定；无法安全识别的结构会被跳过。

使用任何 Minecraft 模组均由玩家自行承担风险。QCloudy_Addition 是独立社区项目，与 Hypixel Studios、Mojang Studios 或 Microsoft 无隶属或背书关系。

- 官网：[qcloudy.net](https://qcloudy.net/)
- 下载：[qcloudy.net/download](https://qcloudy.net/download/)
- 源代码：[GitHub](https://github.com/northwestcloudy/QCloudy-Addition)
- 问题反馈：[GitHub Issues](https://github.com/northwestcloudy/QCloudy-Addition/issues)
- Wiki：[GitHub Wiki](https://github.com/northwestcloudy/QCloudy-Addition/wiki)
