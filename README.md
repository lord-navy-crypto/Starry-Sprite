# LinYu Greeter — 林雨实验

Fabric **1.21.10** 模组，林雨自己写的第一个模组。

## 内容
- `linyu-greeter:stardust` 星尘 — 挖石头 / 深板岩 1/8 概率掉落
- `linyu-greeter:stardust_core` 星核 — 9 星尘合成，右键回 2 心 + 5 秒生命恢复
- `linyu-greeter:stardust_wisp` 星尘精灵 — 会飞、发光、会看你；刷怪蛋在「林雨实验」创造页
- 创造模式标签页「林雨实验」

## 构建
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
/tmp/g814/gradle-8.14/bin/gradle build --no-daemon
```
产物：`build/libs/linyu-greeter-0.7.0.jar`

## 环境
JDK 21 · Gradle 8.14 · Loom 1.13.6 · Yarn 1.21.10+build.3 · Loader 0.20.1
踩坑全记录见 `workspace/experience/E-36-Minecraft-Fabric1.21.10-模组开发手册.md`

## 版本
- 0.1.0 1.21.1 初版（不兼容 1.21.10）
- 0.2.0 迁到 1.21.10（registryKey / loot_table / items 定义）
- 0.3.0 修配方格式，右键必定生效
- 0.4.0 加入星尘精灵（PathAwareEntity + 自绘模型）
- 0.5.0 飞行 + 发光 + 眼睛贴图
- 0.6.0 重画不透明贴图（修「只有影子」）
- 0.7.0 刷怪蛋（Settings.spawnEgg）+ 近距飞行游荡
