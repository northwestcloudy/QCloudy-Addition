# QCloudy_Addition 功能说明

**0.3.13 Release** 面向 Minecraft 26.2 和 26.3。Java、Fabric Loader 与 Fabric API 的最低版本见[安装说明](../README_zh_CN.md#安装)。

## 狼 Slayer

打开左侧菜单的**「Slayer → 狼 Slayer → Wolf Slayer辅助」**，用一个开关控制三种高亮。新配置默认关闭。狼 Slayer 没有独立的 HUD 或布局入口。

**升级旧配置时**，只要原先任一高亮生效，就会开启整项辅助。原先只开 Boss 高亮的玩家也会启用附身判断。旧总开关已关闭或只开过 HUD 时保持关闭。

- **本人 Boss** 的名牌与本人归属标签唯一配对后，可见本体会染上青色并显示亮青色轮廓。召唤狼的重复署名不会单独触发高亮。计分板仍显示 `11/45 Kills` 时不高亮附近的狼。
- **Sven T5 P1**（40M < HP ≤ 60M）中，玩家可见的 Packmaster Soul 明确滑向一只符合条件的 Alpha Chief 时，只给目标加轮廓。Boss 隐身后以唯一的实际落点为准，再给确认的附身狼染上青色并加轮廓。
- **Sven T5 P2**（20M < HP ≤ 40M）仍每 tick 单独比较本人已绑定 Boss 与本人可见候选狼的位置，并保留公开线索判断。P1 预判不会决定 P2 选中谁。血量降到 20M 或以下时只高亮可见本体。

**蜘蛛腰带（The Primordial）** 可连续触发结茧。QCA 在最近 15 秒内确认过本人的狼 Boss，且收到结茧专属提示时，才会清除旧高亮并进入 `COCOON_WAIT`。每次最多等待 15 秒。即使任务跳过刷怪阶段，只要确认同阶新 Boss 的可见本体与本人名牌匹配，就会恢复追踪。普通击杀后旧 Boss 不会重新亮起。

**使用隐身 Boss 的位置判断附身有服规风险。** 使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。QCA 不显示隐身本体或坐标。检测到部分遮挡时暂停整圈原版轮廓，露出的毛皮仍可着色。

使用 `/qcawolf status` 可查看任务阶段和当前 P1、P2 的状态。战后在同一世界用该命令可查看最近四轮 P2 的选中时间、依据、漏选和绘制情况。下次确认战斗或切换世界会清除上一场记录。见[离线验证记录](WOLF_SLAYER_OVERHAUL_zh_CN.md)。Hypixel 正式服的收包时序仍待验证。

## 统一设置与 HUD 控制

> **注意：**统一设置编辑与统一 HUD 编辑仍是概念测试，默认关闭且尚不稳定。第三方模组更新可能使已识别路径失效。请先备份配置、谨慎使用，并在对应模组原生编辑器中核对写入结果。

### 终端中键点击

独立开关位于“地牢 → 终端 → 终端中键点击”，默认关闭，不依赖 Dungeon Quick View。已确认 Hypixel SkyBlock 且实时计分板证明当前为 F7/M7 后，使用完整标题与格数识别真实 ChestMenu：Order、Name、Panes、Same Color/Rubix、Melody 的上方有物品格子在空光标时将普通左键替换成一次中键；Color 保持原样。右键、Shift 点击、背包格子与拖拽不转换。玩家决定每个点击位置和 Melody 时机，功能不解谜或连点。自定义 Terminal GUI 不属于本次原版容器路径；未进行实服验收或承诺所有 Mod 兼容。

### SkyBlock 0.27.2 新增适配

- **Island Weather HUD：**结合计分板天气图标与当前岛屿识别天气，支持 11 个天气岛。图标短暂闪烁时保留已观察状态，持续 15 秒未收到有效图标后清除；换岛或换世界立即清除。未知、跨岛及冲突图标不创建天气，Glacite Mineshaft 排除。图标不提供倒计时；既有明确剩余时间文本支持保留。
- **Safari Eagle：**Safari Dashboard 只显示从 Safari Essence Shop 或限定 Safari Widget 直接观察到的解锁、在场与品质。不会把附近任意 Eagle 归属给本地玩家。
- **宠物与 Hunting 数据：**Pets 菜单收到的 `petInfo` 提供权威品质和 UUID；SPECIAL/VERY_SPECIAL Phoenix 不借用旧颜色经验曲线，Precursor Drone 按实例隔离，内置 Contraband、Grungle、Mining Off Camera 三种 Drone Mod。Mango Dye 可作为独立 Tree Gift 奖励开关，生物等级只接受严格行首 `[Lv N]`。

QCA 以功能为中心，统一显示自身以及已安装 SkyHanni、Skyblocker、Firmament、BabyZombieAddons、Feesh 中能够安全识别的设置。**通用 → 兼容模组** 现在与其他下级组一样默认收起；展开后会显示两个独立总开关：**管理其他模组功能设置** 只控制第三方功能设置的探测/编辑，**管理其他模组 HUD** 只控制第三方 HUD 的探测/编辑；两者均默认关闭，且不影响 QCA 自身内容。每一次提供方扫描都必须经过第二次确认：首次开启没有有效会话快照的编辑器，以及每一次点击 Refresh，都会先显示对应设置或 HUD 范围的确认窗口。取消首次确认会保持开关关闭；取消 Refresh 会保留当前有效快照；重启后恢复为开启的开关不会静默扫描。确认后才会打开实时进度页。设置页只显示设置数量，HUD 页只显示 HUD 数量；未安装模组不会显示。Refresh 期间继续使用上一份有效结果，直到新结果完成并校验后才替换；扫描运行时 Refresh 不可点击；两个开关都关闭时会取消任务并释放快照。提供方版本号不作为白名单，仍兼容的已识别能力会保留，变化分支会逐项跳过。一级分类按 **通用、地图、物品与菜单、战斗、地牢、Slayer、挖矿、种地、砍树、钓鱼、狩猎、Rift、活动** 排序，但侧栏只显示当前至少拥有一个 QCA 或已发现提供方功能的分类。Safari 归入狩猎，Garden 归入种地，Crimson Isle/Kuudra 归入战斗；钓鱼提示使用“咬钩提示”下级组。所有可折叠下级组均默认收起，一个完全相同的功能只有一张卡片。

扫描分散到多个客户端 tick，并可视化提供方检测、读取、分类、校验、当前内容与最近活动。提供方原生路径和已验证规则优先，只有仍未分类的元数据才进入固定权重的本地分类器；置信度不足则继续保持未分类。分类器不能合并功能、选择提供方、关闭功能、移动 HUD 或写入任何数值。

共享功能右键二级菜单的第一项用于选择提供方。开启统一卡片时，会启用所选实现，并只关闭其他兼容提供方中完全等价的实现。通过适配器安全检查的布尔、枚举、有边界数值、位置与缩放设置可直接编辑，并经对应模组原生保存路径落盘。启用独立 HUD 总开关后，QCA 的“编辑 HUD”也会显示已启用、已选择提供方的 HUD，松开鼠标时才提交原生位置/缩放。QCA 仍可独立运行。

**Feesh：**QCA 在不依赖 Feesh 的前提下识别其实时 Kotlin 设置访问器与 Overlay 注册表。只有能够安全写入的设置会被分组；含义不明确或复合控件继续留在 Feesh，并进入缺失报告。只有已启用、条件成立且确实存在内容的 Feesh Overlay 才会进入“编辑 HUD”，其锚点位置、缩放和对齐通过 Feesh 自己的持久化路径保存。

**兼容性缺失报告**是 **通用 → 兼容模组** 下的一张独立只读卡片，不属于功能，没有开关或启用条。鼠标左键或右键都会读取最近一次完成的扫描快照，只把“已明确识别但无法统一管理”的内容按提供方分组，并在适用时标记 `[设置]`、`[HUD 编辑]` 和分类状态。能正常工作的功能不会出现；已识别的复杂或变化结构可以进入报告，但对完全未知的未来结构不会编造名称。

所有 QCA 自有设置界面都使用有边界的响应式布局。Shard 详情在独立滚动的信息区下方预留固定设置栏；Planner 控件在碰撞前重排；窄设置界面使用单列；Fusion Lines 扩展为可滚动画布。长文字只在真实可用范围内适配，裁剪区域外的行不会保留不可见点击范围。自身还带下级编辑页的布尔项会在可视化开关旁显示本地化“右键打开编辑”提示；左键切换开关，右键进入编辑页。

## 1. 地图

### 1.1 矮人矿洞地图

**目的：**在不展示实时隐藏地形的前提下，降低矮人矿洞复杂立体路线的认路成本。

**功能：**仅显示一层简化总览图，以 12 个独立区域块呈现主要区域。区域顺序与大致范围依据公开路线节点，具体美术与拓扑布局为原创；区域按属性配色，粗边界在 HUD 缩放后仍清楚，标签使用 Minecraft 内置位图字体。所有点位固定保留 Hypixel 英文原名，不随 QCA 界面语言翻译。旧版密集路线网已移除。

**玩家箭头：**每帧使用同一套连续的大致映射，把本地玩家 X/Z 放到整张背景上，并用 yaw 控制朝向。投影既不接收 Y，也不接收计分板子地点，因此位于 The Mist 上方的桥梁会与下方空间共享同一个总览点，不再被强制跳到另一个分区。背景是模组内置的示意 PNG，并非精确测绘图。

### 1.2 冰川隧道分层地图

**目的：**正确表达不同高度互相重叠的路线，而不是用一张平面图混在一起。

**功能：**在低层（`Y ≤ 126`）、中层（`126 < Y ≤ 143`）和高层（`Y > 143`）三张图片间切换。所有图片均使用 X `-131..130`、Z `181..485`，切层时箭头不会跳位；非当前层路线会以低亮度保留作参照。英文点位标签在生成阶段自动避让，防止相邻地点文字重叠。

### 1.3 Fairy Soul 点位

打开「地图 → 点位 → Fairy Soul 点位」，即可在当前岛屿看到粉色光柱。五个岛共用一个开关，默认关闭。0.3.13 正式版支持 Torrhus Canyon（12 个）、Critter Safari（4 个）。**0.3.14-alpha1+26.3** 新增 Hub（81 个）、Golemforge（15 个）和 Deep Caverns（22 个）。

收到服务器「找到」或「已找到」的确认后，QCA 会为当前 Profile 隐藏对应光柱。以前收集过但仍显示的点位，可以再点击一次让服务器确认。QCA 不会自动点击或查询历史收集进度。

## 2. 挖矿

### 2.1 任务与三种粉尘追踪

**目的：**无需一直按住 Tab，也能查看挖矿任务和三种粉尘。

**功能：**每秒读取一次客户端排序后的 Tab 行，将 `Commissions:` Widget 中的内容显示为“完整任务名＋独立进度条”，不再使用省略号。进度条宽度跟随当前最宽的完整任务名，同时受紧凑最小值和面板边界限制，并保证完整进度数值有足够空间。测宽使用当前真正启用的普通/粗体样式，避免粗体穿出进度条或 HUD。进度条默认显示一位小数百分比，可在功能二级设置中切换为“当前数值/目标数值”。客户端直接收到的 `x/y` 数值拥有最高优先级；只有百分比时，才按当前矿区已记录的任务目标换算，未来未知任务继续显示百分比而不猜测目标。`Powders:` Widget 会解析为秘银、宝石和冰川粉尘；某些区域不再显示粉尘 Widget 时，保留本次游戏最后收到的数值，从未收到则显示 `—`。

**地点：**矮人矿洞、水晶矿洞、冰川隧道和 Glacite Mineshaft。地点只依据带地点标记的计分板行和明确的官方子区域名称判断。

**当前 HOTM 配置：**默认开启且可独立关闭。QCA 只读取 `Heart of the Mountain Slot` 菜单中的 `SELECTED` 标记，或 Loadouts 物品说明中客户端已收到的 `Current:` 行，缓存玩家可见的原始名称并显示为 `HOTM: <名称>`；不会为了获取它发送命令或点击菜单。

## 3. 钓鱼

### 3.1 钓鱼上钩提示音

**目的：**在不自动执行钓鱼操作的前提下，把 Hypixel 短暂的收杆窗口变成清楚的声音提示。

**功能：**开启后，QCA 优先使用直接归属于本地玩家、已经加载的 Fishing Hook。玩家真实使用钓竿后，还可以在有限的 40 tick 窗口内关联一根新加载但 owner 为空的鱼钩，使 Hypixel 岩浆钓鱼也能收到同样提示；抛竿前已存在的鱼钩和明确属于其他玩家的鱼钩都会被排除。选中鱼钩周围四格内，仅当存在“实体不可见、名称可见、收到的名称精确等于 `!!!`”的 ArmorStand 时，才播放一次提供的 Ciallo 提示音。客户端会在原版应用每次 ArmorStand 名称元数据后立即检测，并保留普通 client tick 扫描作为兜底。持续存在的标记无法通过任一路径重复播放，收杆也不会在 `!!!` 消失前重新打开播放门；只有确认的新抛竿或鱼钩消失才会为下一次提示重新待命。功能位于独立一级“钓鱼”分类，默认关闭，拥有独立的 0–100% 连续音量滑块，默认 64%。

**安全边界：**检测器只读取已加载客户端实体与客户端已经收到的实体元数据，并观察玩家真实使用钓竿的动作，不取消也不替换该动作。较大范围的鱼钩查找仅在短关联窗口内或已关联回退鱼钩仍加载时运行；空闲状态不会每 tick 扫描鱼钩。它只播放模组资源包内的 OGG，不收杆、抛竿、点击、转向、移动、切换物品，也不发送数据包、聊天或命令。

## 4. 砍树、狩猎与 Safari

设置界面让每项功能只有一个归属：**砍树**包含 Torrhus Chapter/资源、Tree Critter 计时、Miria Contest、Benefactor 与 Tree Gift；**狩猎**包含 Beeheemoth、Lasso REEL、Critter 行为辅助，并提供唯一的可折叠 **Safari** 下级功能组，其中包含 Cold、Doomspiral、Critter 高亮、Dashboard、Critterdex、Sparkling、Floor Drop/Quest Item、Wumpa、Snoozle 墙体覆盖与 Safari Belt。跨岛 Fairy Soul 点位只存在于“地图”。每张功能卡只声明一次，不会出现在多个分类中。

### 4.1 Helia Chapter 与 Torrhus 资源

**目的：**把当前 Torrhus 目标和相关资源集中到同一个清晰面板。

**功能：**仅在带地点标记的计分板行属于 Torrhus Canyon 或官方子地点时，读取客户端已经收到的计分板与 Tab 文字，并把两者作为独立的有限来源解析，避免较后的 `SB Level` 分数串到前面的 Helia 标题下。玩家已经打开菜单时，会识别真实 `Helia's Chapters` 总览中的 `Tasks completed` 和章节详情物品中的 `Progress`，不点击菜单；短时间内分行收到的 Chapter 聊天状态也会在有限窗口内合并。已确认的 Chapter/资源状态用 Minecraft 账号 UUID 与客户端明确收到的 SkyBlock Profile 名称作为键（尚未收到时使用该账号自己的 fallback），进入 Profile 时载入，且仅在解析值实际变化时写盘。重复出现的 Tab、计分板和菜单快照一律作为绝对值，不会反复累加；只有格式明确的聊天获取提示才做增量更新。收到新 Chapter 后会清除上个 Chapter 的旧任务/进度，旧配置误存的非 Chapter 任务也会在载入时清理。默认显示当前 Chapter、完整任务名、准确收到的进度、Forest Whispers、Desert Whispers、Forest Essence、Safari Essence、Sweep 和 Forest Fortune；Safari Essence 只在这里显示。长任务会换行，绝不显示省略号。

**Tree Critter 计时（默认开启）：**采用与 SkyHanni 获取砍树进度相同的被动思路，只扫描客户端已经渲染的实体显示名称。最近一棵已加载 Tree Protection Order 出现严格匹配的 `Critter in: <时间>` 时，把服务器实际时间加入同一个综合 HUD；名称牌消失、离开 Torrhus 或关闭功能时，此行同步消失。QCA 不猜测玩家用了哪个 Pot，也不另起一个可能漂移的本地时钟。当前本地物品仓库收录 Fun-Sized Pot of Honeycomb（60m）、Family-Sized Pot of Honeycomb（30m）、Jumbo Pot of Honeycomb（15m）与 Behemoth Pot of Honeycomb（立即出现）。直接读取服务器最终名称牌，也会自然包含 Honeycomb Artifact 的 15% 加速、Honey Serendipity 立即吸引、其他玩家的 Order 与未来新增 Pot。

**Beeheemoth 辅助（默认开启）：**使用指定 BabyzombieAddons 中相同的窄范围特征：客户端已经加载、实体 scale 与 9.0 的差小于 0.01 的 Bee。QCA 把该实体加入原版轮廓路径；默认黄色轮廓可以通过统一 RGB/HSV 选择器与预设完全自定义。首次看到新 UUID 时，把首次观察到的方块记录为固定黄色信标位置。玩家进入 10 格半径、客户端收到本人精确的 `CAPTURE! You caught ... Beeheemoth ...` 确认，或者实体消失/已被抓走，都会为该实体永久关闭光柱。已加载实体 12 格内的 Bee 系声音以及实体消失后三秒内最近位置的捕捉声音使用独立音量控制，默认开启、64%；无关的普通 Bee 声音原样返回。实体消失时轮廓自然停止；不会选取目标、攻击、点击或交互。

**Lasso REEL 提示音（默认开启、64%）：**沿用 SkyHanni 的关联方式，不扫描任意 `REEL` 文字。先要求一个已收到的 Leashable 实体确实拴在本地玩家身上，再只接受其预计名称牌位置两格内的精确 `REEL` ArmorStand。状态首次变为 REEL 时播放一次本地提示音；名称牌持续存在不会每 tick 重播，离开状态后才允许下一次正常提示。音量使用 0–100% 连续滑条，并继续受“通用”预警总静音控制。

### 4.2 Miria Contest HUD

读取客户端收到的 `Miria's Contest` 计分板/Tab 区块，包括 `COMMON with 151` 与 `Uncommon requires +99` 这类实时档位行；只在综合 Hunting HUD 中显示下一档、准确差值和预计 Safari Ticket。右侧计分板注入已经删除；竞赛倒计时也不解析、不重复显示，因为计分板本身已经提供。

### 4.3 Critter 行为辅助

只使用本地可见的自定义名称 Critter 与玩家自身移动。Blue Jay 与 Goldolot 在玩家手持已收到的 Lasso/Fishing Net 时显示 Wiki 记录的 8 秒/5 秒静止倒计时；Dustybit 与 Hideonsun 显示四次跳跃/三次弹射物回击提示，并在客户端名称或消息包含进度时显示准确数值。所有提示都在屏幕中央弹出；此功能有独立音效开关与音量设置，同时仍受“通用”总静音控制。收到精确的 `CAPTURE! You caught ...` 服务器确认后，只对这只已捕捉 Critter 的名称暂停三秒行为提示，避免已移除实体或替换名称牌 UUID 重复触发；不同种类仍可立即提示，三秒后仍真实存在的同种目标会正常恢复。每种 Critter 可单独关闭；不会自动瞄准、移动、用工具或捕捉。

### 4.4 Benefactor 与稀有 Tree Gift

Benefactor HUD 合并玩家自己的有限 Tab/计分板、已经打开的 Forest/Desert Temple 菜单，以及准确收到的 `BENEFACTOR: You donated ... will receive ... +Nd!` 消息。状态、多日剩余时间、寺庙对应效果和捐赠信息按账号/Profile 保存；重复的绝对倒计时不会延长时间，同一寺庙的新捐赠按收到时长累加，切换寺庙会改用新寺庙时长，新捐赠也不会被短暂未刷新的旧菜单清除。四项默认开启；状态变化与最后 30 秒使用统一中央提示。

Tree Gift 不再错误限制于 Torrhus，同时监听正常显示的游戏聊天，以及被兼容聊天压缩模组取消显示但客户端已经收到的原始游戏聊天。精确的本人 `+N rewards gained! (hover)` 仍只允许解析同一组件自带的 `SHOW_TEXT`。独立 `BONUS GIFT` 百分比行和精确 `A <名称> fell from the Tree!` 行，只有在 15 秒、64 字符边框限定的同一 Gift 区块同时出现 `TREE GIFT`、本人 `You helped cut ...` 贡献和本人奖励汇总后才有效；每个区块内去重。附近玩家的单独公开行、Lasso 捕捉文本或不完整区块都不会触发。Firefox、Groundhog、Drybark、Puck、Grizzly Bear、Signal Enhancer、Chameleon Shard、Hummingbird Shard、Dreadwing、Enchanted Book (Karma I) 与 Mango Dye 默认全部开启且可分别关闭。

### 4.5 Safari Run Dashboard 与 Critterdex

进入 Critter Safari 后开始本地计时。综合 Hunting HUD 统计本轮 Shard 数量、本轮时间和 Ticket Tier，不再重复已有的 Safari Essence 显示；并按官方 37 种 Critter 显示 Cavern、Forest、Haunted、Icy 四区进度。当前 Biome 的已捕捉/缺失名称会完整换行显示，其余各行默认开启。Loot Share 会计入 Shard 统计，但不会错误地标记为玩家亲自捕捉。

### 4.6 Sparkling、Floor Drop、Quest Item 与 Wumpa

- **Sparkling Critter：**识别官方生成聊天和可见 `SPARKLING` 名称，显示中央标题、Biome、独立音效与可选原版轮廓；全部默认开启，轮廓使用完整 RGB 选择器。
- **Floor Drop 与 Quest Item：**每秒在横向 10 格、纵向 3 格的有限范围内检查 Safari Floor Drop 使用的 String/tripwire 方块，首次出现时中央提示并显示最近距离；同时列出玩家本地背包实际持有的官方 Quest Item。不会请求区块或交互方块。
- **Wumpa：**综合 HUD 会完整列出寒冷区八个非 Wumpa 前置 Critter：Billygoat、Mantis Shrimp、Nozzlenose、Polaris、Shuddersquid、Strongarm、Tepid、Troodon，并逐项显示绿色勾或红色叉及准确的 `n/8`。玩家本人的锚定捕捉确认与收到的 `LOOT SHARE ... catching a <Critter>` 队友确认都会更新本次组队遭遇的前置；Loot Share 仍不会污染单独的本人 Critterdex。Wumpa 一旦生成，八行清单会折叠为 `Wumpa：已生成` 与实时阶段。达到 8/8 时通过现有 Wumpa 专属 64% 音量通道只弹出一次中央提示；官方巨大脚步/awoken 消息共用同一轮去重状态。本地运动与路线改为跟踪 Wumpa 名称附近真正的 Ravager 身体，不再跟踪 Armor Stand 名称载体，并用短暂的移动/静止确认避免单 tick 抖动。实验性红线仍默认关闭，只投影当前水平移动到本地第一个碰撞点，不控制玩家或投掷 Critter Capsule。
- **Snoozle 可撞墙覆盖（默认开启）：**每秒只扫描附近已经加载的方块，寻找同时包含 Wiki 明确记录的 `Cobbled Deepslate` 与 `Tuff` 的小型连通墙体，并只覆盖与空气相邻的表面；过大的自然地层和单一材质区域会被拒绝。默认绿色，二级设置使用统一 RGB/HSV 选择器。不会点击、修改或向服务器请求方块。

### 4.7 Cold、Doomspiral 与 Critter 高亮

- **寒冷值安全预警（默认开启）：**只解析客户端收到的 `Cold` 数值，默认高于 80 第一次预警、高于 90 第二次预警；两项都可用滑条调整且会保持第一档低于第二档。首次收到严格高于第一档的数值时，会立即遍历客户端已加载区块中少量 Block Entity，选择最近的普通/灵魂篝火显示红色信标；需要期间每 40 个客户端 tick 刷新一次最近结果，下一次收到的 Cold 一旦下降立即关闭。不会请求区块或移动玩家。
- **Doomspiral 条件预警（默认开启）：**有限本地背包扫描发现至少 4 个 `Soothing Incense` 时中央提示一次；4 个是 Wiki 明确记录的召唤需求，数量降到 4 以下后才重置提示。
- **Warden 可抓捕预警（默认开启）：**只观察 Doomspiral 场地区域内客户端已经加载的 Warden。按照指定 BabyzombieAddons 的实现，以 140 个客户端 tick 加收到的玩家延迟补偿判断冷却，并排除 emerging/digging 姿态；每个实体只在“未就绪→可抓捕”时显示一次中央大字与独立的默认开启 64% 音效。140 tick 是指定参考模组的实现阈值；Wiki 对 Doomspiral 的说明是逃出 Capsule 后约五秒的 Enraged/不可抓捕阶段。
- **Safari Critter 高亮（默认开启）：**按对应 Shard 的官方品质标准颜色为本地可见的真实 Critter 实体添加原版轮廓；内置表覆盖全部 37 种。由于当前渲染版本无法稳定把 Armor Stand 支架身体与装备的捕捉模型分开，普通与 Sparkling 两条高亮路径都会明确排除 Armor Stand 捕捉道具。这一安全兜底会避免捕捉时出现细长支架轮廓；真实的非 Armor Stand Critter 仍使用品质色或单独设置的 Sparkling 颜色。不会修改实体数据。

### 4.8 Safari Belt 物品提示

仅当物品 ID 精确为 `SAFARI_BELT` 时，嵌入本地观察到的四区 Safari Milestone 等级。共享解析器同时支持合并行和 `Cavern Milestone` 加 `Current Level: IV` 这类标题/lore 分行格式，忽略未解锁要求和捕捉进度分数，并对重复条目取最高确认值。等级按 Minecraft 账号/SkyBlock Profile 分开保存，只有从玩家已经打开的 Safari Milestones 菜单或收到的物品说明观察到更高等级时才更新。属性值只重复物品实际说明中的数值，避免在 Wiki 表格与物品显示可能不一致时猜测 Sweep 总值。Milestone 与属性区均默认开启且可分别关闭。

### 4.9 中央预警样式

全部 Hunting 预警/提示使用原版屏幕中央标题与副标题。Critter Behavior、Benefactor、Tree Gift、Sparkling、Floor Drop、Wumpa、Cold、Doomspiral 与 Warden 就绪分别拥有独立音效开关和 0–100% 音量滑条，全部默认开启并为 64%；“通用”分类只提供总静音。持续存在的实体、名称或 Tab 行会去重，不会每 tick 重复播放。

### 4.10 手动重连

“通用”分类中的默认开启功能会在 `DisconnectedScreen` 加入一个原版宽度的“重新连接”按钮。正常 `ConnectScreen` 尝试开始时，QCA 记录本次客户端运行中的地址、显示名称、服务器类型与资源包偏好，因此首次连接失败和后续断线都能保留目标。玩家点击后只创建一次新的原版 `ServerData` 并发起一次正常连接；没有倒计时、后台重试、循环、自动加入、聊天或命令。

## 5. Crimson Isle

### 5.1 阵营任务追踪

**目的：**无需一直按住 Tab，也能查看岛上的已接阵营任务。

**功能：**仅当地点被识别为 Crimson Isle 或其明确子区域时，读取客户端已经收到的 `Faction Quests:` Widget。每条符合固定格式的行会完整保留服务器的 `✖`/`✔` 状态、任务原名和可选 `xN` 需求；未知行也按收到的原文显示，不推测隐藏进度、不翻译游戏名称。该功能可独立开关，并与不可能同时加载的挖矿任务 HUD 共用外观和位置。

## 6. 战斗

### 6.1 末影龙高亮

**目的：**在 The End 战斗中更清楚地追踪快速移动的大型末影龙。

**功能：**仅当客户端解析到 The End 或 Dragon's Nest 时，在原版实体渲染状态末尾设置末影龙轮廓色；完整 RGB 颜色选择器和预设色位于该功能的二级设置页。不会修改实体数据、碰撞箱、移动、瞄准或战斗输入。

### 6.2 Power Orb 与 SOS 消失提醒

**目的：**让临时战斗辅助 Deployable 到期时能够立刻被看见。

**功能：**精确匹配客户端收到的本人 Radiant、Mana Flux、Overflux、Plasmaflux Power Orb 消失聊天行。Warning、Alert、SOS Flare 使用确认后的本地生命周期：使用精确 Flare 道具后，必须紧接着匹配成功放置音效，才会启动三分钟计时。重新放置会从最新确认时刻重新计算完整三分钟，并使旧到期时间失效。空气使用和对方块使用路径都会被读取；如果使用回调漏失，只有在本地玩家仍手持已知 Flare 且匹配到精确放置音效时才会恢复确认。放置失败、实体卸载、换世界、距离与增益范围都不会制造错误到期提醒。结束时以红色中央大字显示 `<Deployable Name> Despawned!!!`。Power Orb、Flare、中央大字、音效和 0–100% 音量可分别设置；功能与音效默认开启，音量默认 64%。

## 7. 宠物

### 7.1 当前宠物 HUD

**「物品与菜单 → 宠物 → 当前宠物 HUD」** 显示出战宠物及升级进度，默认开启。

**功能：**严格匹配召唤、收回和 Autopet 提示，并每秒解析 `Pet:` Tab Widget。QCA 只用已验证 Profile 构造普通 player head，不复用完整 Pets-menu ItemStack。收到的 `petInfo` 提供权威品质与具体 UUID：SPECIAL/VERY_SPECIAL Phoenix 保持区分但不虚构经验曲线，Precursor Drone 配件按 UUID 隔离，UUID 未知时只保留本次会话。模组内置 88 个基础 Profile、352 个皮肤 Profile、5,422 条仅限宠物的当前/动态纹理映射和 90 个配件定义，其中包括三种 Drone Mod；动态变体按最长真实皮肤家族前缀归属。运行时不下载纹理，也不要求安装 Firmament。宠物文本完整测量，不使用省略号；到满级进度在满级或没有受支持品质曲线时隐藏，不影响配件行。配件默认“图标＋名称”，也可只显示图标或名称。

**进地牢时**，即使 Tab 没有宠物栏，QCA 也会保留同一 SkyBlock 档案的出战宠物。确认进入 SkyBlock 后，转场期间收到的近期 Autopet 提示会生效。若玩家已打开 Pets 菜单，QCA 也能从中识别唯一确认的出战宠物。断线、离开 SkyBlock 或换档案会清除实时状态。

**重回同一局地牢时**，若 QCA 已在该局确认过出战宠物，同一账号可自动恢复最近 10 分钟内的本地记录，HUD 标注为**「宠物（重连缓存）」**。Dungeon Hub、其他地牢实例和已知不同档案不会共用该记录。实时 Tab、Autopet 或明确收回宠物的提示优先。无需打开 Pets 菜单，QCA 也不会替你切换宠物。

## 8. 物品与菜单

### 8.1 Century Cake 效果过期提醒

**目的：**用一个清楚的总开关管理全部长时间 Century Cake 加成和真实到期时间，而不是制造 20 个分效果开关。

**功能：**一个默认开启的总开关控制全部受支持蛋糕效果。追踪器只接受两种客户端真实消息：首次生效 `Yum! You gain <加成> for 48 hours!`，以及刷新 `Big Yum! You refresh <加成> for 48 hours!`。匹配前会规范化 Hunting Fortune 等数值中附带的私用区属性图标。有效消息会以绝对时间记录真实世界 48 小时到期点，因此离线时间也继续计算。`/cake` 与 `/centurycakeeffect` 打开仿原版 `/effects` 的本地界面，显示全部 20 个蛋糕头像、加成、品质、状态和剩余时间。单个过期显示中央大字和 `[QC] Century Cake <Effect> Expired! Click Here For Cake Eating`；同一次检查发现的多个过期会合并成一条数量提醒。带下划线的链接只有在玩家点击后才发送精确 `/visit northwestcloudy`。独立本地音效默认开启且为 64%。

### 8.2 Attribute Shard Fusion Guide

**目的：**直接回答“这个 Shard 用哪两个 Shard 合成”和“这个 Shard 能继续合成什么”，无需离开游戏，也无需猜测有顺序区别的配方。

**功能：**打开受 JEI 信息结构启发的浏览器，读取模组内置、完全离线、严格包含 324 个当前 Bazaar Shard 的目录，其中新增 C48 Chocobun、R28 Folf、L52 Flora 与 U73 Packrat。搜索支持原始英文名称、Shard ID、属性/效果、品质、分类、家族、Skill、生物类型或获取文字。**详细信息**显示经审核的效果与获取方式；**合成来源**列出全部有序输入组合；**可合成内容**列出包含所选 Shard 的组合与候选输出。Packrat 保留已验证的 `SHARD_PACKRAT_SKULL`，但未公开客户端 internal ID 刻意留空。

配方卡保留第一/第二输入顺序，显示两侧各消耗多少、算法真实顺序中的最多三个可选输出，并区分 ID/Chameleon 输出数量 `1` 与特殊规则输出数量 `2`；Pure Reptile 会额外注明随等级从 2% 到 20% 的双倍产出概率。输入数量遵循文档规则：Chameleon Shard 消耗 `1`，Reptile/Amphibian/Elemental Shard 消耗 `2`，其他全部消耗 `5`。

提交的离线快照交叉核对 [Attribute Fusion 规则](https://hypixelskyblock.minecraft.wiki/w/Attribute_Fusion)、[Attributes 表格](https://hypixelskyblock.minecraft.wiki/w/Attributes)、SkyShards/NEU 与 [Hypixel 官方 Bazaar 接口](https://api.hypixel.net/v2/skyblock/bazaar)。Rainbug 继续排除；旧批量生成器在上游补齐全部 0.27.2 字段前不被当作权威。运行时绝不访问 Wiki、Bazaar API、NEU 或其他模组。

324 个目录 ID 都拥有离线生成并随模组打包的对应 Shard 图标，不再使用通用紫水晶占位；若上游游戏外观本来相同，则保留相同图标。客户端在玩家已经打开的菜单或物品栏中收到对应原生 Shard `ItemStack` 后，该物品会优先使用并保留在整次会话缓存中，因此跨 Guide 页面仍以材质包/服务器原生显示为准。QCA 运行时不会下载图标。

Epic 名称使用 Minecraft 深紫色 `§5`，不再使用亮紫/粉色 `§d`；品质、属性、分类、生物类型、Skill 和获取方式均使用对应 SkyBlock/Minecraft 语义颜色。可点击 Shard 文字只有在鼠标悬停于可见文字时才会变深并添加下划线。点击搜索框外、按 `Esc` 或按 `Tab` 会释放搜索焦点；直接点击搜索框即可再次输入。配方输入和候选输出按内容宽度紧凑居中，点击范围与可见图标/文字边界一致，不再使用相隔很远的卡片左右半区。本地 `/qshard [英文查询]`、功能设置中的“打开指南”以及默认未绑定的组合键都只打开本地界面，不发送聊天、服务器命令、数据包、菜单点击或 API 请求。

### 8.2 Shard Planner 与本地仓库

**目的：**把 Guide 的直接配方转化为可执行的多步准备方案，同时保证每一个游戏操作仍由玩家自己决定和完成。

**路线规划：**输入目标 Shard 与数量，再选择 Ironman/Normal 和最快/最便宜。Planner 在有限深度内计算有序直接配方，阻止循环路线；点击 Tree 节点可以查看其他候选配方。结果同时提供完整 Fusion Tree，以及最终需要狩猎、购买、或由现有仓库抵扣的基础材料总数。**Materials Only** 会隐藏 Tree，只显示这些汇总。Tree 只提供信息，不点击 Fusion House、不选择产物、不移动物品。

**成本模型：**最快路线使用打包的基础“每小时 Shard 数量”或玩家为单个 Shard 保存的本地覆盖值，并考虑 Hunter Fortune、本地操作时间与 Pure Reptile 期望。Kraken 可改用 Kuudra Tier、预计通关时间、coins/hour、钥匙机会成本和停顿时间。Normal 最快路线可比较狩猎耗时与价格/coins-hour 换算耗时；Normal 最便宜直接使用价格；Ironman 永远不使用 Bazaar。即使 Pure Reptile 会改善期望成本，材料页面仍显示保守的整数需求。

**市场价格：**QCA 从 `api.qcloudy.net` 读取自己经过转换和大小限制的快照；不要求安装其他客户端模组，也不读取 SkyHanni、Skyblocker 或 Firmament 的内部结构。打开 Planner 并加载价格时会进行一次有界异步 HTTPS 读取。Bazaar 获取成本使用 `buyPrice`（立即买入），出售/净值使用 `sellPrice`（立即卖出）。服务器每 60 秒刷新 Bazaar，技术故障时最多提供十分钟且明确标注的旧快照。完整来源表示所需的已发布市场组成均可用；`partial` 表示一个或多个组成已过时或不可用，但仍有部分可用价格。没有可靠价格的单个物品保持 `unknown`，未知、畸形或非正数值都会省略，绝不改成 0。Ironman 仍然完全不使用 Bazaar；服务不可用时，全部离线、速率、配方、详情、线路和仓库功能继续可用。

**仓库：**只有玩家亲自打开客户端已经收到、标题为 `(页数/总页数) Hunting Box` 或 `Hunting Box` 的菜单时，QCA 才读取可见 Shard 的物品 ID 与精确 `Owned: N Shards` lore，并按当前本地 Profile 保存该页面。它不会发送 `/hb`、翻页、点击槽位或推断未打开页面；菜单切换时的空帧也不会清除已有快照。Planner 可用保存数量抵扣当前路线；Warehouse 页面显示上次观察时间，并提供纯本地清除按钮。

**其他页面：**Recipes 可分别输入输入/输出条件，筛选直接有序配方。Shards 显示效果、家族、Skill、生物类型、全部打包获取方式、基础速率和玩家可编辑速率。Fusion Lines 绘制所选 Shard 附近的 ID/Special/Chameleon 关系，节点可点击、可拖动，位置保存到本地。目标、数量、模式、目标函数、Materials Only、自定义速率、图节点位置、仓库使用、价格侧选择及 Kuudra 参数均持久化保存。

## 9. 聊天

### 9.1 聊天偷窥

**功能：**当玩家真实按住已设置的按键/组合键且没有打开界面时，QCA 让原版聊天使用前景状态和完整高度；松开立即恢复。按键默认未绑定。偷窥时滚轮默认翻聊天历史，玩家可改为保持原版快捷栏切换。该功能不会发送、复制、打开或修改任何聊天消息。

## 10. 配置与 HUD 外观

按可改绑的 `O` 键，或输入 `/qca`、`/qc`，即可打开唯一的“功能”设置页。只有客户端命令名称未被占用时才注册相应别名；这些本地命令只打开界面，不向服务器发送任何聊天或命令内容。安装 Mod Menu 后也能打开同一个页面。“通用”是第一个分类，其中放界面动画、预警音效总开关和手动重连开关。左键切换功能，左侧蓝条表示开启，右键进入有实际选项的二级设置；卡片与二级菜单都不再重复功能开关。语言开关独立于 Minecraft 全局语言，只改变 QCA 自身文字。

每个 HUD 分别拥有背景透明度/颜色、边框开关/宽度/颜色、标题颜色、粗体、文字阴影和 50–200% 缩放。所有可编辑颜色共用带预设色的 RGB/HSV 颜色选择器，并且每一个背景颜色选择器都有明确的“透明”选项。左下角“编辑 HUD”打开的编辑页只显示当前位置/状态下实际已加载的 HUD；拖住边框或四角即可等比缩放，每个面板右下角有小齿轮。鼠标松开即保存位置和缩放，全部样式持久化至 `config/qcloudy_addition.json`。打开动画默认开启且可关闭。

所有热键都直接在对应功能的二级设置行内捕获，不再打开独立组合键界面。等待输入的行支持键盘键、鼠标 1–5 以及更多 GLFW 侧键，并可同时记录 Ctrl、Shift、Alt、Cmd/Super；按 `Esc`、Backspace 或 Delete 会清空绑定。

永久可用的本地 `/th` 与 `/helia` 没有设置项。只有玩家明确输入时才分别发送精确内容 `warp torrhus` 与 `chapter torrhus`，等同手动输入 `/warp torrhus` 与 `/chapter torrhus`，不会自动触发。

跨度大的数值统一使用拖动条：HUD 透明度与缩放、光标记忆时间，以及传送声音的音量和音调。拖动时连续更新，松开鼠标即保存。边框宽度、任务显示模式和声音预设等少量离散选项仍使用直接循环按钮。

### 10.1 AOTE/AOTV 传送声音自定义

**目的：**允许玩家替换干扰较强的传送声音，但不强制静音传送工具。

**具体功能：**总功能和两种传送类型均默认保留原声。普通传送与 Etherwarp 可分别改为六种本地 Minecraft 预设：紫颂果传送、末影人传送、紫水晶清响、经验球、末地传送门填充或潜影贝传送；每种自定义声音独立保存 10–200% 音量和 50–200% 音调。QCA 只在本地玩家手持 `ASPECT_OF_THE_END` 或 `ASPECT_OF_THE_VOID` 时替换已识别的附近声音，不修改网络包、物品使用、冷却、传送距离或移动。旧版静音配置会迁移为保留原声。

## 11. Dungeon 玩家快速查看与入队规则

### 11.1 触发与展示

独立的 **Dungeon Player Quick View** 只匹配 Dungeon Finder 宣布“新玩家加入 dungeon group”的精确消息；结构化加入事件会保留新成员名称、所选职业与显示等级。它只分析刚加入的玩家，不分析原队员，也不浏览 Party Finder 列表。该功能在 Dungeons 分类下有独立、默认开启的开关，与已经删除的通用玩家档案浏览不共享命令、界面或缓存。

彩色聊天卡一次显示：Catacombs 等级、所选 Profile 的 Secrets 与 F1–F7/M1–M7 平均值、五职业等级及一位小数 Class Average、当前发布楼层的完成次数与最快时间、四件护甲、Wither Blade/Terminator、Golden Dragon/Ender Dragon，以及历史最高 Magical Power。职业行采用类似 Odin 的紧凑样式，按 Archer/Berserk/Healer/Mage/Tank 顺序显示带职业颜色的等级数字，以 `/` 分隔；悬停每个数字会显示职业名称与精确 XP。玩家左键点击绿宝石块 `Confirm Group` 的精确时刻，楼层跟踪器会从同一个 `Group Builder` 读取 `Select Dungeon Type` 与 `Select Floor`；结果先作为最多 15 秒的惰性候选，只有精确排队成功聊天行到达后才成为当前楼层。QCA 随后会立即在聊天中输出识别到的 `F/M/E`，或明确输出 `Missing` 方便实服诊断。跟踪器也接受同一 Party Finder 菜单中由取消发布控件证明属于本机的组队条目，并缓存其成对的 `Dungeon:`/`Floor:` lore；其他队伍、Search Settings、异常菜单与无关点击不能成为请求楼层。排队计分板只保留为展示/请求回退，但不能证明本机拥有发布条目，因此不能授权自动操作。识别到的护甲、武器和宠物使用原生物品悬停；确认没有时显示叉，来源私密、缺失或不完整时显示 `Missing`，不伪装成 0。

标题居中嵌入按像素测量的上分隔线；下分隔线读取当前 Minecraft 字体中普通与粗体横线字形的实际前进宽度，补齐到与上分隔线完全相同的端点。Profile 卡仍保留底部红色、粗体、原生下划线的手动踢人操作；玩家真实点击后仍会独立执行 `/party kick <已校验玩家名>`。

### 11.2 分楼层设置与判定输出

自动入队处理拥有单独总开关，默认关闭；从关闭改为开启时会先弹出明确的确认页。关闭 Dungeon Quick View 会同时停止请求/Profile 与入队流程。自动操作总开关关闭或当前层全部规则关闭时，仍照常输出普通 Profile；Entrance 同样始终只显示 Profile。配置 schema 30 使用规则格式版本 1，只保存 14 份完全独立的设置：F1–F7 与 M1–M7。Entrance 不存在规则，一层的设置绝不会继承、回退到或修改另一层。

每层各自拥有以下九项规则：

1. 最低本层完成次数。
2. 禁止与当前队员重复职业。
3. 最快完成时间上限。
4. 平均 Secrets 下限。
5. 历史最高 Magical Power 下限。
6. 必须拥有 Wither Blade。
7. 必须拥有 Terminator。
8. 必须拥有 Golden Dragon。
9. 必须拥有 Ender Dragon。

四项数值规则分别有启用开关和值；关闭规则不会清空已填数值。五项布尔规则直接开关。迁移后全部规则默认关闭，因此某层没有开启任何规则时仍照常输出 Profile。已开启规则按 AND 关系判断；实际值等于最低/最高边界时算通过。

精确排队确认后，第一次完整且归属明确的自己的发布名单会冻结可信旧队员；普通/手动加入队伍的玩家也可信。QCA 不会检查、输出、拒绝或踢出这些玩家，只保留他们的职业供之后 DUPE 使用。精确 Party Finder 新人会保持待判定，直到自己的判定通过；离队、被移除、解散、本机被踢/加入其他队、取消发布、发布/楼层替换、换会话/世界/服务器或判定失败，都会清理对应状态。

最终输出只有三种：

- **PASS：**只输出 Profile，不显示 PASS，也不显示“未发送踢人指令”。
- **UNKNOWN：**输出 Profile，随后列出所有无法确认的原因，绝不踢人。缺失/私密字段、证据过旧或不匹配、Profile 选择不确定、武器/宠物覆盖不完整、队伍职业不完整、证据版本不支持或 PartyInfo 不可用，全部安全视为 UNKNOWN，而不是 0 或 FAIL。若网络/传输失败导致完全没有快照，则只显示有界的“无法取得”提示，同样不能踢人。
- **FAIL：**先输出一行失败标题与全部已经确认不满足的规则；最终操作保护仍全部通过时，紧接着在同一个客户端判定回合发送 `party kick <已校验新成员>`。文字不会声称服务器已经接受指令，也没有倒计时、Party Chat 警告、PASS 行、“未发送踢人指令”或“已发送踢人指令”行。同一次判定中只要存在已确认失败，FAIL 会优先于其他 UNKNOWN 项；UNKNOWN 不会被错误列成失败。

### 11.3 请求、证据与最终操作保护

整张卡只向固定 `https://api.qcloudy.net` 发出一次有界异步 HTTPS 请求。禁止跳转，连接超时五秒；十五秒截止时间覆盖响应头与完整正文，非阻塞订阅器将响应限制为 4 MiB，永不结束的正文会被取消。客户端不含 Hypixel API Key。相同进行中请求会合并，成功响应只用于 Profile 展示并缓存 60 秒；已开启的自动判定会绕过这份完成缓存，并另有十秒本地证据窗口。离开会话时取消未完成工作。源码中的后端并行加载 player 与 Profiles，各自缓存两分钟；仅在技术故障时允许最多十分钟旧值。私密与缺失仍明确显示，不会被旧成功数据掩盖。

规则证据会绑定已解析 UUID、唯一 selected Profile、请求/返回楼层、新鲜度与来源覆盖。证据版本 2 使用该 Profile 的 `member.dungeons.secrets`，除以同一 Profile 明确的 F1–F7 与 M1–M7 完成次数之和。Entrance、`total`、账号 Achievement 与 Odin 的 blood-mob 补偿都不参与；数据缺失/格式异常或分母为 0 时保持 UNKNOWN。精确确认新人为 Mage 时完整跳过这条规则；新人职业未知时这条规则为 UNKNOWN。部署过渡期客户端接受版本 1 和 2，但会把版本 1 平均值强制降级为 UNKNOWN。MP 条件使用所选 Profile 的历史 `highest_magical_power`，不是实时当前总值。

自动指令只能由提供 F1–F7/M1–M7 规则、已证明属于本机且保持同一 generation 的缓存发布条目上下文授权。QCA 会先通过 Hypixel 官方 Mod API 请求一次新鲜 PartyInfo；确认 FAIL 后再请求第二份最终快照，因此每名新成员最多两次。由于 PartyInfo 没有请求 ID 且 API 会被多个 Mod 共用，QCA 会按物理连接的 FIFO 顺序记录每次成功的 QCA/外部 PartyInfo 发送，只接受精确匹配 QCA 会话/票据的回包；缺失或无法确定归属都会安全停止。多个入队判定重叠时，票据在单飞队列中等待不会提前消耗三秒回包窗口；队列等待仍有独立上限，已取消且尚未发送的票据会立即移除。DUPE 从 QCA 冻结有效名单与新鲜 PartyInfo 中同时排除当前新人，再用实时 Tab UUID 精确对齐身份。人数不一致、身份集合不一致、名字无法映射、队员职业缺失/异常/冲突/过期，或新人职业未知时，只终止 DUPE 并输出具体错误，其他规则继续；其他规则确认失败时仍可进入最终踢人保护。发送前会重读实时计分板，并立即再次确认：本机 UUID 的角色仍为 `LEADER`、目标 UUID 仍与成员/Tab 身份一致，而且会话、世界、排队/发布 generation、楼层、policy revision 与数值、目标、截止时间和单次动作键均未变化。Entrance、只靠计分板识别楼层、残缺/已离开/地牢内上下文、发布条目被清除/替换、权威证据过旧、失去队长、目标离队、规则变化或会话/世界变化，都会阻止指令。

后端独立部署并重启，安装 Mod JAR 不会更新服务。2026-10-16 的生产 HTTP 业务查询已确认新鲜版本 2 证据与库存覆盖修复；完整的已登录 Hypixel 游戏内 Party Finder、PartyInfo 与自动指令流程仍需实服验收。服务返回版本 1 时，平均 Secrets 保持 UNKNOWN；没有受支持规则证据时，全部已开启后端规则都只能 UNKNOWN/展示。
