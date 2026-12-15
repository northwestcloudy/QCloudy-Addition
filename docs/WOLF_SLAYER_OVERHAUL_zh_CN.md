# Wolf Slayer Overhaul · Minecraft 26.3 Alpha

## 0.3.14 Alpha 8 · 隐藏狼 Slayer 多余名牌

`0.3.14-alpha8+26.3`，2026-12-15。「Slayer → 狼 Slayer」下新增独立开关「隐藏狼 Slayer 多余名牌」（`wolfSlayer.hideExtraTags`）。新装和升级时默认关闭。原来的「Wolf Slayer辅助」仍统一控制本人 Boss、P1 和 P2 高亮。

- 单独开启名牌隐藏后，SkyBlock 中自己和其他玩家的召唤狼名牌都会在识别后隐藏。只有与狼 Boss 或召唤狼名牌叠在同一组的 `SLAYER BOSS` 归属行会随之隐藏。
- 各阶 Boss 本体名称和血量继续显示，包括 T5 的 Packmaster Soul。无法配对的归属行、其他 Slayer 和玩家名牌照常显示。
- 过滤只发生在渲染时。两项同时开启时，辅助仍使用原始名牌核对本人 Boss 和附身目标。

## Alpha 16 · 蜘蛛腰带连续结茧

