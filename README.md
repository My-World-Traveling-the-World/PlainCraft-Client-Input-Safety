<div align="center">

# PlainCraft Client Input Safety

**客户端输入与瞬态渲染安全护栏（Minecraft 1.21.1 · Fabric）**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Fabric Loader](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Environment Client](https://img.shields.io/badge/Environment-Client-5B9BD5?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![License 未声明](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-Client-Input-Safety?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Client-Input-Safety/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-Client-Input-Safety?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Client-Input-Safety/issues)

</div>

## 解决的问题

为客户端提供三项底层输入与渲染瞬态边界防护，避免第三方模组或异常窗口状态引发渲染线程崩溃：

1. **非法 GLFW 按键码轮询**：部分按键绑定或模组传入负数按键码（`key < 0`）调用 `InputConstants.isKeyDown`，导致 GLFW 校验报错或状态异常。
2. **相机切换瞬态空实体雾效崩溃**：在 `Exposure` 从三脚架相机视角切回玩家视角的短暂切换窗口中，`Camera.getEntity()` 可能为 `null`，而 `ResourcefulLib` 注入的雾效处理器会直接解引用该实体导致渲染线程崩溃。
3. **未解析图集精灵的粒子渲染崩溃**：`Sodium` 假定所有 `TextureSheetParticle` 均已解析 `TextureAtlasSprite`，少数第三方光照粒子在尚未解析精灵前进入渲染循环会触发空指针异常。

## 目标模组与运行端

| 项 | 值 |
| --- | --- |
| 模组 ID | `plaincraft_client_input_safety` |
| 当前版本 | `0.1.4` |
| 目标范围 | 原版客户端输入/渲染边界，以及 `ResourcefulLib` + `Exposure`、`Sodium` + 第三方光照粒子的交互边界 |
| 运行端（`environment`） | `client`（仅客户端） |
| 许可证 | 未在 `fabric.mod.json` 中声明 |

## 实现机制

通过纯客户端 Mixin（`plaincraft-client-input-safety.mixins.json`，`required: true`, `defaultRequire: 1`）在边界层拦截异常输入与不完整渲染状态：

| Mixin | 目标类 | 作用 |
| --- | --- | --- |
| `InvalidGlfwKeyMixin` | `com.mojang.blaze3d.platform.InputConstants` | 在 `isKeyDown` 头部拦截 `key < 0`，返回 `false` 并仅输出一次提示日志 |
| `ResourcefulLibFogSafetyMixin` | `net.minecraft.client.renderer.FogRenderer`（`@Pseudo`, `priority = 2000`） | 在 `setupColor` 与 `setupFog` 头部检测 `camera != null && camera.getEntity() == null` 时取消该帧雾效计算 |
| `ParticleEngineRenderSafetyMixin` + `TextureSheetParticleAccessor` | `net.minecraft.client.particle.ParticleEngine` / `TextureSheetParticle` | 在 `ParticleEngine.render` 重定向 `Particle.render`，跳过 `sprite == null` 的 `TextureSheetParticle` 并输出一次告警日志 |

```mermaid
flowchart TD
    A["InputConstants.isKeyDown(window, key)"] -->|"key < 0"| A1["返回 false（仅首轮记日志）"]
    B["FogRenderer.setupColor / setupFog"] -->|"camera != null 且 camera.getEntity() == null"| B1["取消当前帧雾效渲染"]
    C["ParticleEngine.render -> Particle.render"] -->|"TextureSheetParticle.sprite == null"| C1["跳过该畸形粒子渲染"]
```

## 依赖关系

- `fabricloader`: `>=0.16.9`
- `minecraft`: `1.21.1`
- `java`: `>=21`

无需额外上游模组作为硬依赖（雾效与粒子护栏分别基于原版类与 `@Pseudo` 优先级控制生效）。

## 构建方式

环境要求：JDK 21+，使用仓库自带 Gradle Wrapper。

```powershell
.\gradlew.bat build
```

构建产物输出至 `build/libs/`。

## 整合包当前状态

- 作为整合包客户端常驻稳定性护栏启用。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
