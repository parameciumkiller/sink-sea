# 沉沦海 / Sink Sea

一片被沙层封住的 **失落之海**：地表是一片干涸的荒漠（退潮荒漠），往下穿过沙层与砂岩顶盖，
就会进入水面恒定在 y = 34 的**地下海**——珊瑚、晶簇、沉船遗迹与灯塔都埋在底下。

- 加载器 / 版本：**NeoForge 1.21.1**（Java 21）
- modId：`sink_sea`
- 可选依赖：**TerraBlender**（装上后沉沦海是真正的主世界群系，`/locate biome` 可用；不装则退回“沙漠标签”方案）

![沉没灯塔](docs/screenshots/01_lost_lighthouse.png)

## 特性

- **地下海**：恒定海平面（y = 34）、起伏海床、凹凸岩壁，上方有洞穴状空腔与人造砂岩顶盖
- **专属群系** `sink_sea:sink_sea`：通过 TerraBlender 用显式气候切片注入主世界（不替换原版沙漠，整合包友好）
- **退潮荒漠** `sink_sea:scorched_flats`：海正上方的地表，颜色是干涸海底的暖砂色
- **结构**：沉没灯塔（唯一产出鲨鳞锻造模板）、骸骨遗骸、沉船遗址、风蚀高地、水下森林、塌陷入口、考古点（可疑沙）
- **生物**：鲨鱼（击杀后延迟重生）、魟鱼、发光水母、蛤蜊、灯笼鱼
- **装备**：月华护甲、鲨鳞护甲、鲨齿剑、流光刃（标记 → 引爆）、魟刺矛（水下 ×1.5 + 忠诚）
- **成就**：7 个，构成「失落之海 → 退潮荒漠 → 地下…海？ → 发光水晶 / 鲨齿之证 / 鲨鳞之证」的链
- **可配置**：群系占比、结构密度、粒子清理开关都在 `config/sink_sea-common.toml`

## 安装

1. 安装 **NeoForge 21.1.x（Minecraft 1.21.1）**
2. 把 `sink_sea-1.0.0.jar` 放进 `mods/`
3. （推荐）同时安装 **TerraBlender**，这样沉沦海才是真正的主世界群系
4. 新建世界（旧存档已生成的区块不会变化）

## 配置（`config/sink_sea-common.toml`）

| 键 | 默认 | 说明 |
| --- | --- | --- |
| `enableBiome` | `true` | 总开关：关闭后不再注入沉沦海群系，也不挖海 |
| `biomeSliceScale` | `1.0` | 群系占比缩放：`0.5` 约 3%，`1.0` 约 6%，`2.0` 约 12% |
| `lighthouseSpacing` | `8` | 沉没灯塔的区块间隔（越小越密） |
| `geodeSpacing` | `2` | 晶体洞的区块间隔 |
| `particleCleanse` | `true` | 客户端是否清理沉沦海里的悬浮黑点粒子 |

## 指令

> 需要 OP（权限等级 2）。

`/sinksea info` 查看脚下群系；`/sinksea lighthouse`、`geode`、`digsite`、`sinkhole`、`grove`、
`mound`、`ruins`、`bones`、`shore` 传送到对应地标附近。


## 从源码构建

```bash
./gradlew build          # 产物在 build/libs/
./gradlew runServer      # 开发用服务端（带自检日志）
```

## 许可

本项目以 **MIT** 许可发布，见 [LICENSE](LICENSE)。欢迎 fork、修改、整合进整合包。

## 致谢

- **NeoForge** 与其官方文档（世界生成 / Biome Modifier / 配置）
- **TerraBlender**（可选依赖，用于向主世界注入自定义群系）
- 所有贴图由脚本程序化生成，未使用其他模组的素材

---

## English

**Sink Sea** is a NeoForge 1.21.1 mod that buries a lost sea underneath the desert.

- The surface is a dried-out seabed (*Scorched Flats*); dig through the sand and a sandstone
  ceiling to reach an underground ocean whose water level is locked at **y = 34**.
- The biome `sink_sea:sink_sea` is injected into the overworld through **TerraBlender**
  (optional dependency) using explicit climate slices, so it does **not** overwrite the vanilla
  desert and stays compatible with biome overhauls such as Biomes We've Gone / Regions Unexplored.
- Content: sunken lighthouse (the only source of the Shark Scale smithing template), whale-bone
  remains, wrecks, underwater forests, sinkholes, archaeology sites, sharks / rays / jellyfish /
  clams / angler fish, four gear sets, and 7 advancements.
- Config: `config/sink_sea-common.toml` (`enableBiome`, `biomeSliceScale`, `lighthouseSpacing`,
  `geodeSpacing`, `particleCleanse`).

### Requirements

- Minecraft **1.21.1** + **NeoForge 21.1.x**
- Optional: **TerraBlender** (recommended - makes the biome a real overworld biome and enables
  `/locate biome sink_sea:sink_sea`)

### Build from source

```bash
./gradlew build        # jar lands in build/libs/
```

### License

MIT - see [LICENSE](LICENSE). Forks, patches and modpack inclusion are welcome.
