# Compat Stack Limit

[![Minecraft](https://img.shields.io/badge/Minecraft-1.18.2-62B47A)](https://www.minecraft.net/)
[![Forge](https://img.shields.io/badge/Forge-40.2.4-E04E39)](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.18.2.html)
[![Release](https://img.shields.io/github/v/release/VinylLee/compat-stack-limit-forge-1.18.2)](https://github.com/VinylLee/compat-stack-limit-forge-1.18.2/releases/latest)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

一个面向 Minecraft 1.18.2 Forge 大型整合包的兼容优先型堆叠上限模组。

它将常规的 16/64 堆叠上限安全提升到 127，同时尽量保留武器、工具、特殊弹药和模组自定义容器的原始规则。项目主要针对 DeceasedCraft v5.5.5 进行了审计和适配。

[English](#english)

## 功能

| 原始规则 | 调整后 | 说明 |
|---|---:|---|
| 普通物品上限 64 | 127 | 原版及使用常规上限的模组物品 |
| 普通物品上限 16 | 127 | 例如末影珍珠等物品 |
| 不可堆叠物品上限 1 | 保持 1 | 武器、工具、盔甲等不受影响 |
| 其他自定义上限 | 保持原值 | 8、32、99、256 等不会被通配修改 |
| 原版 `Slot` 默认上限 64 | 127 | 修复常规界面槽位限制 |
| `Container` 默认上限 64 | 127 | 修复箱子整理和部分容器截断 |
| Forge `ItemStackHandler` 默认上限 64 | 127 | 覆盖常见 Forge 机器与储存实现 |

这不是一个“把所有东西强制改成 127”的模组。明确覆盖自身限制的模组物品、槽位和容器仍由原模组决定。

## 为什么上限是 127

Minecraft 1.18.2 的常规 `ItemStack` 数量会经过基于有符号字节的保存和同步路径。127 是该路径中的最大正数，因此可以在不重写存档与网络协议的前提下安全使用。

将上限提升到 128 或更高需要重新设计序列化、同步和兼容逻辑，不属于本项目当前范围。

## v1.1.1：箱子整理与容器修复

早期版本虽然允许物品堆叠到 127，但部分底层容器仍报告上限 64，从而造成两个问题：

- Quark 整理箱子时可以合并出大于 64 的堆叠，但写回检查仍看到 64，最终整理失败或回滚。
- 一些沿用原版 `Container` 默认值的容器会在写入时把 65–127 的堆叠截断为 64。

v1.1.1 将 `Container` 继承的默认上限提升到 127，使 Quark 使用的 Forge `InvWrapper` 与常规原版容器保持一致。明确实现了自定义上限的容器不会被覆盖。

## DeceasedCraft 枪械与弹药兼容

项目针对以下组合完成了静态代码和整合包配置审计：

- DeceasedCraft v5.5.5
- Timeless and Classics Guns 0.3.10.1
- MrCrayfish's Gun Mod 1.3.3

适配采用精确注册 ID，不根据显示名称、类名片段或整个命名空间进行模糊匹配：

- 17 种 TaC 普通散装弹药可以从原始的 30、36 或 60 提升到 127。
- 3 种 CGM 普通子弹/霰弹采用通用的 64 → 127 规则。
- RPG 弹、导弹和投掷爆炸物等 6 种特殊物品会明确保留原始上限。
- 枪械、配件、瞄具和扩容弹匣不会被当作弹药修改。

完整注册 ID、原始上限和审计依据见 [GUN_AMMO_AUDIT.md](GUN_AMMO_AUDIT.md)。其中的游戏内测试矩阵仍应在存档副本和多人环境中完成。

## 安装

1. 安装 Minecraft 1.18.2 与 Forge 40.2.4 或更高的 40.x 版本。
2. 从 [Releases](https://github.com/VinylLee/compat-stack-limit-forge-1.18.2/releases/latest) 下载最新 JAR。
3. 将 JAR 放入游戏实例的 `mods` 目录。
4. 多人游戏需要在客户端和服务端安装相同版本。
5. 首次使用前备份世界。

不要在任意容器仍有超过原始上限的堆叠时直接移除本模组。卸载前请先把这些堆叠拆分到原始上限以内。

## 建议测试

请先在存档副本中检查：

1. 圆石等普通物品能合并到 127。
2. 末影珍珠等原始上限 16 的物品能超过 16。
3. 武器、工具、盔甲仍然不可堆叠。
4. 箱子中的 Quark 整理功能可以正常工作。
5. 把 100 个同类物品放入箱子或木桶，关闭并重新打开后数量仍为 100。
6. Forge 机器或储存方块能接收大于 64 的堆叠。
7. 保存、退出并重新进入世界后，127 堆叠保持正确。
8. 多人游戏重新连接后客户端与服务端数量一致。

## 兼容边界

以下情况可能仍保留原模组自己的上限：

- 自行实现物品栏、网络包或数据库储存的模组。
- 明确覆盖 `getMaxStackSize()` 或 `getSlotLimit()` 的容器和槽位。
- 绕过原版 `Slot` 与 Forge `ItemStackHandler` 的自动化系统。
- 内部逻辑依赖固定 64 上限的特殊物品。

如果某个容器仍会截断堆叠，请在 Issue 中提供模组名称、方块/容器名称、版本、复现步骤和日志。兼容修复会优先采用精确适配，而不是扩大通配规则。

## 构建

要求：

- JDK 17
- 首次解析依赖时可访问网络

Windows：

```powershell
.\gradlew.bat clean build
```

Linux / macOS：

```bash
./gradlew clean build
```

产物位于：

```text
build/libs/compatstacklimit-1.1.1.jar
```

Gradle Wrapper 固定为 7.5.1，并来自 Forge 1.18.2-40.2.4 官方 MDK。仓库也保留了 `bootstrap-wrapper.ps1` 和 `bootstrap-wrapper.sh`，用于重新获取并校验对应 Wrapper。

## 实现概览

项目使用四个小型 Mixin 覆盖不同层级：

- `ItemStackMixin`：调整物品最终上报的堆叠上限。
- `ContainerMixin`：调整原版容器继承的默认上限。
- `SlotMixin`：调整常规界面槽位上限。
- `ItemStackHandlerMixin`：调整 Forge 默认物品处理器上限。

Mixin 优先级设为 100，使采用默认优先级的其他模组有机会先声明特殊规则。中央策略的处理顺序为：不可堆叠物品 → 特殊物品保留列表 → 已审计散装弹药 → 通用 16/64 规则 → 保留其他自定义值。

## 许可证

[MIT License](LICENSE)

本项目是非官方社区项目，与 Mojang、Microsoft、Minecraft Forge、DeceasedCraft 及相关枪械模组作者没有隶属关系。

---

## English

Compat Stack Limit is a compatibility-first stack-size mod for Minecraft 1.18.2 Forge modpacks. It raises ordinary 16/64 item and inventory limits to 127 while preserving unstackable items, unusual custom limits, special ordnance, and explicit container overrides.

### Highlights

- Ordinary item limits: 16/64 → 127.
- Unstackable items remain at 1.
- Other custom limits such as 8, 32, 99, or 256 remain unchanged.
- Vanilla `Slot`, inherited `Container`, and base Forge `ItemStackHandler` limits: 64 → 127.
- Quark chest sorting and vanilla-style container clamping are fixed in v1.1.1.
- Exact-ID compatibility is included for audited DeceasedCraft v5.5.5 TaC/CGM ammunition.
- Launcher ammunition and throwable explosives retain their original limits.

The target is 127 because Minecraft 1.18.2 uses signed-byte-oriented persistence and synchronization paths for ordinary stack counts. Supporting 128+ safely would require a broader serialization and networking redesign.

### Install

Download the latest JAR from [Releases](https://github.com/VinylLee/compat-stack-limit-forge-1.18.2/releases/latest), place it in the instance's `mods` directory, and install the same version on both client and server for multiplayer. Back up the world before first use.

Do not remove the mod while inventories contain stacks above their original limits. Split those stacks first.

### Build

Use JDK 17:

```bash
./gradlew clean build
```

The output is written to `build/libs/compatstacklimit-1.1.1.jar`.

See [GUN_AMMO_AUDIT.md](GUN_AMMO_AUDIT.md) for the DeceasedCraft ammunition audit and pending runtime test matrix. Please report any remaining hard-coded container limit with the mod version, container name, reproduction steps, and logs.

Licensed under the [MIT License](LICENSE).
