# Changelog

本项目遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## 1.0.0 — 首次发布

**运行环境**：NeoForge 21.1.x / Minecraft 1.21.1 / Java 21

### 世界生成
- 新增群系 `sink_sea:sink_sea`（沉沦海）与 `sink_sea:scorched_flats`（退潮荒漠）
- 沉沦海通过 TerraBlender 以**显式气候切片**注入主世界：不替换原版沙漠，整合包友好；占比约 6%（可用 `biomeSliceScale` 调整）
- 地下海：恒定海平面 y = 34、起伏海床、凹凸岩壁、洞穴状空腔与人造砂岩顶盖；海岸为跨多个区块的缓坡
- 结构：沉没灯塔（唯一产出鲨鳞锻造模板）、骸骨遗骸、沉船遗址、风蚀高地、水下森林、塌陷入口、考古点（可疑沙）

### 内容
- 生物：鲨鱼（击杀后延迟重生）、魟鱼、发光水母、蛤蜊、灯笼鱼
- 装备：月华护甲、鲨鳞护甲、鲨齿剑、流光刃（标记 → 引爆）、魟刺矛（水下 ×1.5 + 忠诚）
- 锻造模板：鲨齿锻造模板（水下考古）、鲨鳞锻造模板（灯塔板条箱，单次抽取 1/88）
- 成就 7 个：失落之海 / 退潮荒漠 / 巨兽之骸 / 地下…海？ / 发光水晶 / 鲨齿之证 / 鲨鳞之证

### 可配置（`config/sink_sea-common.toml`）
- `enableBiome`、`biomeSliceScale`、`lighthouseSpacing`、`geodeSpacing`、`particleCleanse`

### 兼容性
- 可选依赖：**TerraBlender**（未安装时退回“沙漠标签”方案）、Oh The Biomes We've Gone / Regions Unexplored / Biomes O' Plenty / Terralith（仅用于加载顺序）
- 板条箱战利品为 JSON 战利品表，整合包可直接替换
- 许可证：MIT