`0.3.13-alpha16+26.3`，2026-12-15。继续使用「Slayer → Wolf Slayer辅助」开关。[The Primordial](https://hypixel.net/threads/hypixel-skyblock-0-23-2-the-primordial-broodfather.5956502/) 可以让被击杀的 Slayer Boss 重新出现。[结茧机制](https://hypixelskyblock.minecraft.wiki/w/Cocooning) 允许连续触发，并可能跳过下一场的刷怪阶段。

旧版会保留已完成任务的类型与等级，以免把残留名牌当成新 Boss。结茧后若直接进入同阶战斗，缺少新的任务开始消息或上一场结算晚到，旧状态会挡住本体、P1 和 P2 的追踪。

1. 近 15 秒内已确认本人狼 Boss 的公开名牌配对，收到结茧专属系统提示后，立即清除旧高亮。`/qcawolf status` 会显示 `COCOON_WAIT`。玩家聊天、动作栏和通用结茧提示不会触发。
2. 最多等待 15 秒，期间允许上一场结算、任务开始消息和空白计分板交错。重复结茧提示不会延长时限。重新确认同阶任务、本人标签、Boss 名牌和唯一可见的新狼后立即恢复追踪。若复用原名牌，还要确认旧狼已离开客户端世界。本体依然需要原有的两次一致观察才会亮起。
3. 每次复活独立核验，无次数上限。取消、失败、死亡、切换世界或关闭功能会撤销等待。普通击杀继续阻止旧实体重新绑定。P1、P2 的选狼和渲染算法未改动。

### 离线对照

同一隔离世界与玩家，从初始 Boss 连续模拟十次结茧，每轮更换五只狼和十个名牌实体。第二只前发出任务开始消息，第三只前跳过该消息和刷怪进度。Alpha 15 在第三只本体可见时仍为 `ENDED`、`UNBOUND`。Alpha 16 通过全部 11 只 Boss 的本体、P1 预判与附身、P2 首个有效 tick、P3 显形及结束清理检查。每轮同时保留其他玩家的狼作为反例。该对照复现了一条可造成故障的消息顺序，实际服务器当时的收包顺序未知。

另在 Minecraft 26.3 隔离客户端按 Fabric 的实际 tick 重跑一组十次连锁。每次结茧间隔为 121 至 122 tick，实耗 6.000 至 6.046 秒。全程使用同一个玩家、同一个世界和同一个开关，没有手动重置追踪器。11 只本体和两阶段的附身目标均通过渲染状态检查。第八次复活只发送结茧提示，计分板持续显示战斗，仍能恢复。最后一次正常击杀后旧高亮没有回来。实体、任务文字和消息为本地构造，未登录 Hypixel。

## Alpha 15 · P1 预判与统一开关

`0.3.13-alpha15+26.3`，2026-12-15。在左侧菜单打开「Slayer → Wolf Slayer辅助」，一个开关控制本人 Boss 青色高亮与 Sven T5 的 P1、P2 附身高亮。新配置默认关闭，不增加 HUD。旧总开关已关闭或只开过 HUD 时保持关闭。原有任一高亮生效就会开启整项辅助，**只开过 Boss 高亮的玩家升级后也会启用附身判断**。

- P1（40M < HP ≤ 60M）只跟踪已配对的本人 Packmaster Soul。无重力滑行指向唯一可见、活跃且归属已确认的 Alpha Chief 时，先显示亮青色轮廓，保留原毛色。悬停、群狼隐身换位或方向不唯一时不开始预判。
- 本体隐身后优先按实际唯一落点选狼，可立即纠正预判。双 SOUL 事件不能单独选狼。确认附身后使用青色着色和原版亮青色轮廓。显形时撤销本轮附身标记。
- P2（20M < HP ≤ 40M）沿用独立的落点和公开线索判断，P1 预判不会传给 P2。血量降至 20M 或以下时只高亮可见本体。用 `/qcawolf status` 可分别查看 P1 和 P2 状态，P1 不计入 P2 的战后报告。

两个阶段都只提示可见目标，不显示隐身本体或坐标。使用隐身 Boss 的位置判断附身有服规风险，使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。下方旧版记录对应各自的测试版本，不能据此推断 Alpha 15 的正式服命中率。

### 本版离线验证

在 Minecraft 26.3 隔离客户端中模拟实体、计分板与消息时序。正式服未实测。Gradle 共 678 项测试通过，未跳过测试。

- 37 组 P1 与阶段切换检查全部通过。四种狼分别验证了预判、落定、显形后换狼、关停、遮挡、归属冲突，以及原地隐身后 40M 血量延迟 1 至 3 tick 的场景。血量到达当 tick 即由 P2 独立确认，接下来连续检查 12 tick（含首 tick）。
- P2 复跑了 Alpha 14 的 44 组落点、遮挡与名牌检查、28 组血量时序和 24 组交错更新。44 组中应亮的 164 次采样均亮，应熄灭的 212 次采样均未亮。这里的采样指模拟时序中的多个检查点。
- 比对两个版本的运行 JAR，P2 选狼、附身着色、战后报告和轮廓工具类的字节码一致。共用跟踪和渲染入口有调整。客户端截图确认 P1 预判保留毛色，确认后的狼与 P2 一样为青色，测试墙体后未观察到穿透轮廓。

## Alpha 14 · 落点、隐身与血量的到达顺序

`0.3.13-alpha14+26.3`，2026-12-14。沿用本人的 Boss 配对、两项开关、青色着色和原版轮廓。P2 仍使用隐身 Boss 的位置，只标出可见狼。此推断存在服规风险，详见下方 Alpha 13 说明。

- 本体在隐身前 1–2 tick 刚进入一只狼的 1 格范围，首次隐身时仍唯一匹配同一只狼即可选中。不会把原地重合、上轮显形位置或不同实体当成新落点。
- 血量可能早于显形或晚于隐身。保留当 tick 的公开血量更新，缺失时给已绑定的本体最多 5 tick 的确认时间，未确认阶段前不画附身高亮。等待时只保留持续唯一匹配的提前落点。读到 20M 或更低时清除候选。
- 名牌和署名都暂时不可读时，只允许原先本人已确认、两枚标签实体都仍存活的可见狼按直接重合参与判断。目标被挡时撤下高亮。最多 3 tick 内可对同一只狼在 2 格保持范围内恢复，新的唯一落点优先。不会给其他 UUID 继承保持范围。

### 26.3 离线客户端验证

下列场景用构造的实体、名牌、血量及更新顺序检查选中状态与模型提交，覆盖四种狼。数据只反映这些特定样本，无法推出正式服命中率。

| 场景 | 对照 | Alpha 14 |
| --- | --- | --- |
| 44 组提前落点、遮挡和名牌间断 | Alpha 13 在 164 个应亮采样中漏掉 132 个 | 164 个应亮采样全部选对，212 个应灭采样全部熄灭 |
| 28 组显形和延迟血量 | Alpha 13 漏掉显形交界的 32 个及延迟血量的 96 个应亮采样 | 两组均无漏选，P3 及血量未确认时保持熄灭 |
| 24 组快速连续附身、提前落点叠加血量延迟及 P3 | 交付前第一轮自查有 20 组失败 | 修正后 24 组通过 |

正式服如再遇漏选，在同一世界里使用 `/qcawolf status` 检查本轮或上一场记录。切换世界后旧记录会清空。

## Alpha 13 · 按落点判断附身，恢复青色着色

`0.3.13-alpha13+26.3`，2026-12-14。「战斗 → 狼 Slayer」的两项开关仍然独立。可见本体和被附身的狼同时使用青色着色与原版亮青色轮廓。隐身本体不着色、不加轮廓，也不显示其坐标。检测到部分遮挡时暂停整圈轮廓，露出的模型仍可着色。

**服规风险**　P2 会使用隐身 Boss 的位置推断附身。即使只标出可见狼，此推断也可能提供玩家通常无法获取的信息。[Hypixel 模组指南](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications)没有明确许可此用法。新配置默认关闭，已有设置会保留。只想标出可见本体时，请关闭「Sven T5 P2 附身高亮」。

### 如何选狼

1. 只跟踪此前已确认属于本人的 Boss。要求 20M < HP ≤ 40M、本体隐身且没有 Vulnerable 提示。仅允许本人已确认、可见、有有效标签且未眩晕的狼参与位置匹配。
2. 每 tick 同时取本体和候选狼的最新三维移动终点。忽略隐身前的静止位置。小于 1/16 格的修正仅在跨进重合范围时算作位移。确认位移前保留 Alpha 12 的公开线索判断，之后本轮按落点判断，粒子或声音不能抢走目标。
3. 唯一一只狼进入 1 格内时立即选中。已有目标仍有效且在 2 格内时保持，避免轻微位置不同步引起闪烁。失去重合或资格时撤下，下一次唯一落点可重新选中。没有已有目标时，多只狼重合就暂不选择。距离是经验值，使用 Gyro 聚怪仍可能误判。

`/qcawolf status` 中的 `via=OVERLAP` 表示根据位置选中，`via=SOUL_BURST>OVERLAP` 表示先用特效、后用位置确认或纠正。`NO_OVERLAP` 表示有合格候选但位置未匹配。`tint` 沿用 Alpha 12 的带轮廓绘制调用计数，不能代表单独着色的次数。战后记录不含实体坐标。

### 离线验证

在 Minecraft 26.3 的隔离客户端中，以人工输入检查了 29 组落点与阶段切换、24 组干扰和 8 组插值。四种狼都能在第一次唯一落点更新时被选中。两端同时移动、经过另一只狼、名牌消失、他人 Boss、遮挡、眩晕、Vulnerable、P3、关闭和结算均有覆盖。同机位截图核对了青色毛皮、原版轮廓、隐身本体、墙面和对照狼。未连接 Hypixel。若服务器停止同步本体、延迟发送位置或采用不同的附身距离，仍可能漏选或误选。

## Alpha 12 · 原版轮廓和附身目标稳定性

`0.3.13-alpha12+26.3`，2026-12-14。「战斗 → 狼 Slayer」保留本人 Boss 和 Sven T5 P2 两个独立开关。两者都使用原版亮青色轮廓，保留毛色。没有新增 HUD 或自动操作。

### 首次选中和换狼

- 沿用本人归属、20M < HP ≤ 40M、本体隐身和 Vulnerable 检查。只标出可见狼，不读取隐身本体的坐标。信号唯一且充分的当 tick 就更新，不另加固定延时。
- `SOUL_BURST` 表示一次包含两个 SOUL 的事件在客户端实际生成了可见粒子，且事件中心也通过视线检查，可唯一对应一只已绑定的狼。中心比随机散开的单颗粒子更优先。这是待实服核对的推断，事件本身不包含附身目标 ID。
- `SOUL_ASSIST` 要求四只本人狼都可见。单次 SOUL 可与同一只狼在同一或相邻 tick 的愤怒粒子互证。两颗单独的 SOUL 中间隔一个安静 tick 也可以互证。多只狼共享的落点不计入。取消 Alpha 11 单靠重复愤怒粒子选狼的 `ANGRY_TRAIL`。
- 无名牌时，同轮有效目标不会被另一个同级或更弱的信号抢走。更强的证据可立即纠正。同一 tick 有多个同级最强候选且没有更强的已有依据时暂停判断。下一次附身重新选择。
- 原版发光不按地形深度裁剪。选中后在绘制前检查视线，检测到遮挡就暂停整圈轮廓。边角采样是近似判断，在复杂地形下可能暂时不亮。没有其他可信信号时也可能漏选。如果首次强信号本身有误，同级信号无法纠正。

### 读取 `/qcawolf status`

战斗中看 `RUN`，同一世界战斗后看 `LAST`。最近四段隐身各有一行。全场粒子总数不能用来确定某一轮附身的正确目标。

| 字段 | 如何理解 |
|---|---|
| `WAIT` / `MISS` | 这一轮仍在等证据，或这一轮已经结束且从未选中 |
| `ANGER_ONLY` / `SINGLE_SOUL` / `PARTIAL` | 只有愤怒粒子、只有单颗 SOUL，或当前可用的狼不足四只 |
| `HOWLING@39` | 从本轮隐身开始数，第 39 次采样首次选中 Howling |
| `via` / `conflict` | 首次和最后一次选中的依据，以及因线索冲突未选中的 tick 数 |
| `swap` / `lost` | 本轮内切换狼类型的次数，以及选中后中断的次数 |
| `ext` / `masked` / `tint` | 提取选中狼渲染状态的次数、因视线检查暂停轮廓的次数、携带亮青轮廓的模型绘制调用数 |
| `NO_DRAW` | 这一轮选中过，但尚未记录到带轮廓的绘制调用。绘制计数不能证明用户实际看见了高亮 |

### 离线对照

在 Minecraft 26.3 本地 Fabric 客户端中，两版分别运行相同的 12 组人工输入，共 232 次采样。覆盖同轮交替 SOUL、两只狼交替发怒、弱信号后出现其他狼的 SOUL 和下一轮重新选中。Alpha 11 同轮切换 28 次，Alpha 12 为 0 次。另测 34 组粒子事件，包含四种狼首次落点、错误候选纠正、非本人、P3 和 Vulnerable。11 张同机位截图检查了毛色、开关、隐身、整墙、局部遮挡和恢复。这些都是离线构造场景，无法给出 Hypixel 实服正确率或实际延迟。

## Alpha 11 · 恢复首次绑定和静止狼提示

`0.3.13-alpha11+26.3`，2026-12-14。开打前在「战斗 → 狼 Slayer」打开「Sven T5 P2 附身高亮」。本体青色高亮仍为独立开关。

### 如何理解状态

`QUEST_PHASE_UNREADABLE · SHARED · SIDEBAR` 表示已识别 SkyBlock 和狼任务，未读出计分板的阶段行。此时仍允许通过本人署名和唯一 Boss 名牌确认战斗。`UNBOUND [NONE, 0/0]` 表示查询时没有有效绑定，仅凭这行不能确定先前哪一步失败。

`/qcawolf status` 新增的 `bind` 显示当前绑定或最近一次扫描结果。

| 字段 | 含义 |
|---|---|
| `WAIT_QUEST` | 尚未进入可扫描的任务状态 |
| `NO_NAME` / `NAME_UNREADABLE` | 未找到对应 Boss 名牌，或有标题但不可读、格式不符 |
| `NO_OWNER` / `NO_UNIQUE_PAIR` | 缺少可见本人署名，或不能唯一配对 |
| `PAIR` | 扫描时找到配对，当前未绑定本体 |
| `BOUND` | 正在跟踪已确认本体。附身依据和着色次数见 `RUN` 或 `LAST` |

### 判定和限制

- 常规扫描之间，首次收到本人署名或 Packmaster Soul 公开名牌更新时也检查归属。每种更新每 tick 最多触发一次即时检查。计分板明确显示刷怪进度时不高亮，不能用召唤狼的署名单独认领 Boss。
- 依旧要求确认 20M < HP ≤ 40M，且本体已隐身、未处于 Vulnerable。保持可见目标的深度测试，不使用隐身本体位置推断目标。
- 没有 SOUL 和突进时，四只本人狼都可见且只有同一只近乎静止的狼在不同 tick 出现局部愤怒粒子，间隔不超过 6 tick，可按 `ANGRY_TRAIL` 提示。单次粒子爆发不算重复。更强线索可纠正提示，多只狼同时出现该效果时撤销这种弱判断。
- [玩家曾报告粒子可能延迟或同时出现在多只狼附近](https://hypixel.net/threads/sven-slayr-is-doing-my-head-in-and-i-hate-it-feedback-on-sven.6180166/)。此判断可能漏报或误报，尤其在 Gyro 聚怪、粒子被隐藏、名牌不可读或其他玩家战斗重叠时。

### 离线对照

在同一套构造输入下，模拟阶段行无法解析、本人署名与 Boss 名牌短暂出现后消失、四只狼静止、没有 SOUL 和技能声音。Alpha 10 对四种狼都保持未绑定。Alpha 11 在第二次独立粒子信号的当次更新选中对应狼，四组均持续着色至测试结束。另测 Tab 保留旧击杀数时的首次绑定，计分板重新显示击杀进度即清除。离线对照不能确定实服原始失败原因或准确率。

## Alpha 10 · 附身判定与实际着色

`0.3.13-alpha10+26.3`，2026-12-13。开打前启用「战斗 → 狼 Slayer → Sven T5 P2 附身高亮」。本体高亮独立开关。Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。

- 保留同一场已确认可见狼的转场前位置。仅在已读到 20M < HP ≤ 40M、本体隐身且未处于 Vulnerable 时选择。只看公开线索，不读取隐身本体坐标。证据唯一且充分时当次更新即可选择。
- 可见的署名落点、成对 SOUL 粒子和局部技能证据优先。允许突进和愤怒粒子错开 1 tick，支持原版移动插值。持续快速移动需连续的局部粒子佐证。单独出现的愤怒粒子不会选狼。普通狼突进时附近恰好有相同粒子仍可能误判。
- 失去视线或暂时看不到两块标签时立即停画，最多保留 3 tick 的原绑定等待重新核对。目标隐身、失效、归属冲突、Vulnerable、P3、关闭或切世界时清除。
- 只改变选中狼的原版渲染状态。深色原版毛皮使用同年龄、同表情和驯服状态的雪狼毛皮，配合全亮光照与青色。自定义路径保持原样。保留受击效果与遮挡，未增加描边、HUD 或自动操作。

### 阅读战后记录

同一世界内使用 `/qcawolf status`。`pick=1/2` 表示两段客户端隐身观察中一段曾选中目标。`render=1` 表示一段曾提取渲染状态。最近四段各自保留以下信息，全部仅存于本地内存。

| 字段示例 | 含义 |
|---|---|
| `#1 WARRIOR@2` | 第一段的第 2 tick 首次选中 Warrior。若换狼，箭头后标明最后选中的类型 |
| `ticks=8/10 run=5` | 共 10 tick，选中 8 tick，最长连续选中同类型 5 tick |
| `swap=0 lost=1:OCCLUDED` | 未换狼，曾因遮挡暂停一次 |
| `ext=23 tint=21` | 提取目标渲染状态 23 次，调用目标着色方法 21 次。不能单凭此值判断画面可见性和选狼正确性 |

这些观察段与服务器实际附身轮次未必一一对应。验证采用独立单机测试世界和构造信号，不能代表 Hypixel 实服准确率。

### Alpha 10 离线验证

- 636 项自动测试通过。八组 Minecraft 26.3 离线客户端检查覆盖四种狼、重复附身、跨 tick 线索、遮挡、归属冲突、Vulnerable、P3、战斗结束和开关。
- 以 Alpha 9 战后总数 `soul=0 angry=60 sound=7` 构造两个各 60 tick 的观察段。第一段 Warrior 在第 1 tick 选中并保持 60 tick，第二段 Ranger 在第 2 tick 证据齐全时选中并保持 59 tick。总数无法还原实服逐帧顺序。
- 独立画面检查中，两只黑狼仅被选中的一只变为亮青色，关闭 P2 后恢复。此检查未覆盖第三方模型、光影或资源包。

## Alpha 9 · 附身高亮与战后检查

`0.3.13-alpha9+26.3`，2026-12-13，本地测试版。开打前开启「战斗 → 狼 Slayer → Sven T5 P2 附身高亮」。仅处理归属及 P2 血量已确认的本场目标。使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。

### 变化

- 青色本体高亮已确认的同一只可见 Boss 可供 P2 绑定。青色开关关闭时，P2 仍可独立使用。
- 即使 Boss 名牌文字仍可读，只要它没有指向任何候选狼，就继续检查本人的可见粒子、署名和技能线索。狼的名字暂时不可读时，要求已绑定的同一只可见狼头顶仍有自己的可见署名。明确的错误名字或眩晕状态仍会阻止高亮。
- 同一候选的两颗 SOUL 粒子可以出现在同一次或相邻两次更新。强线索无需额外等待。不同狼、不同轮次和中间不可见的粒子不能拼接。
- [Hypixel 论坛的一则玩家反馈](https://hypixel.net/threads/sven-slayr-is-doing-my-head-in-and-i-hate-it-feedback-on-sven.6180166/)提到愤怒粒子可能出现得很晚，也可能同时出现在多只狼旁。Alpha 9 实验性地检查 ANGRY_VILLAGER 粒子与同一只狼的位移，只出现这种粒子时不选目标。实服粒子类型和频率尚未核实。

### 如何看战后记录

Alpha 8 的 `ENDED` 与 `UNBOUND [NONE, 0/0]` 只描述清理后的状态。Alpha 9 会清除当前绑定并在本地内存保留最近一场的统计。在同一世界、下一只本人 Boss 绑定前输入 `/qcawolf status`。开关全部关闭、手动重置、离开当前世界或断开连接会清空摘要。无需提前启动调试，也不会自动写入战斗日志。

| LAST 内容 | 说明 |
|---|---|
| NO_BODY | 未绑定可见本体 |
| NO_P2_HP | 未读到 20M < HP ≤ 40M 的公开血量 |
| NO_HIDE / NO_P2_HIDE | 未观察到隐身，或隐身与已确认的 P2 不重合 |
| NO_CANDIDATE | 观察到 P2 隐身，但没有符合条件的本人候选 |
| NO_MATCH | 有候选，但缺少能唯一确定目标的线索 |
| NO_RENDER | 选出过目标，但未捕获对应狼的渲染状态 |
| NAME / OWNER / SOUL / MOTION_SOUL / MOTION_ANGRY / SOUND | 记录的最后一种高亮依据 |

`own` 是归属已绑定的狼数量峰值。`seen` 是 P2 隐身时可见且归属已确认的候选数量峰值。`soul`、`angry` 和 `sound` 统计进入判定的提示数量。`pick` 为选出过目标的隐身段数与观测到的隐身段数。`render` 是捕获到选中狼的渲染状态的段数，无法证明最终屏幕上一定出现青色。`end` 记录首个结束原因。该摘要不含玩家名、实体标识、坐标和聊天原文。

### 验证范围

已通过 617 项自动测试。使用实际 Alpha 8 和 Alpha 9 安装包在隔离的 Minecraft 26.3 单人世界对比，人工构造名牌停留、狼名消失与粒子跨更新的情况。每种情况分别测试四只狼。检查目标和 WolfRenderer 渲染状态，并在模拟任务结束后核对摘要。没有连接 Hypixel，无法确认此前实战失败的具体原因。没有确认阶段、没有可用线索、提示冲突或目标不可见时仍不选择目标。

以下为历史版本记录。

## Alpha 8 · Packmaster Soul 隐身后名牌消失

`0.3.13-alpha8+26.3`，2026-12-13，本地测试版。开打前在「战斗 → 狼 Slayer」开启「Sven T5 P2 附身高亮」。青色本体高亮可单独选择。使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。

### 行为

- P1 先按本人署名与 Boss 名牌配对，绑定可见本体和狼。只有曾由本人署名确认的狼可以参与无名牌判定。每 5 tick 的任务扫描不再因 P2 缺少 Boss 名牌就自动丢弃整场绑定。
- 使用本场最近确认的公开血量，范围为 20M < HP ≤ 40M。可读的血量在同一 tick 被移除前也会记录。没有确认进入 P2 时不会单凭隐身启动。
- 每 tick 检查已绑定的实体。名牌存在时保留原来的位置判断。名牌消失时，首次在唯一可见候选附近发现一对可见 SOUL 粒子，或原先绑定的本人署名从本体落到唯一候选上，即可染色。不会为强线索增加固定等待。
- 没有强线索时，还可以利用位移和单个 SOUL 粒子、附近的连续吐射声、地刺声或伴随位移的瞬移声。声音的种类、位置和对应的狼种必须匹配。以上判断可能受粒子设置、其他模组和同场战斗干扰。没有使用隐身本体坐标定位狼。
- 已确认的可见目标可跨过短暂的粒子空档。冲突、眩晕、死亡、遮挡、Vulnerable、本体重新显形、进入 P3、任务结束、关闭功能或切世界时清除高亮。看不到目标或线索不足时不猜测。

### 实服检查

在附身时输入 `/qcawolf status`。例如 `P2=RANGER [SOUL, 4/4]` 表示这次用粒子证据识别了 Ranger，已确认本人署名的狼有 4 只，共绑定 4 只。括号中的数字与任务进度无关。

| 状态或依据 | 含义 |
|---|---|
| `WAITING_NO_NAME` | 已进入 P2，名牌或署名不可读，尚无唯一目标 |
| `WAITING` | 可读名牌尚未指向唯一目标 |
| `UNBOUND` | 未绑定本体或失去有效归属 |
| `OUTSIDE_P2` | 没有读到本轮有效的 P2 血量，或血量已超出范围 |
| `NAME`、`OWNER` | 可见的 Boss 名牌或此前已配对的本人署名 |
| `SOUL`、`MOTION_SOUL`、`SOUND` | 成对粒子、位移与单粒子、对应狼种的局部技能声音 |

可选本地诊断命令为 `/qcawolf debug start` 和 `/qcawolf debug export`。记录状态变化、判断依据及数量，不记录原始聊天、玩家名、实体 ID 或坐标。

### 验证范围

613 项自动测试通过。隔离的 Minecraft 26.3 单人世界使用真实成品 JAR、人工计分板和实体，检查 WolfRenderer 渲染状态。模拟中，Alpha 7 在名牌持续隐藏时四种狼均未染色。Alpha 8 在名牌隐藏、文字清空、实体移除或名牌只剩名称时，四种狼都在首次有效落点染色。另测了粒子和署名分离、音效、位移、五个扫描时点、相邻玩家、无证据、冲突、遮挡和阶段清理。未测量 Hypixel 实服线索实际出现频率、准确率或帧延迟。

以下各节为旧版本的历史行为和测试记录。

## Alpha 7 · 两项独立高亮

`0.3.13-alpha7+26.3`，2026-12-13，本地测试版。在「战斗 → 狼 Slayer」中分别选择「青色 Boss 高亮」和「Sven T5 P2 附身高亮」。建议开打前开启 P2，让客户端先识别可见本体。使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。

- 已移除总开关、召唤进度、Boss 面板、计时和对应布局。旧总开关开启时沿用两项选择，关闭时两项均保持关闭。新配置默认关闭。下次保存配置时清除旧字段。
- 狼 Slayer 读取拆分的计分板文字时跳过队伍前缀和后缀之间的行标识。保留显式显示名和无队伍的行。常规计分板读法及天气图标不受影响。识别带等级、类型图标和骷髅图标的名牌。
- 在截图中的 `Sven Packmaster V` 和 `11/45 Kills` 阶段，`/qcawolf status` 应显示 `SPAWN_PROGRESS` 和 `SIDEBAR`。此时仍在召唤，不给附近的狼染色。
- 进入战斗后，只接受与本人可见归属标签配对的唯一 Boss 名牌。其他召唤狼的重复署名不再阻断整场战斗。归属混杂、缺少本人配对或有两只可能属于本人的 Boss 时不高亮。多个 Packmaster Soul 在场时，候选狼还需带有本人的可见署名。
- 任务和归属每 5 tick 读取。已绑定的 P2 目标每 tick 检查一次。仅在 20M < HP ≤ 40M 且可见名牌明确落到唯一可见目标时染色。隐身本身不触发高亮。本体显形、Vulnerable、P3、战斗结束和切世界都会清除附身高亮。

**验证范围**　606 项自动测试通过。用截图文字构造带合成行标识的计分板，在隔离的 Minecraft 26.3 客户端中用 Alpha 6 复现 `NO_WOLF_QUEST`，Alpha 7 在同样的输入下读到召唤阶段。另用人工实体和名牌验证四只召唤狼重复署名、其他玩家同时战斗、移除本人的 Boss 署名、旧版配置迁移及 36 次更新中的模型渲染状态。四种狼均在首次唯一落定的更新中染色。截图无法还原服务端原始行标识，无法确认实服失败的唯一原因。未在正式服或 Alpha 服实测，也未测量真实画面延迟。

以下是历史版本记录，其中的旧总开关、HUD 及对应操作仅适用于旧版。

## Alpha 6 · Sven T5 P2 附身高亮

`0.3.13-alpha6+26.3`，2026-12-13，本地测试版。进入「战斗 → 狼 Slayer」，开打前打开总开关和「Sven T5 P2 附身高亮」。不依赖 Boss HUD 或青色 Boss 本体开关。使用 Gyro（Gyrokinetic Wand）聚怪可能导致预判不准确。本版未做聚怪纠错。

- 沿用原有 `resolveBoss`，每 5 tick 读取任务、归属并绑定本场实体。支持等级后带 ☠ 的 T5 名牌。归属无法确认、多个 Packmaster Soul 的狼群难以区分，或没有预先认出可见本体时，不选狼。若中途开启，可能要等本体再次可见。先前的归属识别限制仍然存在。
- 每个客户端 tick 读取已绑定的可见名牌，限定 Packmaster Soul 血量大于 20M 且不超过 40M。本体可见时禁止高亮 Chief。本体消失本身不指定目标。Boss 公开名牌和狼自己的名牌在同一只可见狼上方时，位置唯一即可立即染色。水平容差 1 格是测试参数，尚未通过实服校准。不读取隐身本体的坐标来判断目标。
- 若本体消失前名牌已停在同一只狼上，完全未变的重合需要新证据。原版客户端在同一 tick 于该狼附近生成的两颗可见 SOUL 粒子可作佐证。单独粒子、移动方向、技能猜测均不能选中目标。无固定等待时间或积分门槛。
- 复用原版有深度测试的青色模型染色，不修改发光或输入。目标失去视线、名牌分离、本体显形、Vulnerable、P3、战斗结束、关闭功能及切世界都会清掉附身染色。`/qcawolf status` 的 P2 字段显示 OFF、UNBOUND、OUTSIDE_P2、VISIBLE、WAITING、VULNERABLE 或对应狼种。

**验证范围**　601 项自动测试通过。使用成品 JAR 在隔离的 Minecraft 26.3 单人世界注入人工计分板、标签和狼，连续调用 36 次客户端更新并检查 WolfRenderer 渲染状态和模型颜色。Warrior、Ranger、Howling、Explosive 分别在第 3、7、11、15 次输入首次落定并染色。另验证了转场、可见性、实体墙、粒子、结束、关闭、切世界和独立本体高亮。模拟调用编号不能换算成真实帧延迟，没有测量 Hypixel 正式服或 Alpha 服的正确率、公开名牌更新时序或画面延迟。

**技术参考**　独立编写实现，以下固定版本用于对照判定时机及公开提示。未复制第三方代码或打包第三方模组。

- [SoulMod · PackmasterModel.kt](https://github.com/Soul-Returns/SoulMod/blob/18a2d8dc9ed24034a4ddb1faed3bb3fe2cb0d21e/src/main/kotlin/com/soulreturns/features/slayer/PackmasterModel.kt)（GPL 3）和 [DuckeSlayer · ChiefSolver.java](https://github.com/Ducke420/DuckeSlayer-Sven-T5-Solver/blob/0f9285a5f8612f03212b52c9326b86514ea6f71e/src/main/java/com/duckeslayer/sven/ChiefSolver.java)（MIT）用于对照当次判定。作者对本体距离的观察不能直接验证 QCA 的可见名牌容差。
- [SkyHanni · WolfSlayerFeatures.kt](https://github.com/SkyHanniStudios/SkyHanni/blob/ed6101e15e9f464471b3e15317c32808e2db3d00/src/main/java/at/hannibal2/skyhanni/features/slayer/WolfSlayerFeatures.kt)（LGPL 2.1）和 [CaribouStonks · SvenBossFeature.java](https://github.com/Siroz555/CaribouStonks/blob/e3323ed2fe221d0cd0001685f62c43a8a753ba62/src/main/java/fr/siroz/cariboustonks/features/slayers/sven/SvenBossFeature.java)（LGPL 3）用于核对名称、Vulnerable 提示和 SOUL 粒子线索。

本地 Alpha 没有公开发布。该提示未获 Hypixel 专项确认，其他模组的实现不能作为许可依据。请参阅 [Hypixel 模组指南](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications)。下文是早期版本的记录。

## Alpha 3 · 修复共用入口

`0.3.13-alpha3+26.3`。旧版进度、Boss HUD 和青色本体共用的入口只读取固定格式的右侧计分板，并且依赖通用 SkyBlock 状态。现在以可读计分板优先，缺少任务或阶段时读原版 Tab 的 Slayer 栏；若计分板明确是其他 Slayer，则拒绝使用旧的狼 Slayer 记录。支持 Sven Packmaster V / Packmaster Soul 的 T5 名称。归属仍需公开的本人标签；不加入附身目标自动高亮。参考资料补充：[Hypixel 官方 Alpha 地址](https://hypixel.net/skyblock-alpha/) · [SkyHanni 对计分板与 Tab 的处理](https://github.com/SkyHanniStudios/SkyHanni/blob/a608a07d746f5db833903455b7d15a3f9bf3c874/src/main/java/at/hannibal2/skyhanni/data/SlayerApi.kt)。

官方 Alpha 地址要同时有可见的 SkyBlock 计分板签名，才使用只读回退。Wolf HUD 使用此前提下的共享任务快照，不再被通用 HUD 的 SkyBlock 判断再次拦下。其他功能及其命令权限不变。

复测时只保留新版 JAR。打开狼 Slayer 总开关和要测的显示项，接任务后运行 `/qcawolf status`。该命令显示安装版本、配置、读到的来源和当前进度/识别阶段。若仍未显示，把输出的那一行和右侧计分板截图发回来。也可以使用 `/qcawolf debug start`、`/qcawolf debug export`，失败的入口判断也会记录。常见阶段码：

- `SKYBLOCK_NOT_CONFIRMED`：未确认环境。地址单独不能成立。
- `NO_WOLF_QUEST`：已判断环境，但计分板和 Tab 都未读出狼任务。
- `QUEST_PHASE_UNREADABLE`：读到了狼任务名称，但尚未读到进度或确定的战斗状态。
- `BOSS_OWNER_NOT_CONFIRMED` / `BOSS_BODY_NOT_CONFIRMED`：已进入 Boss 阶段，分别缺少明确归属标签或可关联本体。
- `SPAWN_PROGRESS` / `CYAN_ACTIVE`：分别识别到公开召唤进度或有新鲜的染色目标。仍需所对应的开关开启。

Minecraft 26.3 离线构建与 573 项测试通过，包含 8 项新入口回归。最终安装 JAR 通过隔离客户端启动和归档 SHA-256 校验。人工构造的 Alpha 风格数据不是 Alpha 服实录。

## Alpha 2 · 青色 Boss 高亮

2026-11-27，`0.3.13-alpha2+26.3`。进「战斗 → 狼 Slayer」打开总开关和「青色 Boss 高亮」，不需要打开 HUD。开关默认关闭。按现有归属标签和可见 Boss 名称验证身份，在标签下仅有一个可关联的狼本体且连续两次观察一致后染色。复用原版深度测试和模型着色，不强制显形、不改变原生发光、不增加透墙描边。遇到归属或实体歧义、已知召唤物、不可见本体或状态过期时不染色。同一战斗不把颜色转移给另一个实体；原本体再次可见且确认关联时可恢复。

T5 附身期间并不自动标出目标。第二轮 Alpha 的发光同时覆盖 Boss 和它生成的生物，而非专属附身标签。变更后的移动及粒子需要实战公开画面验证；若能确认一个原本就可见的专属标记，再考虑提高该标记的对比度。[第二轮官方公告](https://hypixel.net/threads/november-25-sven-packmaster-tier-5-fishing-outpost-revamp-alpha-testing-2.6174789/) · [近期玩家实战讨论](https://hypixel.net/threads/how-am-i-supposed-to-know-which-wolf-to-hit.6175328/)

新增身体关联、不可见与歧义、召唤物排除、战斗中不转移和 Fabric Mixin 的 5 项自动测试。Minecraft 26.3 共 565 项测试通过。首轮的详细研究与验证边界见下文。

2026-11-27，QCloudy_Addition `0.3.13-alpha1+26.3`。本文区分 Hypixel 公布的机制、客户端可观察的信号、合成回归测试和实战验证。当前没有 Alpha 或正式服实战录制，所有玩家可见功能默认关闭。

## A. 已实现与暂缓

- **召唤进度**读取本地计分板的 Slayer Quest 区块。识别 Sven I–IV 及明确的 Packmaster Soul 名称；有直接显示的 XP 分数才呈现 XP，有公开百分比时可单独显示百分比，缩写换算加 `~`。进度条独立开关。无全局固定目标 XP、无击杀数预测、无区域坐标限制。
- **自己的 Boss HUD**只在自己 Wolf 任务进入 Boss 阶段、有可见的匹配归属标签、同簇 Boss 标签且关联唯一时出现。血量按原样显示，最大血量只在标签上存在才显示；本地观测时间不是服务器的召唤时间。不把 Glowing、狼名或“最近的一只”当作归属；没有改变或高亮任何实体。
- **统一状态与诊断**包含采集上下文、任务身份及 Tier、直接进度、阶段、公开标签归属、文本血量、最后确认时刻。公开的失败、取消、击杀/完成或本地检测到死亡能清除相关证据；同一个已终止的 Boss 不会因旧任务行短暂回填而立即恢复。切世界、切服务器或断线清空；未确认、过期或中断的证据不显示。支持不接触战斗操作的本地结构化日志。
- **只完成可靠部分**。Sven I–IV 的同名任务无法判定 Legacy 或 Revamp，统一按规则未知处理。没有真实客户端源的 Bloodfrenzy、Howl、Charge、Polterage、Spectre Rush、Pup/Chief 状态和武器冷却没有做成 HUD 或警告。T5 名称可以辨别，但其记分板格式和所有阶段的归属标签均未实测。附身自动识别、危险范围渲染及战斗粒子过滤暂不纳入本 Alpha。既有 Deployable Expiry Alert 保持原状。

## B. 源码和架构

- 新增 `src/main/java/cloudy/autume/addition/slayer/` 内的 `WolfSlayerEvidence.java`、`WolfSlayerState.java`、`WolfSlayerClient.java` 和 `WolfSlayerDiagnostics.java`。状态只有一个收到数据的客户端入口，HUD 读取同一份快照。
- 新增 `hud/WolfSlayerHudRenderer.java` 和 `src/test/java/cloudy/autume/addition/slayer/WolfSlayerTest.java`。测试数据是人工构造，不是 Alpha 复现日志。
- 修改 `QCloudyAdditionClient.java`、`hud/HudRenderer.java`、`config/ConfigScreen.java`、`config/ModConfig.java`、`config/HudLayoutScreen.java` 和两份语言 JSON。沿用 Fabric 客户端事件、Hypixel Location/计分板读取、QCA 的设置保存、条件式 HUD 布局和面板外观。没有添加 Mixin 或依赖。
- 向旧配置追加 `wolfSlayer` 和专用 HUD 样式及坐标，缺失或空对象使用默认值；无需迁移旧值。通过 `/qcawolf reset` 恢复本功能默认设置，现有其他功能和导出日志不变。
- `gradle.properties` 使用新 Alpha 周期版本。脚本默认只构建 26.3 Alpha，明确选择 Beta/Release 才默认交付 26.2 与 26.3 双目标。没有同步或撰改线上网页。
- 工具栈是该 checkout 的 Java 25、Fabric Loader 0.20.1、Fabric API 0.166.2+26.3、Gradle 9.6.1 和 Loom 1.17.17。QCA 使用官方 Minecraft 命名，未引入新的映射配置。现有设施包括 `LocationTracker`、`HypixelSessionTracker`、`SidebarScoreboardReader`、`HudPanel`、`ConfigManager`、`ModText`、`SkyBlockItemData`、`HuntingAlertManager`、`DeployableExpiryAlert` 和针对既有功能的可见实体提取。此次没有新增全局冷却器、Title 框架、真实战斗包拦截或通用 Slayer 统计。该 checkout 未找到 AGENTS.md 或 CONTRIBUTING 文件，使用 README、实现、版本及测试文档约定。

### 配置

进入 **战斗 → 狼 Slayer**，先开启总开关。分别开启召唤进度 HUD、进度条、自己的 Boss HUD、公开血量和本地观察时长。启用任一 HUD 后，布局编辑器用标记为模拟的独立示例来定位和调整样式，不写入真实追踪状态。与其他模组 HUD 重叠时，可以关闭 QCA 对应面板；QCA 不读取或改写别的模组设置。不在地牢、Rift 或非 SkyBlock 解析该功能。仅在已识别的 Boss 阶段且需要 Boss HUD 或诊断时，在玩家 24 格内一次查找标签实体，不进行全场扫描；没有测量真实 FPS 或 Tick Time。

## C. 研究来源与依据

| 范围 | 已确认的事实及限制 |
| --- | --- |
| Hypixel Alpha #1 | 新增 Packmaster Soul V，重做 I–IV，公布 Pup/Chief 类型、阶段描述、升级装备与道具，修改召唤目标和小 Boss 面板数据。公告中的机制存在性不等于客户端必然收到某个标签、消息或计时信号。[11 月 18 日官方公告](https://hypixel.net/threads/november-18-sven-packmaster-tier-5-fishing-outpost-revamp-alpha-testing.6172091/) |
| Hypixel Alpha #2 | T5 Boss 60M、Chief 8M，Maul 每层 50% 基础增幅、T3/4/5 Maul 600/800/1500；官帖还描述了 Glowing、粒子、Polterage 起手与武器修改。均视为该轮测试参数，不写成跨版本运行规则。按 2026-11-27 可访问的公告检索，没有确认更晚的同机制更新或正式服上线。 [11 月 25 日官方公告](https://hypixel.net/threads/november-25-sven-packmaster-tier-5-fishing-outpost-revamp-alpha-testing-2.6174789/) |
| 正式服参考 | Wiki 记录了 Sven I–IV、Ruins/Howling Cave 等区域和 Pack Enforcer、Sven Follower、Sven Alpha。它与 Alpha 数据不同，不能把任一组数值当作当前服务器实际状态。[Wolf Slayer Wiki](https://hypixelskyblock.minecraft.wiki/w/Wolf_Slayer) |
| 实战反馈与装备图片 | 第一轮玩家对 Repellent 命中、Pooch Sword 和附身阶段的记录是可供复测的线索；动态冷却公式、阈值和错误击杀推断不是第二轮证据。对照了官方图注、玩家文字及附图链接。没有找到可核对时间、Tier 与原始字幕的第二轮视频，不借旧版 Sven 或别种 Slayer 视频推断新版事件。[第一轮实战反馈与道具附图](https://hypixel.net/threads/sven-t5-first-thoughts.6174049/) |
| Hypixel 规则 | 只整理已经显示的本地任务、候选公开标签及状态。不引入操作自动化、网络发送、不可见状态提取、目标选择或透墙显示。此处未做 Hypixel 官方审核，也不承诺可用性或免封。[Hypixel Allowed Modifications](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) |

### 参考模组的实际源码快照

- **SkyHanniStudios/SkyHanni，`beta`，`a608a07d746f5db833903455b7d15a3f9bf3c874`，LGPL 2.1**。检查了 `docs/FEATURES.md`、`docs/CHANGELOG.md` 及 `src/main/java/at/hannibal2/skyhanni/` 下的 `data/SlayerApi.kt`、`data/mob/MobFilter.kt`、`data/mob/Mob.kt`、`features/slayer/SlayerBossSpawnSoon.kt`、`features/slayer/RemainingSlayerKills.kt`、`features/slayer/SlayerMiniBossFeatures.kt`、`features/slayer/VampireSlayerFeatures.kt`、`features/combat/damageindicator/DamageIndicatorManager.kt`。选择局部任务区块与严格 owner 文本的设计，并保守处理多人、延迟与格式变更。现有 Mob API 的实体关联能力没有被直接搬进 QCA。[源码快照](https://github.com/SkyHanniStudios/SkyHanni/tree/a608a07d746f5db833903455b7d15a3f9bf3c874) · [Release / Beta 发布记录](https://github.com/SkyHanniStudios/SkyHanni/releases) · [名称格式变更 PR #6588](https://github.com/hannibal002/SkyHanni/pull/6588) · [归属修正 PR #6637](https://github.com/SkyHanniStudios/SkyHanni/pull/6637)
- **SkyblockerMod/Skyblocker，`main`，`2ba8ff93cfdda05e9f0a33ac53edb36b0a874fbf`，LGPL 3**。检查了 `FEATURES.md`、`CHANGELOG.md` 与 `src/main/java/de/hysky/skyblocker/skyblock/slayers/` 下的 `SlayerManager.java`、`SlayerType.java`、`SlayerBossBar.java`、`SlayerHudWidget.java`、`boss/voidgloom/LazerTimer.java`、`boss/demonlord/FirePillarAnnouncer.java`、`boss/vampire/TwinClawsIndicator.java`。其一般 Boss 关联和机制造景是对照，不把邻近小 Boss、老版 Boss HP 或不同 Slayer 的计时迁移到 Wolf。[源码快照](https://github.com/SkyblockerMod/Skyblocker/tree/2ba8ff93cfdda05e9f0a33ac53edb36b0a874fbf) · [发布记录](https://github.com/SkyblockerMod/Skyblocker/releases) · [Slayer Manager PR #2470](https://github.com/SkyblockerMod/Skyblocker/pull/2470)
- 两份快照没有找到以 Packmaster Soul、Bloodfrenzy 或 Wolf Repellent 为入口的实现。以它们的公开游戏文本样本为佐证，独立实现解析、状态和关联算法。没有复制源代码或重新分发两项目内容，也没有改 QCA 的许可证。

## D. 功能验证矩阵

| 功能 | Tier / 版本 | 来源与可信度 | 实现及模拟 | Alpha / Live 状态与风险 |
| --- | --- | --- | --- | --- |
| 任务身份与生命周期 | Sven I–IV，不区分 Legacy/Revamp；明确名称的 Soul V | 计分板及已有公开任务结束文案；缺失时过期 | 已实现，合成测试通过 | 需实测计分板行顺序、刷新、英文格式及切服 |
| XP 与百分比 | 上述任务 | 直接计分板；数值缩写保留近似标识，目标只取游戏文本 | 已实现，合成测试通过 | 需实测不同区和 Tier；可能与现有 Slayer HUD 重复 |
| 自己的 Boss 标签与血量 | Sven / Soul，有匹配标签时 | 自己的公开标签和唯一可见名字，UUID 仅用于本地连续性，血量不由实体内部值推算 | 已实现，合成测试通过 | 需实测多人重叠与 T5 标签。结构改变将隐藏 HUD，不保证所有阶段可见 |
| 本地观察时间 | 有明确可见标签的 Boss | 本地单调时钟；中断重记，不代表服务器 Spawn Time | 已实现，合成测试通过 | 需实测短暂遮挡及恢复 |
| 诊断导出 | 所有满足本模块条件的 Wolf 任务 | 固定类别、相对时间、tick、阶段/置信度、进度，不保留原文/用户名/IP/UUID | 已实现，模拟容量、去重和导出通过 | 需实测有效候选信号，候选关键词未用作战斗事实 |
| Pup/Chief、三种小 Boss、减伤与重生 | Pup I–IV；Chief T5；小 Boss 按版本 | 区分公开名称与归属；Alpha Glowing 不能单独证明归属 | 暂缓；没有实体高亮和提醒 | 需要自己/别人召唤物成对对照及实际标签，不复制猜测算法 |
| Bloodfrenzy、Maul 和技能警告 | 依版本及 Tier | 公告确认多个机制，但无已验证的公开层数、技能开始/结束证据 | 未实现，无零值、推算或 READY 兜底 | 需要可使用的战斗界面信号；显著优势类提示需另行评估 |
| Wolf Repellent、三把剑、Wolfhound | 依版本及 Tier | 道具与效果有公告；成功、失败、共享冷却或资源状态尚未证实 | 未实现，不用右键启动冷却 | 需要成功/未命中/冷却拒绝和装备切换对照 |
| Power Orb/Wolf 专用 HUD、世界显示与视觉过滤 | 所有 Tier | 不能从距离断言效果，不能混淆其他人的 Orb 或删除机制提示 | 本 Alpha 暂缓，现有 Deployable Expiry Alert 不改 | 需公开计时、所有权及视觉辨别度证据 |
| 附身求解器、危险范围 | T5 等 | 会泄露目标或绕过机制的实现未纳入 | 研究限定，无相关入口 | 不因默认关闭而放行 |

## E. 构建与测试

在 Java 25 下实际执行：

```bash
./gradlew --offline --no-daemon clean test build -Pminecraft_version=26.3 -Ptarget_build_dir=build/wolf-baseline-26.3
./gradlew --offline --no-daemon compileTestJava -Pminecraft_version=26.3 -Ptarget_build_dir=build/wolf-alpha-26.3
./gradlew --offline --no-daemon test build prepareRelease -Pminecraft_version=26.3 -Ptarget_build_dir=build/wolf-alpha-26.3
./gradlew --offline --no-daemon --no-watch-fs test build -Pminecraft_version=26.3 -Ptarget_build_dir=/private/tmp/qca-wolf-final-build-26.3
GRADLE_USER_HOME="$PWD/.gradle-user-home" ./gradlew --offline --no-daemon --no-watch-fs test -Pminecraft_version=26.2 -Ptarget_build_dir=/private/tmp/qca-wolf-final-regression-26.2
bash -n tools/build_all_versions.sh
```

- 修改前 74 个套件、547 个测试，最终 26.3 与 26.2 各 75 个套件、560 个测试，无失败、错误或跳过。新增 13 个 Wolf 测试，26.2 只运行测试，未生成 JAR。新覆盖包括 I–V、未知规则、格式异常、XP 舍入、名字碰撞、远处/遮挡/其他玩家标签、标签延迟/换 UUID、失效、死后/取消/结束、旧配置、去重和本地导出。
- 基准已存在的 bundled Hypixel Mod API 非标准版本串警告仍在，不影响构建。一次重建在旧生成目录读取重复资源时停住，改用干净的临时输出路径完成。独立启动脚本最初的路径类型错误也已修正。
- 最终交付 JAR 在隔离的 26.3 客户端成功加载，完成资源重载与声音引擎启动；测试后关闭了该临时实例。JAR 的 CRC、JDK 归档校验、元数据和交付副本 SHA-256 一致。
- 本轮未交付 26.2 Alpha、未进入 Hypixel Alpha/Live、未运行伴随 SkyHanni/Skyblocker 的共装矩阵，也未测试帧率、网络低 TPS 或真实机制。单元测试的时间推进不等于服务器延迟测试。

## F. 手动 Alpha 测试

1. 使用 Minecraft 26.3、Fabric Loader 0.20.1+、对应 Fabric API 0.166.2+26.3 和 Java 25，装入安装 JAR，不装源码 JAR。先只装 QCA 和依赖，确认默认没有狼 Slayer HUD。
2. 开启总开关、进度 HUD/进度条和 Boss HUD/血量/观察时间。可先在 HUD 编辑器调位置，模拟数据只应在编辑器出现。`/qcawolf debug start` 开始最多 20 分钟、最多 256 条的会话；内存缓冲默认关闭。
3. 在可用区域手动接 Sven I–IV 与 Packmaster Soul V。对照计分板和 HUD 的当前/目标 XP，尤其检查缩写是否标成约数，无法读取目标时是否避免硬填。可把 Howling Cave、Moonglade Marsh、Ruins 中至少两个区纳入对照。
4. 两个人同时召唤同名 Boss，先分开、再短时靠近。自己的标签清楚时检查血量，再让自己的实体被墙遮住、暂离范围或转场。归属不唯一的情况下，HUD 应隐藏。对照任务取消、死亡、完成、转服、断线、关闭总开关后是否清除旧信息。
5. T3/T4 可手动观察 Alpha Pup 的召唤、死亡和再召唤。T5 可对照 Alpha Chief、Howl、Charge、Polterage、附身与 Vulnerable，并手动使用 Wolf Repellent、Edible Mace、Shaman Sword、Pooch Sword，各记录成功、失败和切换道具的公开反馈。Wolfhound 全套的资源/技能，如公开显示，也可以截图；本 Alpha **不会**对这些机制跳提示。
6. `/qcawolf debug stop` 后执行 `/qcawolf debug export`，在该实例的 `config/qca-wolf-diagnostics/` 找到新文件。导出的诊断只记录固定类别。若需确认新机制的公开信号，请另附遮盖用户名或私聊的相应计分板、动作栏、实际 Boss 标签和道具 Lore 截图，并说明 Alpha/正式服、Tier、发生前后、是否多人；不要分享整份聊天或账户相关信息。`/qcawolf debug clear` 仅清空缓冲，不删除已导出文件。
7. 最后可在有对应 26.3 版本的情况下，分别与 SkyHanni、Skyblocker 同时启用，记录 HUD 重复、字体/缩放问题和冲突；如有重复，可独立关闭 QCA 对应 HUD。

## G. 文档

README、功能总览、Changelog、版本约定和中英设置说明均记录了本 Alpha 的实际功能及边界；此页即已知限制和手动验证指南。
